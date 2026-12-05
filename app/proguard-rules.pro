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

# --- LinguaLearn ---
# Gson/Retrofit : les modèles sont sérialisés par réflexion, ne pas renommer leurs champs.
-keepattributes Signature, *Annotation*, InnerClasses, EnclosingMethod
-keep class com.example.lingualearn.OllamaRequest { *; }
-keep class com.example.lingualearn.OllamaResponse { *; }
-keep class com.example.lingualearn.quiz.QuizQuestion { *; }
-keep class com.example.lingualearn.data.local.** { *; }
-keepattributes SourceFile,LineNumberTable
