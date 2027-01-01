package com.example.medimate

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// 屏幕 6：服药历史（可以直接拿给医生看）
@Composable
fun HistoryScreen(
    viewModel: MedicationViewModel,
    onBack: () -> Unit
) {
    val medications = viewModel.medications
    val logs = viewModel.doseLogs

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(title = "Dose History", onBack = onBack)
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Show this summary to your doctor",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "For reference only. Always follow your doctor's advice.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            // 卡片 1：每个药的概况（治疗什么、最近一次什么时候吃的）
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Medication summary",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (medications.isEmpty()) {
                        Text(
                            text = "No medications yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    medications.forEach { med ->
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = "${med.emoji} ${med.name} · ${med.dose}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "Treats: ${med.condition}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Last taken: ${viewModel.lastTaken(med.name) ?: "No record yet"}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // 卡片 2：完整服药记录，最新的在最上面
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Dose log (newest first)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (logs.isEmpty()) {
                        Text(
                            text = "No doses recorded yet. Mark a dose as taken to see it here.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    logs.reversed().forEach { log ->
                        InfoRow(label = log.medicationName, value = log.takenAt)
                    }
                }
            }
        }
    }
}
