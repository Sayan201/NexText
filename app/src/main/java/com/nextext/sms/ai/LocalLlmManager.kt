package com.nextext.sms.ai

import android.content.Context
import android.net.Uri
import android.os.StatFs
import android.util.LruCache
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Content
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import com.google.ai.edge.litertlm.ThinkingConfig
import com.nextext.sms.data.local.MessageEntity
import com.nextext.sms.data.preferences.QuickReplyLanguage
import com.nextext.sms.domain.parser.QuickReplyGenerator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

enum class LocalAiModelOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val fileName: String,
    val downloadUrl: String,
    val expectedBytes: Long
) {
    QWEN35_COMPACT(
        id = "qwen3.5-0.8b-compact",
        title = "Qwen 3.5 0.8B (Fast)",
        subtitle = "464 MB · Balanced speed · EN / বাংলা / हिन्दी",
        fileName = "Qwen3.5-0.8B_mixed48_h1024.litertlm",
        downloadUrl = "https://huggingface.co/litert-community/Qwen3.5-0.8B/resolve/main/Qwen3.5-0.8B_mixed48_h1024.litertlm",
        expectedBytes = 486_539_264L
    ),
    QWEN35_INT8(
        id = "qwen3.5-0.8b-int8",
        title = "Qwen 3.5 0.8B (INT8)",
        subtitle = "920 MB · Higher accuracy · EN / বাংলা / हिन्दी",
        fileName = "Qwen3.5-0.8B_int8.litertlm",
        downloadUrl = "https://huggingface.co/litert-community/Qwen3.5-0.8B/resolve/main/Qwen3.5-0.8B_int8.litertlm",
        expectedBytes = 964_657_152L
    );

    companion object {
        const val CUSTOM_ID = "custom"
        const val CUSTOM_FILE_NAME = "custom_model.litertlm"
    }
}

