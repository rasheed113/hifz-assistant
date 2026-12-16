package com.hifzassistant.app.ui.sabqi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hifzassistant.app.data.local.dao.SabaqDao
import com.hifzassistant.app.data.local.model.SabaqWithRevisionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface SabqiRevisionUiState {
    data object Loading : SabqiRevisionUiState
    data object Empty : SabqiRevisionUiState
    data class Success(
        val portions: List<SabaqWithRevisionStatus>
    ) : SabqiRevisionUiState
    data class Error(val message: String) : SabqiRevisionUiState
}

@HiltViewModel
class SabqiRevisionViewModel @Inject constructor(
    sabaqDao: SabaqDao
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<SabqiRevisionUiState>(SabqiRevisionUiState.Loading)
    val uiState: StateFlow<SabqiRevisionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sabaqDao.getSabaqForLast7DaysWithRevisionStatus()
                .catch { error ->
                    _uiState.value = SabqiRevisionUiState.Error(
                        error.message ?: "Unable to load the revision list."
                    )
                }
                .collect { portions ->
                    _uiState.value = if (portions.isEmpty()) {
                        SabqiRevisionUiState.Empty
                    } else {
                        SabqiRevisionUiState.Success(portions)
                    }
                }
        }
    }
}
