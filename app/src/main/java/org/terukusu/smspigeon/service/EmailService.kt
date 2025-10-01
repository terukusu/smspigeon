package org.terukusu.smspigeon.service

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.terukusu.smspigeon.data.EmailSettings
import java.util.Properties
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

class EmailService(private val settings: EmailSettings) {

    suspend fun sendEmail(to: String, subject: String, body: String) = withContext(Dispatchers.IO) {
        try {
            val props = Properties().apply {
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", settings.useTls.toString())
                put("mail.smtp.host", settings.smtpServer)
                put("mail.smtp.port", settings.smtpPort.toString())
                put("mail.smtp.ssl.trust", settings.smtpServer)

                if (!settings.useTls) {
                    put("mail.smtp.ssl.enable", "true")
                    put("mail.smtp.socketFactory.port", settings.smtpPort.toString())
                    put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory")
                }

                put("mail.smtp.connectiontimeout", "10000")
                put("mail.smtp.timeout", "10000")
                put("mail.smtp.writetimeout", "10000")
            }

            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(settings.username, settings.password)
                }
            })

            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(settings.username))
                setRecipients(Message.RecipientType.TO, InternetAddress.parse(to))
                setSubject(subject)
                setText(body)
            }

            Transport.send(message)
            Log.d("EmailService", "Email sent successfully to $to")
        } catch (e: Exception) {
            Log.e("EmailService", "Failed to send email", e)
            throw e
        }
    }
}