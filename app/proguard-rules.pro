# AstraJLauncher Proguard Rules

# Servisler ve Erişilebilirlik Servisi
-keep class com.astraj.launcher.diagnostic.TwAccessibilityService { *; }
-keep class com.astraj.launcher.service.TopwayBtLogcatService { *; }
-keep class com.astraj.launcher.service.AstraMediaNotificationListenerService { *; }

# Diagnostic ve reflection ile erişilen kendi sınıflarımız
-keep class com.astraj.launcher.diagnostic.** { *; }

# Topway sistem sınıfları için uyarıları bastır
-dontwarn android.tw.**
-dontwarn com.tw.**
