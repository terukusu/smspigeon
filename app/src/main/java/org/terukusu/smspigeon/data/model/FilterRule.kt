package org.terukusu.smspigeon.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "filter_rules",
    foreignKeys = [
        ForeignKey(
            entity = SmsFilter::class,
            parentColumns = ["id"],
            childColumns = ["filterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("filterId")]
)
data class FilterRule(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val filterId: Long,
    val operator: RuleOperator, // AND または OR
    val field: RuleField, // sender または body
    val pattern: String, // 正規表現パターン
    val useRegex: Boolean = false, // 正規表現を使用するか
    val order: Int = 0 // 表示順序
)

enum class RuleOperator {
    AND, OR
}

enum class RuleField {
    SENDER, BODY
}
