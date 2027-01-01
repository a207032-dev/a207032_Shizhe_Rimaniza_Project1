package com.example.medimate

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// 屏幕 2：药物列表（Summary List）
@Composable
fun MedicationListScreen(
    viewModel: MedicationViewModel,
    onMedicationClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onBack: () -> Unit
) {
    val medications = viewModel.medications

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(title = "My Medications", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "${medications.size} medications · ${viewModel.takenCount()} taken",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            if (medications.isEmpty()) {
                Text(
                    text = "No medications yet. Tap the button below to add one.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            medications.forEachIndexed { index, med ->
                MedicationCard(med = med, onClick = { onMedicationClick(index) })
            }
        }
        Button(
            onClick = onAddClick,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Text("+ Add medication")
        }
    }
}
