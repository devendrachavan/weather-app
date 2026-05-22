# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Uncomment this to preserve the line number information for
# debugging stack traces.
-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
-renamesourcefileattribute SourceFile

# Gson Rules: preserve serialization annotations and DTO model structures
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.snapwork.weatherapp.data.remote.** { *; }

# Domain Models preservation (ensure clean mappings and state flows)
-keep class com.snapwork.weatherapp.domain.** { *; }

# Retrofit Rules: keep annotations and HTTP interface methods
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keepclassmembers class * {
    @retrofit2.http.** <methods>;
}

# Room Rules: keep database structures and generated Implementations
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.**
-keep class *__Impl { *; }

# OkHttp Rules: keep socket and public suffix details
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# Coroutines Rules: prevent dispatcher factories from being stripped
-dontwarn kotlinx.coroutines.**
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.coroutines.android.AndroidDispatcherFactory {
    public *** createDispatcher(...);
}

# Hilt & Dagger Rules: ensure DI works flawlessly in release builds
-keep class * extends dagger.hilt.internal.GeneratedComponent
-keep class * extends dagger.hilt.internal.GeneratedComponentManager
-keep class * extends dagger.hilt.internal.UnsafeCasts
-keep @dagger.hilt.EntryPoint class * { *; }

# Lifecycle ViewModels preservation
-dontwarn androidx.lifecycle.**
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Jetpack DataStore Session Management
-dontwarn androidx.datastore.**

# Jetpack Compose Compiler Compatibility
-dontwarn androidx.compose.**