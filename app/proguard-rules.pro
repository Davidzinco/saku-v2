-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, AnnotationDefault
-keep class com.saku.v2.data.model.** { *; }

# kotlinx.serialization (R8 Full Mode safe)
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.saku.v2.**$$serializer { *; }
-keepclassmembers class com.saku.v2.** {
    *** Companion;
}
-keepclasseswithmembers class com.saku.v2.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable class * { *; }
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keep class kotlinx.serialization.KSerializer { *; }
-dontwarn kotlinx.serialization.**

# Kyant Liquid Glass Backdrop & Shapes
-keep class com.kyant.backdrop.** { *; }
-keep class com.kyant.shapes.** { *; }
-dontwarn com.kyant.backdrop.**
-dontwarn com.kyant.shapes.**

# Coil 3
-keep class coil3.** { *; }
-dontwarn coil3.**

# Google Play Services Auth
-keep class com.google.android.gms.auth.** { *; }
-dontwarn com.google.android.gms.auth.**
