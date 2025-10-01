package org.terukusu.smspigeon

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import org.terukusu.smspigeon.data.AppDatabase
import org.terukusu.smspigeon.data.model.FilterRule
import org.terukusu.smspigeon.data.model.RuleField
import org.terukusu.smspigeon.data.model.RuleOperator
import org.terukusu.smspigeon.data.model.SmsFilter
import org.terukusu.smspigeon.databinding.FragmentFilterEditBinding
import org.terukusu.smspigeon.viewmodel.FilterViewModel

class FilterEditFragment : Fragment() {

    private var _binding: FragmentFilterEditBinding? = null
    private val binding get() = _binding!!

    private val filterViewModel: FilterViewModel by viewModels()
    private var editingFilter: SmsFilter? = null
    private var filterId: Long = 0
    private val rules = mutableListOf<RuleView>()
    private var isTestExpanded = false

    data class RuleView(
        val view: View,
        val operatorRow: View,
        val operatorRadioGroup: RadioGroup,
        val andRadio: RadioButton,
        val orRadio: RadioButton,
        val firstRuleDeleteContainer: View,
        val deleteButtonFirst: ImageButton,
        val deleteButton: ImageButton,
        val fieldSpinner: Spinner,
        val patternEdit: EditText,
        val regexCheckbox: CheckBox,
        var existingRuleId: Long? = null
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFilterEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 編集モードかどうかを確認
        filterId = arguments?.getLong("filterId", 0) ?: 0
        if (filterId > 0) {
            loadFilter()
        } else {
            // 新規作成の場合は最初のルールを追加
            addRule()
        }

        setupButtons()
    }

