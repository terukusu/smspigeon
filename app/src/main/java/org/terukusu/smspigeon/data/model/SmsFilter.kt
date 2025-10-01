package org.terukusu.smspigeon.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sms_filters")
data class SmsFilter(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val enabled: Boolean = true,
    val forwardEmail: String, // 転送先メールアドレス
    val priority: Int = 0, // 優先度（高い値が先に評価される）
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)