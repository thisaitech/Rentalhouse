package com.example.rentalhub.ui.admin.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.ReportPeriod
import com.example.rentalhub.domain.model.ReportType
import com.example.rentalhub.domain.model.ReportsSnapshot
import com.example.rentalhub.domain.usecase.BuildReportsSnapshotUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val buildReportsSnapshot: BuildReportsSnapshotUseCase
) : ViewModel() {

    private val _period = MutableStateFlow(ReportPeriod.THIS_MONTH)
    val period: StateFlow<ReportPeriod> = _period.asStateFlow()

    private val _selectedReport = MutableStateFlow(ReportType.OVERVIEW)
    val selectedReport: StateFlow<ReportType> = _selectedReport.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val snapshot: StateFlow<ReportsSnapshot> = _period
        .flatMapLatest { period -> buildReportsSnapshot(period) }
        .onEach { _isLoading.value = false }
        .catch {
            _isLoading.value = false
            emit(ReportsSnapshot())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportsSnapshot())

    fun selectPeriod(period: ReportPeriod) {
        if (_period.value == period) return
        _isLoading.value = true
        _period.value = period
    }

    fun selectReport(type: ReportType) {
        _selectedReport.value = type
    }
}