    private fun loadFilter() {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())
            editingFilter = db.smsFilterDao().getFilterById(filterId)
            editingFilter?.let { filter ->
                binding.apply {
                    filterNameEdit.setText(filter.name)
                    forwardEmailEdit.setText(filter.forwardEmail)
                    priorityEdit.setText(filter.priority.toString())
                    saveButton.text = getString(R.string.update)
                    deleteButton.visibility = View.VISIBLE
                }

                // ルールを読み込む
                val filterRules = db.filterRuleDao().getRulesForFilter(filterId)
                if (filterRules.isEmpty()) {
                    addRule()
                } else {
                    filterRules.forEach { rule ->
                        addRule(rule)
                    }
                }
            }
        }
    }

    private fun setupButtons() {
        binding.addRuleButton.setOnClickListener {
            addRule()
        }

        binding.saveButton.setOnClickListener {
            saveFilter()
        }

        binding.deleteButton.setOnClickListener {
            deleteFilter()
        }

        binding.cancelButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.testFilterButton.setOnClickListener {
            testFilter()
        }

        // Expandable test card
        binding.testCardHeader.setOnClickListener {
            toggleTestCard()
        }
    }

    private fun toggleTestCard() {
        isTestExpanded = !isTestExpanded

        if (isTestExpanded) {
            binding.testCardContent.visibility = View.VISIBLE
            binding.testExpandIcon.animate().rotation(180f).setDuration(200).start()
        } else {
            binding.testCardContent.visibility = View.GONE
            binding.testExpandIcon.animate().rotation(0f).setDuration(200).start()
        }
    }

    private fun addRule(existingRule: FilterRule? = null) {
        val ruleView = layoutInflater.inflate(R.layout.item_filter_rule, binding.rulesContainer, false)

        val operatorRow = ruleView.findViewById<View>(R.id.operatorRow)
        val operatorRadioGroup = ruleView.findViewById<RadioGroup>(R.id.operatorRadioGroup)
        val andRadio = ruleView.findViewById<RadioButton>(R.id.andRadio)
        val orRadio = ruleView.findViewById<RadioButton>(R.id.orRadio)
        val firstRuleDeleteContainer = ruleView.findViewById<View>(R.id.firstRuleDeleteContainer)
        val deleteButtonFirst = ruleView.findViewById<ImageButton>(R.id.deleteButtonFirst)
        val deleteButton = ruleView.findViewById<ImageButton>(R.id.deleteButton)
        val fieldSpinner = ruleView.findViewById<Spinner>(R.id.fieldSpinner)
        val patternEdit = ruleView.findViewById<EditText>(R.id.patternEdit)
        val regexCheckbox = ruleView.findViewById<CheckBox>(R.id.regexCheckbox)

        // 最初のルールかどうかで表示を切り替え
        val isFirstRule = rules.isEmpty()
        if (isFirstRule) {
            operatorRow.visibility = View.GONE
            firstRuleDeleteContainer.visibility = View.VISIBLE
        } else {
            operatorRow.visibility = View.VISIBLE
            firstRuleDeleteContainer.visibility = View.GONE
        }

        // フィールドスピナーの設定
        val fieldAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            listOf(getString(R.string.rule_field_sender), getString(R.string.rule_field_body))
        )
        fieldAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        fieldSpinner.adapter = fieldAdapter

        // 既存ルールがある場合は値を設定
        existingRule?.let { rule ->
            if (!isFirstRule) {
                if (rule.operator == RuleOperator.AND) {
                    andRadio.isChecked = true
                } else {
                    orRadio.isChecked = true
                }
            }
            fieldSpinner.setSelection(if (rule.field == RuleField.SENDER) 0 else 1)
            patternEdit.setText(rule.pattern)
            regexCheckbox.isChecked = rule.useRegex
        }

        val ruleViewData = RuleView(
            ruleView,
            operatorRow,
            operatorRadioGroup,
            andRadio,
            orRadio,
            firstRuleDeleteContainer,
            deleteButtonFirst,
            deleteButton,
            fieldSpinner,
            patternEdit,
            regexCheckbox,
            existingRule?.id
        )

        // 削除ボタンの処理
        val onDelete = {
            binding.rulesContainer.removeView(ruleView)
            rules.remove(ruleViewData)
            // 最初のルールの表示を更新
            if (rules.isNotEmpty()) {
                val firstRule = rules[0]
                firstRule.operatorRow.visibility = View.GONE
                firstRule.firstRuleDeleteContainer.visibility = View.VISIBLE
            }
        }

        deleteButton.setOnClickListener { onDelete() }
        deleteButtonFirst.setOnClickListener { onDelete() }

        rules.add(ruleViewData)
        binding.rulesContainer.addView(ruleView)
    }

    private fun saveFilter() {
        val name = binding.filterNameEdit.text.toString().trim()
        val forwardEmail = binding.forwardEmailEdit.text.toString().trim()
        val priorityStr = binding.priorityEdit.text.toString().trim()

        // バリデーション
        if (name.isEmpty()) {
            Toast.makeText(context, getString(R.string.error_filter_name_required), Toast.LENGTH_SHORT).show()
            return
        }

        if (forwardEmail.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(forwardEmail).matches()) {
            Toast.makeText(context, getString(R.string.error_email_invalid), Toast.LENGTH_SHORT).show()
            return
        }

        if (rules.isEmpty()) {
            Toast.makeText(context, getString(R.string.error_rule_required), Toast.LENGTH_SHORT).show()
            return
        }

        // ルールのバリデーション
        for ((index, ruleView) in rules.withIndex()) {
            val pattern = ruleView.patternEdit.text.toString().trim()
            if (pattern.isEmpty()) {
                Toast.makeText(context, String.format(getString(R.string.error_rule_pattern_required), index + 1), Toast.LENGTH_SHORT).show()
                return
            }

            if (ruleView.regexCheckbox.isChecked) {
                try {
                    Regex(pattern)
                } catch (e: Exception) {
                    Toast.makeText(context, String.format(getString(R.string.error_rule_regex_invalid), index + 1), Toast.LENGTH_SHORT).show()
                    return
                }
            }
        }

        val priority = priorityStr.toIntOrNull() ?: 0

        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())

            val filter = if (editingFilter != null) {
                editingFilter!!.copy(
                    name = name,
                    forwardEmail = forwardEmail,
                    priority = priority,
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                SmsFilter(
                    name = name,
                    forwardEmail = forwardEmail,
                    priority = priority
                )
            }

            val savedFilterId = if (editingFilter != null) {
                db.smsFilterDao().update(filter)
                filter.id
            } else {
                db.smsFilterDao().insert(filter)
            }

            // 既存のルールを削除
            db.filterRuleDao().deleteAllForFilter(savedFilterId)

            // 新しいルールを保存
            val filterRules = rules.mapIndexed { index, ruleView ->
                val operator = if (index == 0) {
                    RuleOperator.AND // 最初のルールは常にAND（実質的に無視される）
                } else {
                    if (ruleView.andRadio.isChecked) RuleOperator.AND else RuleOperator.OR
                }
                val field = if (ruleView.fieldSpinner.selectedItemPosition == 0) RuleField.SENDER else RuleField.BODY
                val pattern = ruleView.patternEdit.text.toString().trim()
                val useRegex = ruleView.regexCheckbox.isChecked

                FilterRule(
                    filterId = savedFilterId,
                    operator = operator,
                    field = field,
                    pattern = pattern,
                    useRegex = useRegex,
                    order = index
                )
            }

            db.filterRuleDao().insertAll(filterRules)

            Toast.makeText(
                context,
                if (editingFilter != null) getString(R.string.msg_filter_updated) else getString(R.string.msg_filter_added),
                Toast.LENGTH_SHORT
            ).show()

            findNavController().navigateUp()
        }
    }

    private fun deleteFilter() {
        editingFilter?.let { filter ->
            filterViewModel.delete(filter)
            Toast.makeText(context, getString(R.string.msg_filter_deleted), Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    private fun testFilter() {
        val testSender = binding.testSenderEdit.text.toString()
        val testBody = binding.testBodyEdit.text.toString()

        if (rules.isEmpty()) {
            Toast.makeText(context, getString(R.string.error_rule_required), Toast.LENGTH_SHORT).show()
            return
        }

        val results = mutableListOf<String>()
        var overallMatch = false

        for ((index, ruleView) in rules.withIndex()) {
            val field = if (ruleView.fieldSpinner.selectedItemPosition == 0) RuleField.SENDER else RuleField.BODY
            val pattern = ruleView.patternEdit.text.toString().trim()
            val useRegex = ruleView.regexCheckbox.isChecked

            if (pattern.isEmpty()) {
                continue
            }

            val value = when (field) {
                RuleField.SENDER -> testSender
                RuleField.BODY -> testBody
            }

            val matches = try {
                if (useRegex) {
                    value.contains(Regex(pattern))
                } else {
                    value.contains(pattern, ignoreCase = true)
                }
            } catch (e: Exception) {
                Toast.makeText(context, String.format(getString(R.string.error_rule_regex_invalid), index + 1), Toast.LENGTH_SHORT).show()
                return
            }

            // Apply operator logic
            if (index == 0) {
                overallMatch = matches
            } else {
                val operator = if (ruleView.andRadio.isChecked) RuleOperator.AND else RuleOperator.OR
                overallMatch = when (operator) {
                    RuleOperator.AND -> overallMatch && matches
                    RuleOperator.OR -> overallMatch || matches
                }
            }

            val fieldName = when (field) {
                RuleField.SENDER -> getString(R.string.filter_test_sender)
                RuleField.BODY -> getString(R.string.filter_test_body)
            }
            val matchSymbol = if (matches) getString(R.string.filter_test_match_symbol) else getString(R.string.filter_test_no_match_symbol)
            results.add("$fieldName: $matchSymbol")
        }

        val message = buildString {
            append(getString(R.string.filter_test_result_title))
            append("\n")
            results.forEach {
                append(it)
                append("\n")
            }
            append("\n")
            append(if (overallMatch) getString(R.string.filter_test_overall_match) else getString(R.string.filter_test_overall_no_match))
        }

        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
