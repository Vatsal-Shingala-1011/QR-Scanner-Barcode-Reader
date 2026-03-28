package com.qrscanner.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.qrscanner.app.MainActivity
import com.qrscanner.app.R
import com.qrscanner.app.data.ScanHistoryDatabase

class QRScannerWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val scanCount = try {
            val db = ScanHistoryDatabase.getDatabase(context)
            db.scanResultDao().getScanCount()
        } catch (_: Exception) {
            0
        }

        provideContent {
            WidgetContent(scanCount = scanCount)
        }
    }
}

@Composable
private fun WidgetContent(scanCount: Int) {
    val cyan = ColorProvider(R.color.widget_cyan)
    val white = ColorProvider(R.color.widget_white)
    val dimWhite = ColorProvider(R.color.widget_dim_white)
    val darkText = ColorProvider(R.color.widget_dark_text)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(R.drawable.widget_bg))
            .clickable(actionStartActivity<MainActivity>())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_qr),
                contentDescription = "QR Scanner",
                modifier = GlanceModifier.size(26.dp),
                colorFilter = ColorFilter.tint(cyan)
            )

            Spacer(modifier = GlanceModifier.width(10.dp))

            Text(
                text = "QR Scanner",
                style = TextStyle(
                    color = white,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = GlanceModifier.width(8.dp))

            Text(
                text = "·  $scanCount scans",
                style = TextStyle(
                    color = dimWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            )

            Spacer(modifier = GlanceModifier.defaultWeight())

            Box(
                modifier = GlanceModifier
                    .background(ImageProvider(R.drawable.widget_btn_bg))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⬡ Scan",
                    style = TextStyle(
                        color = darkText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

class QRScannerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QRScannerWidget()
}
