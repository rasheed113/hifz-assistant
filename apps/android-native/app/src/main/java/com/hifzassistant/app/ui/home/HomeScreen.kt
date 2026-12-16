package com.hifzassistant.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hifzassistant.app.domain.model.Sabaq
import com.hifzassistant.app.domain.model.SurahNames
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    onAddSabaq: () -> Unit,
    onEditSabaq: (Sabaq) -> Unit,
    viewModel: SabaqViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var pendingDelete by remember { mutableStateOf<Sabaq?>(null) }

    Scaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Hifz Assistant",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "My Sabaq",
                style = MaterialTheme.typography.titleLarge
            )

            when (val state = uiState) {
                SabaqUiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Loading Sabaq...")
                    }
                }

                SabaqUiState.Empty -> {
                    EmptySabaqState(onAddSabaq)
                }

                is SabaqUiState.Success -> {
                    state.message?.let {
                        Text(it, color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall)
                    }
                    state.sabaqList.forEach { sabaq ->
                        SabaqCard(
                            sabaq = sabaq,
                            onEdit = { onEditSabaq(sabaq) },
                            onDelete = { pendingDelete = sabaq }
                        )
                    }
                    Button(onClick = onAddSabaq, modifier = Modifier.fillMaxWidth()) {
                        Text("Add Sabaq")
                    }
                }

                is SabaqUiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (state.sabaqList.isEmpty()) {
                        Button(onClick = onAddSabaq, modifier = Modifier.fillMaxWidth()) {
                            Text("Add Sabaq")
                        }
                    } else {
                        state.sabaqList.forEach { sabaq ->
                            SabaqCard(
                                sabaq = sabaq,
                                onEdit = { onEditSabaq(sabaq) },
                                onDelete = { pendingDelete = sabaq }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { sabaq ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete Sabaq?") },
            text = {
                Text("Are you sure you want to delete this Sabaq? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSabaq(sabaq.id)
                        pendingDelete = null
                    }
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun EmptySabaqState(onAddSabaq: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Abhi koi Sabaq save nahi hua",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Button(onClick = onAddSabaq) {
            Text("Add Sabaq")
        }
    }
}

@Composable
private fun SabaqCard(
    sabaq: Sabaq,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val surahName = SurahNames.find(sabaq.surahNumber)?.name
        ?: "Surah ${sabaq.surahNumber}"
    val date = LocalDate.ofEpochDay(sabaq.sabaqDate).format(
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
    )

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = surahName,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Ayat ${sabaq.ayahFrom} - ${sabaq.ayahTo}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = date,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Text("Edit")
                }
                OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) {
                    Text("Delete")
                }
            }
        }
    }
}
