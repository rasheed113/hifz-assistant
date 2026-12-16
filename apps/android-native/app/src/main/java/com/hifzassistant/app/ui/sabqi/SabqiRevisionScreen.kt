package com.hifzassistant.app.ui.sabqi

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hifzassistant.app.data.local.model.SabaqWithRevisionStatus
import com.hifzassistant.app.domain.model.SurahNames
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SabqiRevisionScreen(
    onBack: () -> Unit,
    viewModel: SabqiRevisionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val processingSabaqIds by viewModel.processingSabaqIds.collectAsState()
    val actionError by viewModel.actionError.collectAsState()\n    val historyState by viewModel.historyState.collectAsState()\n    var selectedPortion by rememberSaveable { mutableStateOf<Long?>(null) }
    var surahSearch by rememberSaveable { mutableStateOf("") }

    BackHandler(onBack = onBack)

    if (selectedPortion != null) {
        val selected = (uiState as? SabqiRevisionUiState.Success)
            ?.let { state ->
                (state.portions + state.archivedPortions)
                    .firstOrNull { it.sabaq.id == selectedPortion }
            }
        if (selected != null) {
            SabqiHistoryScreen(
                portion = selected,
                historyState = historyState,
                onBack = { selectedPortion = null }
            )
            return
        }
    }

    val portions = when (val state = uiState) {
        is SabqiRevisionUiState.Success -> state.portions
        else -> emptyList()
    }
    val archivedPortions = when (val state = uiState) {
        is SabqiRevisionUiState.Success -> state.archivedPortions
        else -> emptyList()
    }
    val filteredPortions = portions.filter { portion ->
        val surahName = SurahNames.find(portion.sabaq.surahNumber)?.name
            ?: "Surah ${portion.sabaq.surahNumber}"
        surahName.contains(surahSearch.trim(), ignoreCase = true) ||
            portion.sabaq.surahNumber.toString() == surahSearch.trim()
    }
    val revisedCount = portions.count {
        it.revisionStatus.equals("Revised", ignoreCase = true)
    }
    val remainingCount = portions.size - revisedCount

    Scaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sabqi Revision",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Your Sabaq from the last 7 days",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onBack) {
                    Text("Back")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryCard(
                    label = "Total Portions",
                    count = portions.size,
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label = "Revised",
                    count = revisedCount,
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label = "Remaining",
                    count = remainingCount,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = surahSearch,
                onValueChange = { surahSearch = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search Surah") },
                placeholder = { Text("Enter Surah name or number") }
            )

            actionError?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = "Revision List",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            when (val state = uiState) {
                SabqiRevisionUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Loading revision list...")
                    }
                }

                SabqiRevisionUiState.Empty -> {
                    EmptyRevisionState(
                        message = "No Sabaq found in the last 7 days."
                    )
                }

                is SabqiRevisionUiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                }

                is SabqiRevisionUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (filteredPortions.isEmpty()) {
                            item {
                                EmptyRevisionState(
                                    message = if (surahSearch.isBlank()) {
                                        "No Sabaq found in the last 7 days."
                                    } else {
                                        "No Surah matches your search."
                                    }
                                )
                            }
                        } else {
                            items(
                                items = filteredPortions,
                                key = { "active-${it.sabaq.id}" }
                            ) { portion ->
                                RevisionListItem(
                                    portion = portion,
                                    isSaving = portion.sabaq.id in processingSabaqIds,
                                    onMarkRevised = { viewModel.markRevised(portion.sabaq.id) },
                                    onOpenHistory = {
                                        selectedPortion = portion.sabaq.id
                                        viewModel.loadHistory(portion.sabaq.id)
                                    }
                                )
                            }
                        }

                        item {
                            Text(
                                text = "Purani Sabqi History",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                            Text(
                                text = "Sabaq older than the last 7 days",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val filteredArchived = archivedPortions.filter { portion ->
                            val name = SurahNames.find(portion.sabaq.surahNumber)?.name
                                ?: "Surah ${portion.sabaq.surahNumber}"
                            name.contains(surahSearch.trim(), ignoreCase = true) ||
                                portion.sabaq.surahNumber.toString() == surahSearch.trim()
                        }
                        if (filteredArchived.isEmpty()) {
                            item {
                                EmptyRevisionState(
                                    message = if (archivedPortions.isEmpty()) {
                                        "No older Sabaq history yet."
                                    } else {
                                        "No older Sabaq matches your search."
                                    }
                                )
                            }
                        } else {
                            items(
                                items = filteredArchived,
                                key = { "archived-${it.sabaq.id}" }
                            ) { portion ->
                                ArchivedSabaqListItem(
                                    portion = portion,
                                    onOpenHistory = {
                                        selectedPortion = portion.sabaq.id
                                        viewModel.loadHistory(portion.sabaq.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    label: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RevisionListItem(
    portion: SabaqWithRevisionStatus,
    isSaving: Boolean,
    onMarkRevised: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val sabaq = portion.sabaq
    val surahName = SurahNames.find(sabaq.surahNumber)?.name
        ?: "Surah ${sabaq.surahNumber}"
    val date = LocalDate.ofEpochDay(sabaq.sabaqDate)
    val today = LocalDate.now()
    val dayLabel = when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> date.format(
            DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.ENGLISH)
        )
    }
    val isRevised = portion.revisionStatus.equals("Revised", ignoreCase = true)
    val statusColor = if (isRevised) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.tertiary
    }
    val statusContainer = if (isRevised) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = surahName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = statusContainer,
                    contentColor = statusColor,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (isRevised) "Revised" else "Pending",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Text(
                text = "Day: $dayLabel",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Ayat ${sabaq.ayahFrom} - ${sabaq.ayahTo}",
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = onOpenHistory) {
                Text("View Revision History")
            }
            TextButton(
                onClick = onMarkRevised,
                enabled = !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator()
                } else {
                    Text(if (isRevised) "Revise Again" else "Mark Revised")
                }
            }
        }
    }
}

@Composable
private fun EmptyRevisionState(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
