package org.terukusu.smspigeon.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import org.terukusu.smspigeon.R
import org.terukusu.smspigeon.data.model.SmsLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter : ListAdapter<SmsLog, HistoryAdapter.HistoryViewHolder>(HistoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val senderText: TextView = itemView.findViewById(R.id.senderText)
        private val timestampText: TextView = itemView.findViewById(R.id.timestampText)
        private val messagePreview: TextView = itemView.findViewById(R.id.messagePreview)
        private val emailText: TextView = itemView.findViewById(R.id.emailText)

        private val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())

        fun bind(log: SmsLog) {
            senderText.text = log.sender
            messagePreview.text = log.getMessagePreview(50)

            log.forwardedAt?.let {
                timestampText.text = dateFormat.format(Date(it))
            }

            log.forwardedEmail?.let {
                emailText.text = itemView.context.getString(R.string.forwarded_to, it)
            } ?: run {
                emailText.visibility = View.GONE
            }
        }
    }

    class HistoryDiffCallback : DiffUtil.ItemCallback<SmsLog>() {
        override fun areItemsTheSame(oldItem: SmsLog, newItem: SmsLog): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: SmsLog, newItem: SmsLog): Boolean {
            return oldItem == newItem
        }
    }
}
