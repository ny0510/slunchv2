# Project-specific R8 rules.
#
# Libraries ship their own consumer keep rules (React Native, AndroidX, Firebase,
# Play services, Sentry, OkHttp, Kotlin coroutines), and AGP adds them to the build.
# Do not add package-wide rules such as `-keep class androidx.** { *; }` here:
# they stop R8 from shrinking, optimizing and renaming that code, and Google Play
# requires at least 25% on each of those scores for apps with more than 10 MB of DEX.
# Keep only what this app loads by reflection or JNI.

# 위젯: AppWidgetProvider, RemoteViewsService, Worker 클래스는 매니페스트/WorkManager가 이름으로 생성
-keep class kr.ny64.slunchv2.widget.** { *; }
-keep public class * extends android.appwidget.AppWidgetProvider { *; }

# 앱 진입점
-keep class kr.ny64.slunchv2.MainActivity { *; }
-keep class kr.ny64.slunchv2.MainApplication { *; }

# Hermes: 네이티브 코드가 이름으로 호출
-keep class com.facebook.hermes.unicode.** { *; }

# 빌드 경고 무시 (keep 규칙과 무관, 누락 클래스 경고만 끔)
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn com.facebook.react.**
-dontwarn kotlin.**
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn io.sentry.**
-dontwarn androidx.**
-dontwarn java.lang.invoke.StringConcatFactory

# 속성 유지
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes Exceptions
-keepattributes InnerClasses
-keepattributes EnclosingMethod
