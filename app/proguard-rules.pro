# Règles ProGuard/R8 spécifiques au projet.
# Room, Hilt et kotlinx.serialization fournissent déjà leurs propres règles consumer ;
# ce fichier ne contient que ce qui leur est propre à ce projet.

# kotlinx.serialization : conserve les sérialiseurs générés pour les DTO de créatures.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclasseswithmembers class com.grimoire.dnd.data.**.*$$serializer {
    *** Companion;
    *** INSTANCE;
}
-keepclassmembers class com.grimoire.dnd.data.** {
    *** Companion;
}
