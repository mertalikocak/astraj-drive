# AstraJLauncher Proguard Rules

# Servisler
-keep class com.astraj.launcher.service.TopwayBtLogcatService { *; }
-keep class com.astraj.launcher.service.AstraMediaNotificationListenerService { *; }

# Topway sistem sınıfları için uyarıları bastır
-dontwarn android.tw.**
-dontwarn com.tw.**
