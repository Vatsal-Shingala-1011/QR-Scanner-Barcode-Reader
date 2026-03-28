package com.qrscanner.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanResult(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val type: String,
    val barcodeType: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)
