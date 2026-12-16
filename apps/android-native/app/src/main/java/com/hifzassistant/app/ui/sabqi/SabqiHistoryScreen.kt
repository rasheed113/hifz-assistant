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
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hifzassistant.app.data.local.entity.SabqiRevisionEntity
import com.hifzassistant.app.data.local.model.SabaqWithRevisionStatus
import com.hifzassistant.app.domain.model.SurahNames
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SabqiHistoryScreen(
    portion: SabaqWithRevisionStatus,
    historyState: SabqiHistoryUiState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val sabaq = portion.sabaq
    val surahName = SurahNames.find(sabaq.surahNumber)?.name
        ?: "Surah ${sabaq.surahNumber}"
    val revisions = (historyState as? SabqiHistoryUiState.Success)?.revisions.orEmpty()
    val lastRevision = revisions.maxByOrNull { it.revisedAt }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Revision History",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = surahName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Ayat ${sabaq.ayahFrom} - ${sabaq.ayahTo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onBack) { Text("Back") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HistorySummaryCard(
                    label = "Total Revisions",
                    value = if (historyState is SabqiHistoryUiState.Success) {
                        revisions.size.toString()
                    } else {
                        "—"
                    },
                    modifier = Modifier.weight(1f)
                )
                HistorySummaryCard(
                    label = "Last Revision",
                    value = lastRevision?.let { formatDate(it.revisionDate) } ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "Revision Dates",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            when (historyState) {
                SabqiHistoryUiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(8.dp))
                        Text("Loading revision history...")
                    }
                }
                SabqiHistoryUiState.Empty -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("No revisions recorded for this Sabaq yet.")
                    }
                }
                is SabqiHistoryUiState.Error -> {
                    Text(
                        text = historyState.message,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is SabqiHistoryUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(
                            items = historyState.revisions,
                            key = { it.id }
                        ) { revision ->
                            RevisionHistoryRow(revision)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistorySummaryCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RevisionHistoryRow(revision: SabqiRevisionEntity) {
    val exactTime = Instant.ofEpochMilli(revision.revisedAt)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = formatDate(revision.revisionDate),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Revised at $exactTime",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatDate(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).format(
        DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", Locale.ENGLISH)
    )

@Composable
fun ArchivedSabaqListItem(
    portion: SabaqWithRevisionStatus,
    onOpenHistory: () -> Unit
) {
    val sabaq = portion.sabaq
    val name = SurahNames.find(sabaq.surahNumber)?.name
        ?: "Surah ${sabaq.surahNumber}"
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = "Sabaq date: ${formatDate(sabaq.sabaqDate)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text("Ayat ${sabaq.ayahFrom} - ${sabaq.ayahTo}")
            TextButton(onClick = onOpenHistory) { Text("View Old Revision History") }
        }
    }
}
