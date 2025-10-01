package org.terukusu.smspigeon

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import org.terukusu.smspigeon.adapter.FilterAdapter
import org.terukusu.smspigeon.data.model.SmsFilter
import org.terukusu.smspigeon.databinding.FragmentFilterListBinding
import org.terukusu.smspigeon.viewmodel.FilterViewModel

class FilterListFragment : Fragment() {

    private var _binding: FragmentFilterListBinding? = null
    private val binding get() = _binding!!

    private val filterViewModel: FilterViewModel by viewModels()
    private lateinit var filterAdapter: FilterAdapter
    private lateinit var itemTouchHelper: ItemTouchHelper

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        handlePermissionResult(permissions)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFilterListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeFilters()
        setupButtons()
        checkAndRequestPermissions()
    }

    private fun setupRecyclerView() {
        filterAdapter = FilterAdapter(
            onItemClick = { filter ->
                val bundle = Bundle().apply {
                    putLong("filterId", filter.id)
                }
                findNavController().navigate(R.id.action_FilterListFragment_to_FilterEditFragment, bundle)
            },
            onToggleEnabled = { filter, enabled ->
                filterViewModel.setEnabled(filter.id, enabled)
            },
            onStartDrag = { viewHolder ->
                itemTouchHelper.startDrag(viewHolder)
            }
        )

        val callback = object : ItemTouchHelper.Callback() {
            override fun getMovementFlags(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                val dragFlags = ItemTouchHelper.UP or ItemTouchHelper.DOWN
                return makeMovementFlags(dragFlags, 0)
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                filterAdapter.onItemMove(viewHolder.bindingAdapterPosition, target.bindingAdapterPosition)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // スワイプは無効
            }

            override fun onSelectedChanged(viewHolder: RecyclerView.ViewHolder?, actionState: Int) {
                super.onSelectedChanged(viewHolder, actionState)
                if (actionState == ItemTouchHelper.ACTION_STATE_DRAG) {
                    viewHolder?.itemView?.apply {
                        alpha = 0.7f
                        elevation = 8f
                        scaleX = 1.05f
                        scaleY = 1.05f
                    }
                }
            }

            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                viewHolder.itemView.apply {
                    alpha = 1.0f
                    elevation = 2f
                    scaleX = 1.0f
                    scaleY = 1.0f
                }

                // ドラッグ終了時に優先度を更新
                updatePriorities()
            }

            override fun isLongPressDragEnabled(): Boolean = false
        }

        itemTouchHelper = ItemTouchHelper(callback)

        binding.filterRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = filterAdapter
            itemTouchHelper.attachToRecyclerView(this)
        }
    }

    private fun updatePriorities() {
        val filters = filterAdapter.getFilters()
        lifecycleScope.launch {
            filters.forEachIndexed { index, filter ->
                val newPriority = index + 1  // 1が最高優先度
                if (filter.priority != newPriority) {
                    filterViewModel.updatePriority(filter.id, newPriority)
                }
            }
        }
    }

    private fun observeFilters() {
        filterViewModel.allFilters.observe(viewLifecycleOwner) { filters ->
            filterAdapter.submitList(filters)

            if (filters.isEmpty()) {
                binding.emptyView.visibility = View.VISIBLE
                binding.filterRecyclerView.visibility = View.GONE
            } else {
                binding.emptyView.visibility = View.GONE
                binding.filterRecyclerView.visibility = View.VISIBLE
            }
        }
    }

    private fun setupButtons() {
        binding.addFilterButton.setOnClickListener {
            findNavController().navigate(R.id.action_FilterListFragment_to_FilterEditFragment)
        }
    }

    private fun checkAndRequestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val notGrantedPermissions = permissions.filter { permission ->
            ContextCompat.checkSelfPermission(requireContext(), permission) !=
                PackageManager.PERMISSION_GRANTED
        }

        if (notGrantedPermissions.isNotEmpty()) {
            permissionLauncher.launch(notGrantedPermissions.toTypedArray())
        }
    }

    private fun handlePermissionResult(permissions: Map<String, Boolean>) {
        val allGranted = permissions.values.all { it }

        if (!allGranted) {
            val deniedPermissions = permissions.filter { !it.value }.keys
            val message = "以下の権限が必要です:\n${deniedPermissions.joinToString("\n")}"
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(context, "権限が付与されました", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}