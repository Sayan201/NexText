-keep class com.nextext.sms.data.backup.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-dontwarn kotlinx.serialization.**

# --- MMS send stack (android-smsmms) -------------------------------------------
# The library resolves its own receivers by class name through the package manager and hands
# ClassName objects to PendingIntent, so R8 must keep the component names literal.
-keep class com.klinker.android.send_message.** { *; }
-keep class com.google.android.mms.** { *; }
-keep class com.android.mms.** { *; }
-dontwarn com.klinker.android.send_message.**
-dontwarn com.google.android.mms.**
-dontwarn org.apache.http.**

# --- On-device LiteRT-LM inference ----------------------------------------------
-keep class com.google.ai.edge.litertlm.** { *; }
-keep class com.google.ai.edge.litert.** { *; }
-dontwarn com.google.ai.edge.litertlm.**
