# Keep Kotlinx Serialization generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.cassettedeck.app.data.**$$serializer { *; }
-keepclassmembers class com.cassettedeck.app.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.cassettedeck.app.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
