package com.qrscanner.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.vision.barcode.common.Barcode
import com.qrscanner.app.ui.theme.ContactColor
import com.qrscanner.app.ui.theme.DarkCard
import com.qrscanner.app.ui.theme.DarkNavy
import com.qrscanner.app.ui.theme.EmailColor
import com.qrscanner.app.ui.theme.GlassBg
import com.qrscanner.app.ui.theme.GlassBorder
import com.qrscanner.app.ui.theme.LocationColor
import com.qrscanner.app.ui.theme.NeonBlue
import com.qrscanner.app.ui.theme.NeonGreen
import com.qrscanner.app.ui.theme.NeonPink
import com.qrscanner.app.ui.theme.NeonPurple
import com.qrscanner.app.ui.theme.PhoneColor
import com.qrscanner.app.ui.theme.TextColor
import com.qrscanner.app.ui.theme.UrlColor
import com.qrscanner.app.ui.theme.WifiColor

@Composable
fun ResultScreen(
    scannedContent: String,
    scannedType: String,
    barcodeType: Int,
    onNavigateBack: () -> Unit,
    onScanAgain: () -> Unit
) {
    val context = LocalContext.current
    val typeIcon = getTypeIcon(barcodeType)
    val typeColor = getTypeColor(barcodeType)

    // Entry animations
    val iconScale = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    val buttonsAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        iconScale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 300f))
    }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(200)
        contentAlpha.animateTo(1f, tween(500))
    }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(400)
        buttonsAlpha.animateTo(1f, tween(500))
    }

    // Pulsing glow on the success icon
    val infiniteTransition = rememberInfiniteTransition(label = "result_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkNavy)
    ) {
        // Gradient background orbs
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopEnd)
                .graphicsLayer { translationX = 100f; translationY = -80f }
                .background(
                    Brush.radialGradient(
                        colors = listOf(typeColor.copy(alpha = 0.15f), Color.Transparent)
                    ),
                    CircleShape
                )
                .blur(60.dp)
        )
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.BottomStart)
                .graphicsLayer { translationX = -60f; translationY = 60f }
                .background(
                    Brush.radialGradient(
                        colors = listOf(NeonPurple.copy(alpha = 0.12f), Color.Transparent)
                    ),
                    CircleShape
                )
                .blur(50.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 16.dp, bottom = 32.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Glass top bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassBg)
                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GlassBg)
                            .clickable(onClick = onNavigateBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Scan Result",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Animated success icon with glow
            Box(
                modifier = Modifier
                    .scale(iconScale.value)
                    .size(100.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer glow ring
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .drawBehind {
                            drawCircle(
                                color = typeColor.copy(alpha = glowAlpha * 0.3f),
                                radius = size.minDimension / 2
                            )
                        }
                )
                // Inner circle
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    typeColor.copy(alpha = 0.25f),
                                    typeColor.copy(alpha = 0.1f)
                                )
                            )
                        )
                        .border(
                            2.dp,
                            Brush.linearGradient(
                                colors = listOf(typeColor, typeColor.copy(alpha = 0.3f))
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = typeIcon,
                        contentDescription = null,
                        tint = typeColor,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Type badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(typeColor.copy(alpha = 0.15f))
                    .border(1.dp, typeColor.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Text(
                    text = scannedType.uppercase(),
                    color = typeColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Content glass card with animated entry
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = contentAlpha.value; translationY = (1f - contentAlpha.value) * 40f }
                    .clip(RoundedCornerShape(20.dp))
                    .background(GlassBg)
                    .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(typeColor)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SCANNED CONTENT",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = scannedContent,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Actions with animated entry
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = buttonsAlpha.value; translationY = (1f - buttonsAlpha.value) * 60f },
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Primary action based on type
                when (barcodeType) {
                    Barcode.TYPE_URL -> {
                        NeonActionButton(
                            text = "Open in Browser",
                            icon = Icons.Default.Language,
                            gradientColors = listOf(NeonBlue, NeonPurple),
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(scannedContent))
                                context.startActivity(intent)
                            }
                        )
                    }
                    Barcode.TYPE_EMAIL -> {
                        NeonActionButton(
                            text = "Send Email",
                            icon = Icons.Default.Email,
                            gradientColors = listOf(NeonPurple, NeonPink),
                            onClick = {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:$scannedContent")
                                }
                                context.startActivity(intent)
                            }
                        )
                    }
                    Barcode.TYPE_PHONE -> {
                        NeonActionButton(
                            text = "Call Number",
                            icon = Icons.Default.Phone,
                            gradientColors = listOf(NeonGreen, NeonBlue),
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$scannedContent"))
                                context.startActivity(intent)
                            }
                        )
                    }
                    Barcode.TYPE_SMS -> {
                        NeonActionButton(
                            text = "Send SMS",
                            icon = Icons.Default.Sms,
                            gradientColors = listOf(NeonBlue, NeonGreen),
                            onClick = {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("smsto:$scannedContent")
                                }
                                context.startActivity(intent)
                            }
                        )
                    }
                    Barcode.TYPE_GEO -> {
                        NeonActionButton(
                            text = "Open in Maps",
                            icon = Icons.Default.LocationOn,
                            gradientColors = listOf(NeonPink, NeonPurple),
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(scannedContent))
                                context.startActivity(intent)
                            }
                        )
                    }
                    Barcode.TYPE_WIFI -> {
                        NeonActionButton(
                            text = "Copy WiFi Details",
                            icon = Icons.Default.Wifi,
                            gradientColors = listOf(NeonPurple, NeonBlue),
                            onClick = { copyToClipboard(context, scannedContent) }
                        )
                    }
                }

                // Copy & Share row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassSmallButton(
                        text = "Copy",
                        icon = Icons.Default.ContentCopy,
                        modifier = Modifier.weight(1f),
                        onClick = { copyToClipboard(context, scannedContent) }
                    )
                    GlassSmallButton(
                        text = "Share",
                        icon = Icons.Default.Share,
                        modifier = Modifier.weight(1f),
                        onClick = { shareContent(context, scannedContent) }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Scan Again - gradient button
                val scanInteraction = remember { MutableInteractionSource() }
                val scanPressed by scanInteraction.collectIsPressedAsState()
                val scanScale by animateFloatAsState(
                    if (scanPressed) 0.95f else 1f,
                    label = "scan_scale"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(scanScale)
                        .height(58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NeonBlue, NeonPurple, NeonPink)
                            )
                        )
                        .clickable(
                            interactionSource = scanInteraction,
                            indication = null,
                            onClick = onScanAgain
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Scan Again",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NeonActionButton(
    text: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (isPressed) 0.96f else 1f,
        label = "btn_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = gradientColors.map { it.copy(alpha = 0.2f) }
                )
            )
            .border(
                1.dp,
                Brush.horizontalGradient(
                    colors = gradientColors.map { it.copy(alpha = 0.5f) }
                ),
                RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = gradientColors.first(),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun GlassSmallButton(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (isPressed) 0.94f else 1f,
        label = "glass_btn"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(GlassBg)
            .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("QR Code Content", text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
}

private fun shareContent(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share QR Content"))
}

private fun getTypeIcon(barcodeType: Int): ImageVector {
    return when (barcodeType) {
        Barcode.TYPE_URL -> Icons.Default.Language
        Barcode.TYPE_WIFI -> Icons.Default.Wifi
        Barcode.TYPE_EMAIL -> Icons.Default.Email
        Barcode.TYPE_PHONE -> Icons.Default.Phone
        Barcode.TYPE_SMS -> Icons.Default.Sms
        Barcode.TYPE_GEO -> Icons.Default.LocationOn
        else -> Icons.Default.TextSnippet
    }
}

private fun getTypeColor(barcodeType: Int): Color {
    return when (barcodeType) {
        Barcode.TYPE_URL -> UrlColor
        Barcode.TYPE_WIFI -> WifiColor
        Barcode.TYPE_EMAIL -> EmailColor
        Barcode.TYPE_PHONE -> PhoneColor
        Barcode.TYPE_GEO -> LocationColor
        Barcode.TYPE_CONTACT_INFO -> ContactColor
        else -> TextColor
    }
}
