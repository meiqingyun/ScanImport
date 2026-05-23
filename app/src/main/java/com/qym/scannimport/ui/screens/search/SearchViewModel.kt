package com.qym.scannimport.ui.screens.search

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
class SearchViewModel @Inject constructor(
    private val scanRepository: ScanRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<ScanRecord>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    fun updateQuery(query: String) {
        _searchQuery.value = query
        if (query.isNotEmpty()) {
            search(query)
        } else {
            _searchResults.value = emptyList()
        }
    }

    private fun search(query: String) {
        viewModelScope.launch {
            _isSearching.value = true
            scanRepository.searchRecords(query).collect { results ->
                _searchResults.value = results
                _isSearching.value = false
            }
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }
}
