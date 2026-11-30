# Obfuscate everything into one flat package with short names
-repackageclasses ''
-allowaccessmodification

# Strip all logging from the release build
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
}

# Remove source file names and line numbers from stack traces
-renamesourcefileattribute ''
-keepattributes !SourceFile,!LineNumberTable

# ML Kit finds its components by reflection: keep the library itself (our own code stays obfuscated)
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_barcode** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_common** { *; }
-keep class com.google.firebase.components.** { *; }
