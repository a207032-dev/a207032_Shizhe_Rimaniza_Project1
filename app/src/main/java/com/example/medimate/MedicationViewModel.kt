package com.example.medimate

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// 整个 App 只有这一个 ViewModel，所有屏幕共用它。
// 数据只存在内存里（没有使用 Room 或云服务），屏幕旋转时不会丢。
class MedicationViewModel : ViewModel() {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault())

    // 药物列表
    val medications = mutableStateListOf(
        Medication("Vitamin D", "1 tablet · After breakfast", "8:00 AM", true, "💊", "Helps bone health. Take with food.", "Vitamin D deficiency / bone health"),
        Medication("Metformin", "500 mg · With meal", "1:00 PM", true, "💊", "Take with a meal to reduce stomach upset.", "Type 2 diabetes"),
        Medication("Omega-3", "1 capsule · After lunch", "2:00 PM", false, "🟡", "Store in a cool, dry place.", "High triglycerides / heart health"),
        Medication("Calcium", "2 tablets · Before bed", "9:30 PM", false, "⚪", "Drink a full glass of water.", "Bone health")
    )

    // 服药记录（历史）：每次标记为已服用，就多一条
    val doseLogs = mutableStateListOf<DoseLog>()

    init {
        // 一开始已经是"已服用"的药，补上今天的记录
        val today = dateFormat.format(Date())
        medications.filter { it.taken }.forEach {
            doseLogs.add(DoseLog(it.name, "$today, ${it.time}"))
        }
    }

    // 新增一条药（Add 屏幕调用）
    fun addMedication(name: String, dose: String, time: String, condition: String) {
        medications.add(Medication(name = name, dose = dose, time = time, condition = condition))
    }

    // 切换已服用 / 未服用（Detail 屏幕调用），同时更新服药记录
    fun toggleTaken(index: Int) {
        if (index in medications.indices) {
            val current = medications[index]
            if (current.taken) {
                // 撤销：删掉这个药最近的一条记录
                val last = doseLogs.indexOfLast { it.medicationName == current.name }
                if (last >= 0) doseLogs.removeAt(last)
            } else {
                // 标记已服用：记下当前时间
                doseLogs.add(DoseLog(current.name, dateTimeFormat.format(Date())))
            }
            medications[index] = current.copy(taken = !current.taken)
        }
    }

    // 删除一条药（历史记录保留）
    fun removeMedication(index: Int) {
        if (index in medications.indices) {
            medications.removeAt(index)
        }
    }

    // 某个药最近一次服用的时间（没有记录就返回 null）
    fun lastTaken(name: String): String? =
        doseLogs.lastOrNull { it.medicationName == name }?.takenAt

    // ---------- 计算 / 处理（Report 屏幕使用）----------
    fun takenCount(): Int = medications.count { it.taken }

    fun pendingCount(): Int = medications.size - takenCount()

    // 服药完成率 = 已服用 ÷ 总数 × 100
    fun adherencePercent(): Int =
        if (medications.isEmpty()) 0 else takenCount() * 100 / medications.size

    fun markAllTaken() {
        val now = dateTimeFormat.format(Date())
        for (i in medications.indices) {
            val med = medications[i]
            if (!med.taken) {
                doseLogs.add(DoseLog(med.name, now))
                medications[i] = med.copy(taken = true)
            }
        }
    }

    // 重置今天：全部变回未服用，并清掉今天的记录
    fun resetAll() {
        val today = dateFormat.format(Date())
        doseLogs.removeAll { it.takenAt.startsWith(today) }
        for (i in medications.indices) {
            medications[i] = medications[i].copy(taken = false)
        }
    }
}
