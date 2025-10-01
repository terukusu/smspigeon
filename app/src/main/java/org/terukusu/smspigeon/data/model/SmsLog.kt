package org.terukusu.smspigeon.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sms_logs",
    foreignKeys = [
        ForeignKey(
            entity = SmsFilter::class,
            parentColumns = ["id"],
            childColumns = ["filterId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("filterId")]
)
data class SmsLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sender: String,
    val body: String,
    val receivedAt: Long,
    val filterId: Long?, // マッチしたフィルターのID
    val forwardedEmail: String?, // 転送先メールアドレス
    val forwarded: Boolean = false,
    val forwardedAt: Long? = null,
    val errorMessage: String? = null
) {
    fun getMessagePreview(maxLength: Int = 50): String {
        return if (body.length <= maxLength) {
            body
        } else {
            body.take(maxLength) + "..."
        }
    }
}