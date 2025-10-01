package org.terukusu.smspigeon.adapter

import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.terukusu.smspigeon.R
import org.terukusu.smspigeon.data.model.SmsFilter
import java.util.Collections

class FilterAdapter(
    private val onItemClick: (SmsFilter) -> Unit,
    private val onToggleEnabled: (SmsFilter, Boolean) -> Unit,
    private val onStartDrag: (RecyclerView.ViewHolder) -> Unit
) : RecyclerView.Adapter<FilterAdapter.FilterViewHolder>() {

    private var filters = mutableListOf<SmsFilter>()

    fun submitList(newFilters: List<SmsFilter>) {
        filters = newFilters.toMutableList()
        notifyDataSetChanged()
    }

    fun getFilters(): List<SmsFilter> = filters

    fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        if (fromPosition < toPosition) {
            for (i in fromPosition until toPosition) {
                Collections.swap(filters, i, i + 1)
            }
        } else {
            for (i in fromPosition downTo toPosition + 1) {
                Collections.swap(filters, i, i - 1)
            }
        }
        notifyItemMoved(fromPosition, toPosition)
        return true
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilterViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_filter, parent, false)
        return FilterViewHolder(view)
    }

    override fun onBindViewHolder(holder: FilterViewHolder, position: Int) {
        holder.bind(filters[position])
    }

    override fun getItemCount(): Int = filters.size

    inner class FilterViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val dragHandle: ImageView = itemView.findViewById(R.id.dragHandle)
        private val nameText: TextView = itemView.findViewById(R.id.filterName)
        private val emailText: TextView = itemView.findViewById(R.id.forwardEmail)
        private val patternText: TextView = itemView.findViewById(R.id.patternInfo)
        private val enabledSwitch: Switch = itemView.findViewById(R.id.enabledSwitch)

        fun bind(filter: SmsFilter) {
            nameText.text = filter.name
            emailText.text = filter.forwardEmail
            patternText.text = String.format(itemView.context.getString(R.string.priority_format), filter.priority)

            enabledSwitch.setOnCheckedChangeListener(null)
            enabledSwitch.isChecked = filter.enabled
            enabledSwitch.setOnCheckedChangeListener { _, isChecked ->
                onToggleEnabled(filter, isChecked)
            }

            itemView.setOnClickListener {
                onItemClick(filter)
            }

            dragHandle.setOnTouchListener { _, event ->
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    onStartDrag(this)
                }
                false
            }
        }
    }
}