# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
# 基本保留规则
-keepattributes *Annotation*, Signature, InnerClasses, Exceptions


-keep class cn.aiyo.fne.tarot.**.*Binding {*;}
-keep class cn.aiyo.fne.tarot.databinding.** {*;}

# 保留R文件及其成员
-keep class cn.aiyo.fne.tarot.R$* { *; }

# 保留所有公开类及其公共成员
-keep public class cn.aiyo.fne.tarot.** {
    public *;
}

# 保留View相关方法
-keepclassmembers public class * extends android.view.View {
    void set*(***);
    *** get*();
}

# 保留自定义控件
-keep class cn.aiyo.fne.tarot.widget.** { *; }
-keep class cn.aiyo.fne.tarot.utils.** { *; }

# 保留数据模型类
-keep class cn.aiyo.fne.tarot.model.** { *; }
-keep class cn.aiyo.fne.tarot.bean.** { *; }
-keep class cn.aiyo.fne.tarot.net.** { *; }

# 保留接口
-keep interface cn.aiyo.fne.tarot.** { *; }

# 保留枚举
-keepclassmembers enum cn.aiyo.fne.tarot.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# 保留Parcelable实现类
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# 保留Serializable实现类
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
}

# 保留native方法
-keepclasseswithmembernames class * {
    native <methods>;
}

# 保留回调方法
-keepclassmembers class * {
    void *(**On*Listener);
}

# 保留注解
-keepattributes *Annotation*
-keep @interface cn.aiyo.fne.tarot.annotation.*

# 保留资源文件
-keepclassmembers class **.R$* {
    public static <fields>;
}

# 保留Activity基类
-keep public class * extends android.app.Activity