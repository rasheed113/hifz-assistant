package com.hifzassistant.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hifzassistant.app.domain.model.Sabaq
import com.hifzassistant.app.domain.model.SurahAyahCounts
import com.hifzassistant.app.domain.repository.SabaqRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

sealed interface SabaqUiState {
    data object Loading : SabaqUiState
    data object Empty : SabaqUiState
    data class Success(
        val sabaqList: List<Sabaq>,
        val message: String? = null
    ) : SabaqUiState
    data class Error(
        val message: String,
        val sabaqList: List<Sabaq> = emptyList()
    ) : SabaqUiState
}

@HiltViewModel
class SabaqViewModel @Inject constructor(
    private val repository: SabaqRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SabaqUiState>(SabaqUiState.Loading)
    private val _saveEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val saveEvents = _saveEvents.asSharedFlow()
    val uiState: StateFlow<SabaqUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        loadSabaq()
    }

    fun loadSabaq() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            repository.observeAllSabaq()
                .onStart { _uiState.value = SabaqUiState.Loading }
                .catch { error ->
                    _uiState.value = SabaqUiState.Error(
                        error.message ?: "Unable to load Sabaq records.",
                        currentSabaqList()
                    )
                }
                .collect { records ->
                    _uiState.value = if (records.isEmpty()) {
                        SabaqUiState.Empty
                    } else {
                        SabaqUiState.Success(records)
                    }
                }
        }
    }

    fun validateSabaq(
        surahNumber: Int,
        ayahFrom: Int,
        ayahTo: Int
    ): String? {
        if (surahNumber !in 1..114) {
            return "Surah number must be between 1 and 114."
        }
        if (ayahFrom < 1) {
            return "Starting ayah must be at least 1."
        }
        if (ayahTo < ayahFrom) {
            return "Ending ayah cannot be before the starting ayah."
        }

        val totalAyahs = SurahAyahCounts.ayahCountFor(surahNumber)
            ?: return "Ayah metadata is unavailable for this Surah."

        if (ayahTo > totalAyahs) {
            return "Surah $surahNumber has only $totalAyahs ayahs."
        }
        return null
    }

    fun saveSabaq(
        surahNumber: Int,
        ayahFrom: Int,
        ayahTo: Int,
        sabaqDate: Long
    ) {
        val validationError = validateSabaq(surahNumber, ayahFrom, ayahTo)
        if (validationError != null) {
            publishError(validationError)
            return
        }

        viewModelScope.launch {
            _uiState.value = SabaqUiState.Loading
            try {
                val now = System.currentTimeMillis()
                repository.saveSabaq(
                    Sabaq(
                        surahNumber = surahNumber,
                        ayahFrom = ayahFrom,
                        ayahTo = ayahTo,
                        sabaqDate = sabaqDate,
                        createdAt = now,
                        updatedAt = now
                    )
                )
                publishCurrentRecords("Sabaq saved successfully.")
                _saveEvents.emit(Unit)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                publishError(error.message ?: "Unable to save Sabaq.")
            }
        }
    }

    fun updateSabaq(sabaq: Sabaq) {
        val validationError = validateSabaq(
            sabaq.surahNumber,
            sabaq.ayahFrom,
            sabaq.ayahTo
        )
        if (validationError != null) {
            publishError(validationError)
            return
        }

        viewModelScope.launch {
            _uiState.value = SabaqUiState.Loading
            try {
                val updated = repository.updateSabaq(
                    sabaq.copy(updatedAt = System.currentTimeMillis())
                )
                if (!updated) {
                    publishError("Sabaq record was not found.")
                } else {
                    publishCurrentRecords("Sabaq updated successfully.")
                    _saveEvents.emit(Unit)
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                publishError(error.message ?: "Unable to update Sabaq.")
            }
        }
    }

    fun deleteSabaq(id: Long) {
        viewModelScope.launch {
            _uiState.value = SabaqUiState.Loading
            try {
                val deleted = repository.deleteSabaq(id)
                if (!deleted) {
                    publishError("Sabaq record was not found.")
                } else {
                    publishCurrentRecords("Sabaq deleted successfully.")
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                publishError(error.message ?: "Unable to delete Sabaq.")
            }
        }
    }

    private suspend fun publishCurrentRecords(message: String) {
        val records = repository.observeAllSabaq().first()
        _uiState.value = if (records.isEmpty()) {
            SabaqUiState.Empty
        } else {
            SabaqUiState.Success(records, message)
        }
    }

    private fun currentSabaqList(): List<Sabaq> =
        when (val state = _uiState.value) {
            is SabaqUiState.Success -> state.sabaqList
            is SabaqUiState.Error -> state.sabaqList
            else -> emptyList()
        }

    private fun publishError(message: String) {
        _uiState.value = SabaqUiState.Error(message, currentSabaqList())
    }
}
