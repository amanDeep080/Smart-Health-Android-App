# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep Room entities
-keep class com.example.smarthealthtracker.data.database.** { *; }

# Keep ViewModels
-keep class com.example.smarthealthtracker.viewmodel.** { *; }

# Keep Repository classes
-keep class com.example.smarthealthtracker.repository.** { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# DataStore
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite$Builder {
  <methods>;
}