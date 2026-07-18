# Keep our application classes
-keep class com.notesjojoh.mg.** { *; }

# Keep data classes for serialization
-keepclassmembers class com.notesjojoh.mg.data.** {
    *;
}

# Keep Kotlin serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.** {
    *;
}
-keep class kotlinx.serialization.json.** { *; }

# Keep Compose
-keep class androidx.compose.** { *; }
-keep class androidx.compose.material3.** { *; }

# Keep Material Icons
-keep class androidx.compose.material.icons.** { *; }

# Keep DataStore
-keep class androidx.datastore.** { *; }
