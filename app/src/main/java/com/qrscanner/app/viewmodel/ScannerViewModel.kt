package com.qrscanner.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qrscanner.app.data.ScanHistoryDatabase
import com.qrscanner.app.data.ScanResult
import com.qrscanner.app.scanner.QRCodeAnalyzer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScannerViewModel(application: Application) : AndroidViewModel(application) {

    private val database = ScanHistoryDatabase.getDatabase(application)
    private val dao = database.scanResultDao()

    private val _scannedResult = MutableStateFlow<ScanResult?>(null)
    val scannedResult: StateFlow<ScanResult?> = _scannedResult.asStateFlow()

    private val _isScanning = MutableStateFlow(true)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _flashEnabled = MutableStateFlow(false)
    val flashEnabled: StateFlow<Boolean> = _flashEnabled.asStateFlow()

    private val _scanCount = MutableStateFlow(0)
    val scanCount: StateFlow<Int> = _scanCount.asStateFlow()

    init {
        viewModelScope.launch {
            _scanCount.value = dao.getScanCount()
        }
    }

    fun onQRCodeScanned(content: String, barcodeType: Int) {
        if (!_isScanning.value) return

        _isScanning.value = false

        val typeName = QRCodeAnalyzer.getBarcodeTypeName(barcodeType)
        val scanResult = ScanResult(
            content = content,
            type = typeName,
            barcodeType = barcodeType
        )

        viewModelScope.launch {
            val id = dao.insertScan(scanResult)
            _scannedResult.value = scanResult.copy(id = id)
            _scanCount.value = dao.getScanCount()
        }
    }

    fun resumeScanning() {
        _scannedResult.value = null
        _isScanning.value = true
    }

    fun toggleFlash() {
        _flashEnabled.value = !_flashEnabled.value
    }
}
