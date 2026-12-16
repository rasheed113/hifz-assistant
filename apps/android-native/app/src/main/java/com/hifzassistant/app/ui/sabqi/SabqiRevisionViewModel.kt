package com.hifzassistant.app.ui.sabqi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hifzassistant.app.data.local.dao.SabaqDao
import com.hifzassistant.app.data.local.dao.SabqiDao
import com.hifzassistant.app.data.local.entity.SabqiRevisionEntity
import com.hifzassistant.app.data.local.model.SabaqWithRevisionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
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
    private val sabaqDao: SabaqDao,
    private val sabqiDao: SabqiDao
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<SabqiRevisionUiState>(SabqiRevisionUiState.Loading)
    val uiState: StateFlow<SabqiRevisionUiState> = _uiState.asStateFlow()

    private val _processingSabaqIds = MutableStateFlow<Set<Long>>(emptySet())
    val processingSabaqIds: StateFlow<Set<Long>> = _processingSabaqIds.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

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

    fun markRevised(sabaqId: Long) {
        if (sabaqId in _processingSabaqIds.value) return

        viewModelScope.launch {
            _processingSabaqIds.value = _processingSabaqIds.value + sabaqId
            _actionError.value = null
            try {
                val sabaq = sabaqDao.getSabaqById(sabaqId)
                    ?: error("The selected Sabaq could not be found.")

                val now = System.currentTimeMillis()
                sabqiDao.insertRevision(
                    SabqiRevisionEntity(
                        sabaqId = sabaq.id,
                        surahNumber = sabaq.surahNumber,
                        ayahFrom = sabaq.ayahFrom,
                        ayahTo = sabaq.ayahTo,
                        sabaqDate = sabaq.sabaqDate,
                        revisionDate = LocalDate.now().toEpochDay(),
                        revisedAt = now,
                        createdAt = now
                    )
                )
            } catch (error: Exception) {
                _actionError.value =
                    error.message ?: "Unable to save this revision. Please try again."
            } finally {
                _processingSabaqIds.value = _processingSabaqIds.value - sabaqId
            }
        }
    }
}
