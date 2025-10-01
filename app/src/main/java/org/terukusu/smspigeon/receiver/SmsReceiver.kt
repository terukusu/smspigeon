package org.terukusu.smspigeon.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.terukusu.smspigeon.data.AppDatabase
import org.terukusu.smspigeon.data.model.SmsLog
import org.terukusu.smspigeon.service.EmailService

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)

            messages.forEach { message ->
                val sender = message.originatingAddress ?: "Unknown"
                val body = message.messageBody
                val timestamp = message.timestampMillis

                Log.d("SmsReceiver", "Received SMS from $sender: $body")

                // バックグラウンドでSMSを処理
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        processSms(context, sender, body, timestamp)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    private suspend fun processSms(context: Context, sender: String, body: String, timestamp: Long) {
        try {
            val db = AppDatabase.getDatabase(context)
            val filterDao = db.smsFilterDao()
            val ruleDao = db.filterRuleDao()
            val logDao = db.smsLogDao()
            val settingsRepository = org.terukusu.smspigeon.data.SettingsRepository(context)

            val filters = filterDao.getActiveFilters()

            var matchedFilter: org.terukusu.smspigeon.data.model.SmsFilter? = null
            for (filter in filters) {
                val rules = ruleDao.getRulesForFilter(filter.id)
                if (matchesFilter(sender, body, rules)) {
                    matchedFilter = filter
                    break
                }
            }

            val smsLog = SmsLog(
                sender = sender,
                body = body,
                receivedAt = timestamp,
                filterId = matchedFilter?.id,
                forwardedEmail = matchedFilter?.forwardEmail,
                forwarded = false
            )
            val logId = logDao.insert(smsLog)

            if (matchedFilter != null) {
                val emailSettings = settingsRepository.getEmailSettings()
                if (emailSettings.isEnabled) {
                    val emailService = EmailService(emailSettings)
                    val subject = String.format(context.getString(org.terukusu.smspigeon.R.string.sms_forward_subject), sender)
                    val emailBody = buildEmailBody(context, sender, body, timestamp, matchedFilter)

                    try {
                        emailService.sendEmail(matchedFilter.forwardEmail, subject, emailBody)
                        logDao.markAsForwarded(logId, System.currentTimeMillis())
                        Log.d("SmsReceiver", "Email sent successfully to ${matchedFilter.forwardEmail}")
                    } catch (e: Exception) {
                        logDao.setError(logId, e.message ?: "Unknown error")
                        Log.e("SmsReceiver", "Failed to send email", e)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("SmsReceiver", "Error processing SMS", e)
        }
    }

    private fun matchesFilter(sender: String, body: String, rules: List<org.terukusu.smspigeon.data.model.FilterRule>): Boolean {
        if (rules.isEmpty()) return false

        var result = false

        for ((index, rule) in rules.withIndex()) {
            val value = when (rule.field) {
                org.terukusu.smspigeon.data.model.RuleField.SENDER -> sender
                org.terukusu.smspigeon.data.model.RuleField.BODY -> body
            }

            val matches = if (rule.useRegex) {
                try {
                    value.contains(Regex(rule.pattern))
                } catch (e: Exception) {
                    Log.e("SmsReceiver", "Invalid regex pattern: ${rule.pattern}", e)
                    false
                }
            } else {
                value.contains(rule.pattern, ignoreCase = true)
            }

            if (index == 0) {
                result = matches
            } else {
                result = when (rule.operator) {
                    org.terukusu.smspigeon.data.model.RuleOperator.AND -> result && matches
                    org.terukusu.smspigeon.data.model.RuleOperator.OR -> result || matches
                }
            }
        }

        return result
    }

    private fun buildEmailBody(
        context: Context,
        sender: String,
        body: String,
        timestamp: Long,
        filter: org.terukusu.smspigeon.data.model.SmsFilter
    ): String {
        val dateStr = java.text.SimpleDateFormat("yyyy/MM/dd HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date(timestamp))

        return String.format(context.getString(org.terukusu.smspigeon.R.string.sms_forward_body), filter.name, sender, dateStr, body)
    }
}