package com.example.medimate

// 数据类 (data class)：描述"一条药物"的信息
data class Medication(
    val name: String,
    val dose: String,
    val time: String,
    val taken: Boolean = false,
    val emoji: String = "💊",
    val note: String = "No notes yet.",
    val condition: String = "Not specified"      // 这个药治疗什么（老师的建议）
)

// 数据类：一次服药记录（老师的建议：记录什么时候吃过，方便给医生看）
data class DoseLog(
    val medicationName: String,
    val takenAt: String
)
