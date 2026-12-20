# Keep Activity classes so the system can instantiate them.
-keep public class * extends androidx.activity.ComponentActivity
-keep public class * extends android.app.Activity

# Preserve kotlinx.serialization metadata for SaveState.
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.happypuppy.sunnyscoopcove.domain.**$$serializer { *; }
-keepclassmembers class com.happypuppy.sunnyscoopcove.domain.** {
    *** Companion;
}

# Preserve line numbers in release stack traces, hide original source filenames.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
