# 保留 Android 组件与反射入口
-keep class com.hxcf.drive.** { *; }
-keep class org.json.** { *; }
-dontwarn org.json.**
-keepattributes *Annotation*, InnerClasses, Signature, SourceFile, LineNumberTable
