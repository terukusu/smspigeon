package org.terukusu.smspigeon.data

data class EmailSettings(
    val smtpServer: String = "smtp.gmail.com",
    val smtpPort: Int = 587,
    val useTls: Boolean = true,
    val username: String = "",
    val password: String = "",
    val isEnabled: Boolean = false
)
