# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.elevatenote.app.data.entity.** { *; }

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Keep data classes
-keep class com.elevatenote.app.data.entity.Note { *; }
-keep class com.elevatenote.app.data.entity.Category { *; }
-keep class com.elevatenote.app.data.entity.Tag { *; }
