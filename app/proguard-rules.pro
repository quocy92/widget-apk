# ProGuard rules for Đồng hồ Thời tiết
-keepattributes *Annotation*
-keep class com.weatherclock.vn.widgets.** { *; }
-keep class com.weatherclock.vn.receivers.** { *; }
-keep class com.weatherclock.vn.workers.** { *; }
-dontwarn com.google.zxing.**
