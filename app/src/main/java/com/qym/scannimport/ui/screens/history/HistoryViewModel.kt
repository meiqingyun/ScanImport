package com.qym.scannimport.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qym.scannimport.data.model.ScanRecord
import com.qym.scannimport.data.repository.ScanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val scanRepository: ScanRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow<String?>(null)
    val selectedDate = _selectedDate.asStateFlow()

    private val _availableDates = MutableStateFlow<List<String>>(emptyList())
    val availableDates = _availableDates.asStateFlow()

    private val _records = MutableStateFlow<List<ScanRecord>>(emptyList())
    val records = _records.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    init {
        loadAvailableDates()
    }

    private fun loadAvailableDates() {
        viewModelScope.launch {
            scanRepository.availableDates.collect { dates ->
                _availableDates.value = dates
                if (dates.isNotEmpty() && _selectedDate.value == null) {
                    selectDate(dates.first())
                }
            }
        }
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
        loadRecordsForDate(date)
    }

    private fun loadRecordsForDate(date: String) {
        viewModelScope.launch {
            _isLoading.value = true
            scanRepository.getRecordsByDate(date).collect { recordList ->
                _records.value = recordList
                _isLoading.value = false
            }
        }
    }
}
