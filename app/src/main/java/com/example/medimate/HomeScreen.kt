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

// 屏幕 1：首页（菜单 / Dashboard）
@Composable
fun HomeScreen(
    viewModel: MedicationViewModel,
    onOpenList: () -> Unit,
    onOpenAdd: () -> Unit,
    onOpenReport: () -> Unit,
    onOpenHistory: () -> Unit
) {
    // 下一个还没服用的药（数据来自 ViewModel）
    val nextDose = viewModel.medications.firstOrNull { !it.taken }

    Column(modifier = Modifier.fillMaxSize()) {
        TopBar()
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            DateStrip()
            SummaryCard(
                taken = viewModel.takenCount(),
                total = viewModel.medications.size
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Next dose", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = if (nextDose != null) "${nextDose.name} · ${nextDose.time}"
                        else "All done for today! 🎉",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Text(
                text = "Menu",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
            )
            MenuCard("📋", "My Medications", "See all your medicines", onOpenList)
            MenuCard("➕", "Add Medication", "Create a new reminder", onOpenAdd)
            MenuCard("📊", "Adherence Report", "See how well you are doing", onOpenReport)
            MenuCard("🩺", "Dose History", "Review past doses for your doctor", onOpenHistory)
        }
    }
}
