# ML Kit discovers its ComponentRegistrar implementations through the merged manifest and
# instantiates them reflectively. AGP 9's R8 full mode strips their no-arg constructors, which
# leaves the ML Kit component graph empty and crashes the code scanner with a null
# SharedPrefManager. Keep the entry points and the scanner implementation.
-keep class com.google.mlkit.common.internal.CommonComponentRegistrar { <init>(); }
-keep class com.google.mlkit.vision.common.internal.VisionCommonRegistrar { <init>(); }
-keep class * implements com.google.firebase.components.ComponentRegistrar { <init>(); }
-keep class com.google.mlkit.vision.codescanner.** { *; }
-keep class com.google.android.gms.internal.mlkit_code_scanner.** { *; }
