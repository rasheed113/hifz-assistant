package com.hifzassistant.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hifzassistant.app.domain.model.Sabaq
import com.hifzassistant.app.ui.home.AddSabaqScreen
import com.hifzassistant.app.ui.home.HomeScreen
import com.hifzassistant.app.ui.sabqi.SabqiRevisionScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var showingAddSabaq by rememberSaveable {
                        mutableStateOf(false)
                    }
                    var showingSabqiRevision by rememberSaveable {
                        mutableStateOf(false)
                    }
                    var editingSabaq by remember {
                        mutableStateOf<Sabaq?>(null)
                    }

                    when {
                        showingAddSabaq -> {
                            AddSabaqScreen(
                                onBack = {
                                    showingAddSabaq = false
                                    editingSabaq = null
                                },
                                existingSabaq = editingSabaq
                            )
                        }

                        showingSabqiRevision -> {
                            SabqiRevisionScreen(
                                onBack = { showingSabqiRevision = false }
                            )
                        }

                        else -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                androidx.compose.foundation.layout.Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    OutlinedButton(
                                        onClick = { showingSabqiRevision = true }
                                    ) {
                                        Text("Sabqi Revision")
                                    }
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    HomeScreen(
                                        onAddSabaq = {
                                            editingSabaq = null
                                            showingAddSabaq = true
                                        },
                                        onEditSabaq = { sabaq ->
                                            editingSabaq = sabaq
                                            showingAddSabaq = true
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
}
