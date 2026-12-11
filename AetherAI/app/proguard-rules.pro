# NOUS R8 / ProGuard Rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Kotlin & Coroutines
-dontwarn kotlinx.coroutines.**
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# OkHttp & Okio
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Google Tink Crypto
-dontwarn com.google.crypto.tink.**
# Tink 1.24.0 supplies consumer rules for its generated protobuf messages. Keep only those narrow dependency rules; do not pin every Tink class.

# Keep NOUS data models
-keep class com.aetherai.app.data.** { *; }

# Build341: collect R8 evidence before narrowing any broad keep rules.
-printusage
-printseeds
