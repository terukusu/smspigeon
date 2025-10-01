package org.terukusu.smspigeon

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import org.terukusu.smspigeon.data.EmailSettings
import org.terukusu.smspigeon.data.SettingsRepository
import org.terukusu.smspigeon.databinding.FragmentEmailSettingsBinding
import org.terukusu.smspigeon.service.EmailService

class EmailSettingsFragment : Fragment() {

    private var _binding: FragmentEmailSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var settingsRepository: SettingsRepository
    private var isSendingTestEmail = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEmailSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        settingsRepository = SettingsRepository(requireContext())
        loadSettings()

        // 暗号化方式ラジオボタンの変更リスナー
        binding.encryptionRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            val useTls = checkedId == R.id.tlsRadio
            if (binding.smtpServerEdit.text.toString() == "smtp.gmail.com") {
                binding.smtpPortEdit.setText(if (useTls) "587" else "465")
            }
        }

        // 保存ボタン
        binding.saveButton.setOnClickListener {
            saveSettings()
        }

        // テストメール送信ボタン
        binding.testEmailButton.setOnClickListener {
            sendTestEmail()
        }
    }

    private fun loadSettings() {
        val settings = settingsRepository.getEmailSettings()

        binding.enableSwitch.isChecked = settings.isEnabled
        binding.smtpServerEdit.setText(settings.smtpServer)
        binding.smtpPortEdit.setText(settings.smtpPort.toString())
        binding.senderEmailEdit.setText(settings.username)
        binding.appPasswordEdit.setText(settings.password)

        if (settings.useTls) {
            binding.tlsRadio.isChecked = true
        } else {
            binding.sslRadio.isChecked = true
        }
    }

    private fun saveSettings() {
        val smtpServer = binding.smtpServerEdit.text.toString().trim()
        val smtpPortStr = binding.smtpPortEdit.text.toString().trim()
        val username = binding.senderEmailEdit.text.toString().trim()
        val password = binding.appPasswordEdit.text.toString().trim()
        val isEnabled = binding.enableSwitch.isChecked

        // バリデーション
        if (smtpServer.isEmpty()) {
            Snackbar.make(binding.root, getString(R.string.error_smtp_server_required), Snackbar.LENGTH_SHORT).show()
            return
        }

        val smtpPort = smtpPortStr.toIntOrNull()
        if (smtpPort == null || smtpPort !in 1..65535) {
            Snackbar.make(binding.root, getString(R.string.error_smtp_port_invalid), Snackbar.LENGTH_SHORT).show()
            return
        }

        if (username.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(username).matches()) {
            Snackbar.make(binding.root, getString(R.string.error_username_invalid), Snackbar.LENGTH_SHORT).show()
            return
        }

        if (password.isEmpty()) {
            Snackbar.make(binding.root, getString(R.string.error_password_required), Snackbar.LENGTH_SHORT).show()
            return
        }

        // 有効フラグがOFFの場合は確認
        if (!isEnabled) {
            com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.email_enable_dialog_title))
                .setMessage(getString(R.string.email_enable_dialog_message))
                .setPositiveButton(getString(R.string.email_enable_dialog_yes)) { _, _ ->
                    // ONにして保存
                    binding.enableSwitch.isChecked = true
                    saveSettingsInternal(smtpServer, smtpPort, username, password, true)
                }
                .setNegativeButton(getString(R.string.email_enable_dialog_no)) { _, _ ->
                    // OFFのまま保存
                    saveSettingsInternal(smtpServer, smtpPort, username, password, false)
                }
                .show()
        } else {
            saveSettingsInternal(smtpServer, smtpPort, username, password, true)
        }
    }

    private fun saveSettingsInternal(smtpServer: String, smtpPort: Int, username: String, password: String, isEnabled: Boolean) {
        val useTls = binding.tlsRadio.isChecked
        val settings = EmailSettings(
            smtpServer = smtpServer,
            smtpPort = smtpPort,
            useTls = useTls,
            username = username,
            password = password,
            isEnabled = isEnabled
        )

        settingsRepository.saveEmailSettings(settings)

        Snackbar.make(binding.root, getString(R.string.msg_settings_saved), Snackbar.LENGTH_SHORT).show()
    }

    private fun sendTestEmail() {
        if (isSendingTestEmail) {
            return
        }

        val smtpServer = binding.smtpServerEdit.text.toString().trim()
        val smtpPortStr = binding.smtpPortEdit.text.toString().trim()
        val username = binding.senderEmailEdit.text.toString().trim()
        val password = binding.appPasswordEdit.text.toString().trim()
        val recipientEmail = binding.testRecipientEdit.text.toString().trim()

        if (smtpServer.isEmpty()) {
            Snackbar.make(binding.root, getString(R.string.error_smtp_server_required), Snackbar.LENGTH_SHORT).show()
            return
        }

        val smtpPort = smtpPortStr.toIntOrNull()
        if (smtpPort == null || smtpPort !in 1..65535) {
            Snackbar.make(binding.root, getString(R.string.error_smtp_port_invalid), Snackbar.LENGTH_SHORT).show()
            return
        }

        if (username.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(username).matches()) {
            Snackbar.make(binding.root, getString(R.string.error_username_invalid), Snackbar.LENGTH_SHORT).show()
            return
        }

        if (password.isEmpty()) {
            Snackbar.make(binding.root, getString(R.string.error_password_required), Snackbar.LENGTH_SHORT).show()
            return
        }

        if (recipientEmail.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(recipientEmail).matches()) {
            Snackbar.make(binding.root, getString(R.string.error_test_recipient_invalid), Snackbar.LENGTH_SHORT).show()
            return
        }

        isSendingTestEmail = true
        binding.testEmailButton.isEnabled = false
        binding.testEmailButton.text = getString(R.string.email_test_sending)

        val useTls = binding.tlsRadio.isChecked
        val settings = EmailSettings(
            smtpServer = smtpServer,
            smtpPort = smtpPort,
            useTls = useTls,
            username = username,
            password = password,
            isEnabled = true
        )

        lifecycleScope.launch {
            try {
                val emailService = EmailService(settings)
                val subject = getString(R.string.test_email_subject)
                val encryptionType = if (useTls) getString(R.string.encryption_tls) else getString(R.string.encryption_ssl)
                val body = String.format(getString(R.string.test_email_body), smtpServer, smtpPort, encryptionType, username)

                emailService.sendEmail(recipientEmail, subject, body)

                Snackbar.make(binding.root, getString(R.string.msg_test_email_sent), Snackbar.LENGTH_LONG).show()
            } catch (e: Exception) {
                val errorMessage = when {
                    e.message?.contains("authentication", ignoreCase = true) == true ->
                        getString(R.string.error_auth_failed)
                    e.message?.contains("connection", ignoreCase = true) == true ->
                        getString(R.string.error_connection_failed)
                    else -> String.format(getString(R.string.error_send_failed), e.message)
                }
                Snackbar.make(binding.root, errorMessage, Snackbar.LENGTH_LONG).show()
            } finally {
                isSendingTestEmail = false
                binding.testEmailButton.isEnabled = true
                binding.testEmailButton.text = getString(R.string.email_test_send)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
