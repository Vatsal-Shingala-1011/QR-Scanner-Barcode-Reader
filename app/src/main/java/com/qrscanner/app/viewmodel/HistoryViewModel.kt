package com.qrscanner.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qrscanner.app.data.ScanHistoryDatabase
import com.qrscanner.app.data.ScanResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val database = ScanHistoryDatabase.getDatabase(application)
    private val dao = database.scanResultDao()

    val allScans: StateFlow<List<ScanResult>> = dao.getAllScans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteScans: StateFlow<List<ScanResult>> = dao.getFavoriteScans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _showFavoritesOnly = MutableStateFlow(false)
    val showFavoritesOnly: StateFlow<Boolean> = _showFavoritesOnly.asStateFlow()

    fun toggleFavoritesFilter() {
        _showFavoritesOnly.value = !_showFavoritesOnly.value
    }

    fun toggleFavorite(scanResult: ScanResult) {
        viewModelScope.launch {
            dao.updateScan(scanResult.copy(isFavorite = !scanResult.isFavorite))
        }
    }

    fun deleteScan(scanResult: ScanResult) {
        viewModelScope.launch {
            dao.deleteScan(scanResult)
        }
    }

    fun deleteAllScans() {
        viewModelScope.launch {
            dao.deleteAllScans()
        }
    }
}
