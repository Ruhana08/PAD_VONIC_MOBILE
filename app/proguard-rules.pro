# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep Retrofit & Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class retrofit2.** { *; }
-keep class com.google.gson.** { *; }
-keep class com.example.vonic.data.remote.dto.** { *; }
-keep class com.example.vonic.data.model.** { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
