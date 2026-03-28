package com.qrscanner.app.scanner

import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

class QRCodeAnalyzer(
    private val onQRCodeDetected: (String, Int) -> Unit
) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient()
    private var isProcessing = false

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (isProcessing) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        isProcessing = true

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        scanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                for (barcode in barcodes) {
                    barcode.rawValue?.let { value ->
                        val type = barcode.valueType
                        onQRCodeDetected(value, type)
                    }
                }
            }
            .addOnFailureListener { exception ->
                Log.e("QRCodeAnalyzer", "Barcode scanning failed", exception)
            }
            .addOnCompleteListener {
                isProcessing = false
                imageProxy.close()
            }
    }

    companion object {
        fun getBarcodeTypeName(type: Int): String {
            return when (type) {
                Barcode.TYPE_URL -> "URL"
                Barcode.TYPE_WIFI -> "WiFi"
                Barcode.TYPE_EMAIL -> "Email"
                Barcode.TYPE_PHONE -> "Phone"
                Barcode.TYPE_SMS -> "SMS"
                Barcode.TYPE_GEO -> "Location"
                Barcode.TYPE_CONTACT_INFO -> "Contact"
                Barcode.TYPE_CALENDAR_EVENT -> "Calendar Event"
                Barcode.TYPE_ISBN -> "ISBN"
                Barcode.TYPE_PRODUCT -> "Product"
                Barcode.TYPE_DRIVER_LICENSE -> "Driver License"
                else -> "Text"
            }
        }
    }
}