data class LocalLlmUiState(
    val installedModelId: String? = null,
    val installedModelLabel: String? = null,
    val installedSizeBytes: Long = 0L,
    val isDownloading: Boolean = false,
    val downloadingModelId: String? = null,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val errorMessage: String? = null
) {
    val isModelInstalled: Boolean get() = installedModelId != null && installedSizeBytes > 0L
    val downloadProgress: Float
        get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

/**
 * Manages optional local `.litertlm` model storage/download and offline SMS quick-reply generation
 * using LiteRT-LM on CPU. Never touches the network during message reading or inference.
 */
class LocalLlmManager(private val context: Context) {

    private val appContext = context.applicationContext
    private val modelsDir = File(appContext.filesDir, "llm_models").apply { mkdirs() }
    private val cacheDir = File(appContext.cacheDir, "llm_cache").apply { mkdirs() }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val engineMutex = Mutex()
    private val replyCache = LruCache<String, List<String>>(48)

    private var activeEngine: Engine? = null
    private var activeEnginePath: String? = null
    private var downloadJob: Job? = null

    private val _state = MutableStateFlow(scanInstalledState())
    val state: StateFlow<LocalLlmUiState> = _state.asStateFlow()

    fun refreshState() {
        val current = _state.value
        if (!current.isDownloading) {
            _state.value = scanInstalledState(errorMessage = current.errorMessage)
        }
    }

    private fun scanInstalledState(errorMessage: String? = null): LocalLlmUiState {
        val installedPreset = LocalAiModelOption.entries.firstOrNull { option ->
            File(modelsDir, option.fileName).let { it.exists() && it.length() > 1_000_000L }
        }
        val customFile = File(modelsDir, LocalAiModelOption.CUSTOM_FILE_NAME)
        return when {
            installedPreset != null -> {
                val file = File(modelsDir, installedPreset.fileName)
                LocalLlmUiState(
                    installedModelId = installedPreset.id,
                    installedModelLabel = installedPreset.title,
                    installedSizeBytes = file.length(),
                    errorMessage = errorMessage
                )
            }
            customFile.exists() && customFile.length() > 1_000_000L -> {
                LocalLlmUiState(
                    installedModelId = LocalAiModelOption.CUSTOM_ID,
                    installedModelLabel = "Custom .litertlm model",
                    installedSizeBytes = customFile.length(),
                    errorMessage = errorMessage
                )
            }
            else -> LocalLlmUiState(errorMessage = errorMessage)
        }
    }

    fun startDownload(option: LocalAiModelOption, onComplete: ((Result<String>) -> Unit)? = null) {
        if (_state.value.isDownloading) return
        downloadJob = scope.launch {
            _state.value = _state.value.copy(
                isDownloading = true,
                downloadingModelId = option.id,
                downloadedBytes = 0L,
                totalBytes = option.expectedBytes,
                errorMessage = null
            )

            val result = runCatching {
                val availableBytes = StatFs(modelsDir.absolutePath).availableBytes
                if (availableBytes < option.expectedBytes + 128L * 1024L * 1024L) {
                    error("Not enough free storage (need at least ${(option.expectedBytes / (1024 * 1024)) + 128} MB free)")
                }

                // Close engine and clear previous models so we never waste 2x storage.
                releaseEngineLocked()
                deleteExistingModels()

                val targetFile = File(modelsDir, option.fileName)
                val partFile = File(modelsDir, "${option.fileName}.part")
                partFile.delete()

                val connection = openFollowingRedirects(option.downloadUrl)
                try {
                    val code = connection.responseCode
                    if (code !in 200..299) {
                        error("Download failed (HTTP $code)")
                    }
                    val total = connection.contentLengthLong.takeIf { it > 0L } ?: option.expectedBytes
                    var downloaded = 0L
                    var lastEmitAt = 0L

                    connection.inputStream.use { input ->
                        FileOutputStream(partFile).use { output ->
                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                if (!isActive) throw CancellationException("Download cancelled")
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                val now = System.currentTimeMillis()
                                if (now - lastEmitAt >= 200L) {
                                    lastEmitAt = now
                                    _state.value = _state.value.copy(
                                        downloadedBytes = downloaded,
                                        totalBytes = total
                                    )
                                }
                            }
                            output.fd.sync()
                        }
                    }
                    if (!partFile.renameTo(targetFile)) {
                        partFile.copyTo(targetFile, overwrite = true)
                        partFile.delete()
                    }
                } finally {
                    connection.disconnect()
                }
                option.title
            }

            result.onSuccess { title ->
                replyCache.evictAll()
                _state.value = scanInstalledState()
                withContext(Dispatchers.Main) { onComplete?.invoke(Result.success(title)) }
            }.onFailure { err ->
                File(modelsDir, "${option.fileName}.part").delete()
                val msg = if (err is CancellationException) null else (err.localizedMessage ?: "Download failed")
                _state.value = scanInstalledState(errorMessage = msg)
                if (err !is CancellationException) {
                    withContext(Dispatchers.Main) { onComplete?.invoke(Result.failure(err)) }
                }
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        modelsDir.listFiles()?.filter { it.name.endsWith(".part") }?.forEach { it.delete() }
        _state.value = scanInstalledState()
    }

    suspend fun importLocalModel(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            releaseEngineLocked()
            deleteExistingModels()
            val target = File(modelsDir, LocalAiModelOption.CUSTOM_FILE_NAME)
            val part = File(modelsDir, "${LocalAiModelOption.CUSTOM_FILE_NAME}.part")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(part).use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                    output.fd.sync()
                }
            } ?: error("Cannot open selected model file")
            if (part.length() < 1_000_000L) {
                part.delete()
                error("Selected file looks too small to be a .litertlm model")
            }
            if (!part.renameTo(target)) {
                part.copyTo(target, overwrite = true)
                part.delete()
            }
            replyCache.evictAll()
            _state.value = scanInstalledState()
            "Custom .litertlm model"
        }.onFailure { err ->
            _state.value = scanInstalledState(errorMessage = err.localizedMessage)
        }
    }

    suspend fun deleteModels(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            cancelDownload()
            releaseEngineLocked()
            deleteExistingModels()
            cacheDir.deleteRecursively()
            cacheDir.mkdirs()
            replyCache.evictAll()
            _state.value = scanInstalledState()
        }
    }

    /**
     * Generates up to 4 contextual quick replies on-device for the given conversation,
     * returning `emptyList()` if no model is installed or inference fails (caller keeps instant rules).
     */
    suspend fun generateQuickReplies(
        threadId: Long,
        messages: List<MessageEntity>,
        canReply: Boolean,
        preferredLanguage: QuickReplyLanguage
    ): List<String> = withContext(Dispatchers.IO) {
        if (!canReply) return@withContext emptyList()
        val lastMessage = messages.lastOrNull() ?: return@withContext emptyList()
        val modelFile = resolveInstalledModelFile() ?: return@withContext emptyList()

        val targetLang = QuickReplyGenerator.resolveLanguage(messages, preferredLanguage)
        val cacheKey = "$threadId:${lastMessage.id}:${targetLang.name}"
        replyCache.get(cacheKey)?.let { return@withContext it }

        val contextLines = messages.takeLast(3).joinToString("\n") { msg ->
            val speaker = if (msg.isIncoming) "Them" else "Me"
            val snippet = msg.body.replace('\n', ' ').trim().take(160)
            "$speaker: $snippet"
        }
        val languageInstruction = when (targetLang) {
            QuickReplyLanguage.BENGALI -> "Reply in natural Bengali (বাংলা script)."
            QuickReplyLanguage.HINDI -> "Reply in natural Hindi (हिन्दी Devanagari script)."
            QuickReplyLanguage.ENGLISH, QuickReplyLanguage.AUTO ->
                "Reply in the same language as Them (English, Bengali বাংলা, or Hindi हिन्दी)."
        }

        val systemInstruction = Contents.of(
            "Generate 4 short SMS quick replies (1 to 5 words each). " +
                "$languageInstruction " +
                "Output ONLY 4 lines, one reply per line, no numbers, no bullets, no quotes."
        )

        val userPrompt = "Conversation:\n$contextLines\n\n4 short SMS replies:"

        val generated = engineMutex.withLock {
            runCatching {
                val engine = getOrCreateEngineLocked(modelFile)
                val conversationConfig = ConversationConfig(
                    systemInstruction = systemInstruction,
                    samplerConfig = SamplerConfig(
                        topK = 20,
                        topP = 0.9,
                        temperature = 0.55,
                        seed = 42
                    ),
                    thinkingConfig = ThinkingConfig(enableThinking = false)
                )
                engine.createConversation(conversationConfig).use { conversation ->
                    val response = conversation.sendMessage(
                        text = userPrompt,
                        maxOutputToken = 64,
                        thinkingConfig = ThinkingConfig(enableThinking = false)
                    )
                    val text = response.contents.contents
                        .filterIsInstance<Content.Text>()
                        .joinToString("") { it.text }
                        .ifBlank { response.toString() }
                    parseReplyLines(text)
                }
            }.getOrElse { emptyList() }
        }

        if (generated.size >= 2) {
            replyCache.put(cacheKey, generated)
        }
        generated
    }

    private fun resolveInstalledModelFile(): File? {
        for (option in LocalAiModelOption.entries) {
            val f = File(modelsDir, option.fileName)
            if (f.exists() && f.length() > 1_000_000L) return f
        }
        val custom = File(modelsDir, LocalAiModelOption.CUSTOM_FILE_NAME)
        return if (custom.exists() && custom.length() > 1_000_000L) custom else null
    }

    private fun getOrCreateEngineLocked(modelFile: File): Engine {
        val current = activeEngine
        if (current != null && activeEnginePath == modelFile.absolutePath && current.isInitialized) {
            return current
        }
        runCatching { activeEngine?.close() }
        activeEngine = null
        activeEnginePath = null

        val engine = Engine(
            EngineConfig(
                modelPath = modelFile.absolutePath,
                backend = Backend.CPU(threadCount = 4),
                maxNumTokens = 512,
                cacheDir = cacheDir.absolutePath
            )
        )
        engine.initialize()
        activeEngine = engine
        activeEnginePath = modelFile.absolutePath
        return engine
    }

    private suspend fun releaseEngineLocked() {
        engineMutex.withLock {
            runCatching { activeEngine?.close() }
            activeEngine = null
            activeEnginePath = null
        }
    }

    private fun deleteExistingModels() {
        modelsDir.listFiles()?.forEach { file ->
            if (!file.name.endsWith(".part")) {
                file.delete()
            }
        }
    }

    private fun openFollowingRedirects(startUrl: String): HttpURLConnection {
        var url = startUrl
        repeat(6) {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 20_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "NexText-Android")
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) error("Redirect without Location header")
                url = URL(URL(url), location).toString()
            } else {
                return conn
            }
        }
        error("Too many redirects while downloading model")
    }

    companion object {
        private val thinkBlockRegex = Regex("""<think>[\s\S]*?</think>""", RegexOption.IGNORE_CASE)
        private val prefixNoiseRegex = Regex("""^\s*(?:[-*•]+|\d+[.)])\s*""")

        internal fun parseReplyLines(rawOutput: String): List<String> {
            val cleaned = thinkBlockRegex.replace(rawOutput, "")
                .replace("<|im_end|>", "")
                .replace("<|endoftext|>", "")
            return cleaned
                .lineSequence()
                .map { line ->
                    prefixNoiseRegex.replace(line, "")
                        .trim()
                        .trim('"', '\'', '`', '*', ' ')
                }
                .filter { line ->
                    line.length in 1..44 &&
                        !line.startsWith("Note:", ignoreCase = true) &&
                        !line.startsWith("Here ", ignoreCase = true) &&
                        !line.startsWith("Sure,", ignoreCase = true) &&
                        !line.startsWith("Sure:", ignoreCase = true) &&
                        !line.endsWith(":")
                }
                .distinct()
                .take(4)
                .toList()
        }
    }
}
