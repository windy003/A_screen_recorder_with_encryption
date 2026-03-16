# Add project specific ProGuard rules here.

# CameraX
-keep class androidx.camera.** { *; }

# ViewBinding 生成类不能混淆
-keep class com.example.screenrecorder.databinding.** { *; }

# 保留前台 Service（系统通过类名启动）
-keep class com.example.screenrecorder.service.RecordingService { *; }

# 保留 Activity（AndroidManifest 中按类名注册）
-keep class com.example.screenrecorder.MainActivity { *; }
-keep class com.example.screenrecorder.ActivationActivity { *; }

# LicenseManager 可以混淆，无需保留

