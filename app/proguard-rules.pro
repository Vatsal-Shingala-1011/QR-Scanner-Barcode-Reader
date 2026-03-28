# Proguard rules for QR Code Scanner

# Keep ML Kit barcode scanning
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# Keep Room entities
-keep class com.qrscanner.app.data.** { *; }

# Keep AdMob
-keep class com.google.android.gms.ads.** { *; }

# General Android rules
-keepattributes Signature
-keepattributes *Annotation*
