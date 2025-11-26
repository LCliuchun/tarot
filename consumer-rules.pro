
-keep class cn.aiyo.fne.tarot.model.** { *; }
-keep class cn.aiyo.fne.tarot.bean.** { *; }

-dontwarn com.google.gson.**
-keep class com.google.gson.** { *; }
-dontwarn io.noties.markwon.**
-keep class io.noties.markwon.** { *; }
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }
-dontwarn okio.**
-keep class okio.** {*;}
-keep interface okio.** {*;}
#retrofit2
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-dontwarn retrofit2.converter.**
-keep class retrofit2.converter.** { *; }
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface * extends <1>
-keep,allowoptimization,allowshrinking,allowobfuscation class kotlin.coroutines.Continuation
-if interface * { @retrofit2.http.* public *** *(...); }
-keep,allowoptimization,allowshrinking,allowobfuscation class <3>
-keep,allowoptimization,allowshrinking,allowobfuscation class retrofit2.Response

# Glide 混淆规则
-dontwarn com.bumptech.glide.**
-keep public class com.bumptech.glide.** { *; }
-keep public enum com.bumptech.glide.load.resource.bitmap.ImageHeaderParser$** {
    **[] $VALUES;
    public *;
}
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep public class * extends com.bumptech.glide.module.AppGlideModule
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}

