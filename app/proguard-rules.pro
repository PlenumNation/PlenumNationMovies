# Keep Compose and Kotlin metadata untouched; R8 full mode is disabled in gradle.properties.
-dontwarn androidx.compose.**
-keep class com.nh.plenumnationmovies.model.** { *; }
