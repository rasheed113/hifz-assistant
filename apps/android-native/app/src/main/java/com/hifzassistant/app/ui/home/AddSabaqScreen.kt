package com.hifzassistant.app.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hifzassistant.app.domain.model.Sabaq
import com.hifzassistant.app.domain.model.SurahNames
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSabaqScreen(
    onBack: () -> Unit,
    existingSabaq: Sabaq? = null,
    viewModel: SabaqViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var surahQuery by rememberSaveable(existingSabaq?.id) {
        mutableStateOf(existingSabaq?.let {
            SurahNames.find(it.surahNumber)?.name.orEmpty()
        }.orEmpty())
    }
    var selectedSurahNumber by rememberSaveable(existingSabaq?.id) {
        mutableStateOf(existingSabaq?.surahNumber)
    }
    var surahMenuExpanded by remember { mutableStateOf(false) }
    var ayahFromText by rememberSaveable(existingSabaq?.id) {
        mutableStateOf(existingSabaq?.ayahFrom?.toString().orEmpty())
    }
    var ayahToText by rememberSaveable(existingSabaq?.id) {
        mutableStateOf(existingSabaq?.ayahTo?.toString().orEmpty())
    }
    var selectedDateEpochDay by rememberSaveable(existingSabaq?.id) {
        mutableStateOf(existingSabaq?.sabaqDate ?: LocalDate.now().toEpochDay())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationMessage by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(viewModel) {
        viewModel.saveEvents.collect { onBack() }
    }

    BackHandler(onBack = onBack)

    val filteredSurahs = remember(surahQuery) {
        SurahNames.all.filter {
            it.name.contains(surahQuery.trim(), ignoreCase = true) ||
                it.number.toString() == surahQuery.trim()
        }
    }
    val selectedDate = LocalDate.ofEpochDay(selectedDateEpochDay)
    val formattedDate = selectedDate.format(
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (existingSabaq == null) "Add Sabaq" else "Edit Sabaq",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = if (existingSabaq == null) {
                "Select the Surah, ayah range and date for your new lesson."
            } else {
                "Update the Surah, ayah range or date for this Sabaq."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = "Surah",
            style = MaterialTheme.typography.labelLarge
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = surahQuery,
                onValueChange = {
                    surahQuery = it
                    selectedSurahNumber = null
                    surahMenuExpanded = true
                    validationMessage = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (it.isFocused) surahMenuExpanded = true },
                label = { Text("Search Surah by name or number") },
                placeholder = { Text("e.g. Al-Fatihah or 1") },
                singleLine = true,
                isError = validationMessage != null && selectedSurahNumber == null
            )
            DropdownMenu(
                expanded = surahMenuExpanded && filteredSurahs.isNotEmpty(),
                onDismissRequest = { surahMenuExpanded = false },
                modifier = Modifier.fillMaxWidth(0.92f)
            ) {
                filteredSurahs.forEach { surah ->
                    DropdownMenuItem(
                        text = { Text("${surah.number}. ${surah.name}") },
                        onClick = {
                            selectedSurahNumber = surah.number
                            surahQuery = surah.name
                            surahMenuExpanded = false
                            validationMessage = null
                            focusManager.clearFocus()
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = ayahFromText,
                onValueChange = {
                    ayahFromText = it.filter(Char::isDigit)
                    validationMessage = null
                },
                modifier = Modifier.weight(1f),
                label = { Text("Ayat From") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                isError = validationMessage != null
            )
            OutlinedTextField(
                value = ayahToText,
                onValueChange = {
                    ayahToText = it.filter(Char::isDigit)
                    validationMessage = null
                },
                modifier = Modifier.weight(1f),
                label = { Text("Ayat To") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                isError = validationMessage != null
            )
        }

        Text(
            text = "Sabaq Date",
            style = MaterialTheme.typography.labelLarge
        )
        OutlinedTextField(
            value = formattedDate,
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true },
            readOnly = true,
            label = { Text("Date") },
            trailingIcon = {
                TextButton(onClick = { showDatePicker = true }) {
                    Text("Choose")
                }
            }
        )

        validationMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (uiState is SabaqUiState.Error && validationMessage == null) {
            Text(
                text = (uiState as SabaqUiState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = {
                val surahNumber = selectedSurahNumber
                val ayahFrom = ayahFromText.toIntOrNull()
                val ayahTo = ayahToText.toIntOrNull()
                validationMessage = when {
                    surahNumber == null -> "Please select a Surah from the list."
                    ayahFrom == null -> "Enter a valid starting ayah."
                    ayahTo == null -> "Enter a valid ending ayah."
                    else -> viewModel.validateSabaq(surahNumber, ayahFrom, ayahTo)
                }

                if (validationMessage == null) {
                    focusManager.clearFocus()
                    if (existingSabaq == null) {
                        viewModel.saveSabaq(
                            surahNumber = surahNumber!!,
                            ayahFrom = ayahFrom!!,
                            ayahTo = ayahTo!!,
                            sabaqDate = selectedDateEpochDay
                        )
                    } else {
                        viewModel.updateSabaq(
                            existingSabaq.copy(
                                surahNumber = surahNumber!!,
                                ayahFrom = ayahFrom!!,
                                ayahTo = ayahTo!!,
                                sabaqDate = selectedDateEpochDay
                            )
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (existingSabaq == null) "Save Sabaq" else "Update Sabaq")
        }
    }

    if (showDatePicker) {
        val initialMillis = selectedDate
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDateEpochDay = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toEpochDay()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
