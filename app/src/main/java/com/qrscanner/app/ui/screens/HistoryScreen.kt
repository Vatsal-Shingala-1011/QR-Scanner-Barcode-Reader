package com.qrscanner.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.mlkit.vision.barcode.common.Barcode
import com.qrscanner.app.data.ScanResult
import com.qrscanner.app.ui.theme.ContactColor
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
import com.qrscanner.app.viewmodel.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    onNavigateBack: () -> Unit,
    onNavigateToResult: (String, String, Int) -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val allScans by viewModel.allScans.collectAsState()
    val favoriteScans by viewModel.favoriteScans.collectAsState()
    val showFavoritesOnly by viewModel.showFavoritesOnly.collectAsState()
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val displayedScans = if (showFavoritesOnly) favoriteScans else allScans

    // Pulsing animation for empty state
    val infiniteTransition = rememberInfiniteTransition(label = "history_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "empty_pulse"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "empty_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkNavy)
    ) {
        // Ambient gradient orbs
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.TopEnd)
                .graphicsLayer { translationX = 80f; translationY = -60f }
                .background(
                    Brush.radialGradient(
                        colors = listOf(NeonPurple.copy(alpha = 0.1f), Color.Transparent)
                    ),
                    CircleShape
                )
                .blur(50.dp)
        )
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.BottomStart)
                .graphicsLayer { translationX = -40f; translationY = 40f }
                .background(
                    Brush.radialGradient(
                        colors = listOf(NeonBlue.copy(alpha = 0.08f), Color.Transparent)
                    ),
                    CircleShape
                )
                .blur(40.dp)
        )

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Glass top bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 48.dp, bottom = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassBg)
                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                        text = if (showFavoritesOnly) "Favorites" else "Scan History",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )

                    // Favorites filter button
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (showFavoritesOnly) NeonPink.copy(alpha = 0.2f)
                                else GlassBg
                            )
                            .then(
                                if (showFavoritesOnly) Modifier.border(
                                    1.dp, NeonPink.copy(alpha = 0.4f), CircleShape
                                ) else Modifier
                            )
                            .clickable { viewModel.toggleFavoritesFilter() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (showFavoritesOnly) Icons.Default.Favorite
                            else Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = if (showFavoritesOnly) NeonPink else Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (displayedScans.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.Red.copy(alpha = 0.1f))
                                .clickable { showDeleteAllDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.DeleteSweep,
                                contentDescription = "Delete All",
                                tint = Color.Red.copy(alpha = 0.7f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (displayedScans.isEmpty()) {
                // Animated empty state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .scale(pulseScale),
                        contentAlignment = Alignment.Center
                    ) {
                        // Glow ring
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .border(
                                    2.dp,
                                    NeonBlue.copy(alpha = pulseAlpha * 0.3f),
                                    CircleShape
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(GlassBg)
                                .border(1.dp, GlassBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                tint = NeonBlue.copy(alpha = pulseAlpha)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = if (showFavoritesOnly) "No favorites yet"
                        else "No scans yet",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (showFavoritesOnly)
                            "Mark scans as favorite to see them here"
                        else
                            "Start scanning QR codes to build your history",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Count badge
                Box(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${displayedScans.size} scan${if (displayedScans.size != 1) "s" else ""}",
                        color = NeonBlue.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(
                        items = displayedScans,
                        key = { _, item -> item.id }
                    ) { index, scanResult ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(300, delayMillis = index * 50)) +
                                    slideInVertically(
                                        initialOffsetY = { it / 3 },
                                        animationSpec = tween(400, delayMillis = index * 50)
                                    )
                        ) {
                            GlassScanHistoryItem(
                                scanResult = scanResult,
                                onClick = {
                                    onNavigateToResult(
                                        scanResult.content,
                                        scanResult.type,
                                        scanResult.barcodeType
                                    )
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(scanResult) },
                                onCopy = {
                                    val clipboard = context.getSystemService(
                                        Context.CLIPBOARD_SERVICE
                                    ) as ClipboardManager
                                    val clip = ClipData.newPlainText(
                                        "QR Content", scanResult.content
                                    )
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                                },
                                onDelete = { viewModel.deleteScan(scanResult) }
                            )
                        }
                    }

                    // Bottom spacer for safe area
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }
    }

    // Delete all confirmation dialog - styled
    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            containerColor = DarkNavy.copy(alpha = 0.95f),
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.7f),
            title = { Text("Delete All Scans", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete all scan history? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAllScans()
                        showDeleteAllDialog = false
                    }
                ) {
                    Text("Delete All", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("Cancel", color = NeonBlue)
                }
            }
        )
    }
}

@Composable
private fun GlassScanHistoryItem(
    scanResult: ScanResult,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val typeColor = getHistoryTypeColor(scanResult.barcodeType)
    val typeIcon = getHistoryTypeIcon(scanResult.barcodeType)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (isPressed) 0.97f else 1f,
        label = "item_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(GlassBg)
            .border(
                1.dp,
                Brush.linearGradient(
                    colors = listOf(
                        GlassBorder,
                        typeColor.copy(alpha = 0.15f),
                        GlassBorder
                    )
                ),
                RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Type icon with glow background
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(typeColor.copy(alpha = 0.12f))
                    .border(1.dp, typeColor.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = typeIcon,
                    contentDescription = null,
                    tint = typeColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Content and metadata
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = scanResult.content,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Type badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(typeColor.copy(alpha = 0.1f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = scanResult.type,
                            color = typeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatTimestamp(scanResult.timestamp),
                        color = Color.White.copy(alpha = 0.35f),
                        fontSize = 11.sp
                    )
                }
            }

            // Action buttons - compact glass circles
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                GlassIconButton(
                    icon = Icons.Default.ContentCopy,
                    tint = Color.White.copy(alpha = 0.5f),
                    onClick = onCopy
                )
                GlassIconButton(
                    icon = if (scanResult.isFavorite) Icons.Default.Favorite
                    else Icons.Default.FavoriteBorder,
                    tint = if (scanResult.isFavorite) NeonPink else Color.White.copy(alpha = 0.5f),
                    onClick = onToggleFavorite
                )
                GlassIconButton(
                    icon = Icons.Default.Delete,
                    tint = Color.Red.copy(alpha = 0.5f),
                    onClick = onDelete
                )
            }
        }
    }
}

@Composable
private fun GlassIconButton(
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = tint
        )
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff / 60_000}m ago"
        diff < 86_400_000 -> "${diff / 3_600_000}h ago"
        diff < 604_800_000 -> "${diff / 86_400_000}d ago"
        else -> SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}

private fun getHistoryTypeIcon(barcodeType: Int): ImageVector {
    return when (barcodeType) {
        Barcode.TYPE_URL -> Icons.Default.Language
        Barcode.TYPE_WIFI -> Icons.Default.Wifi
        Barcode.TYPE_EMAIL -> Icons.Default.Email
        Barcode.TYPE_PHONE -> Icons.Default.Phone
        Barcode.TYPE_GEO -> Icons.Default.LocationOn
        else -> Icons.Default.TextSnippet
    }
}

private fun getHistoryTypeColor(barcodeType: Int): Color {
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
