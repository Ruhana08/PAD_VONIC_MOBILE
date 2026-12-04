package com.example.vonic.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.vonic.R
import com.example.vonic.data.remote.dto.NotificationDto
import com.example.vonic.utils.toReadableDate

class NotificationAdapter(
    private val onMarkRead: (NotificationDto) -> Unit
) : ListAdapter<NotificationDto, NotificationAdapter.VH>(DIFF) {

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView    = itemView.findViewById(R.id.tvNotifTitle)
        val tvMessage: TextView  = itemView.findViewById(R.id.tvNotifMessage)
        val tvTime: TextView     = itemView.findViewById(R.id.tvNotifTime)
        val ivDot: View          = itemView.findViewById(R.id.viewUnreadDot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.tvTitle.text   = item.title
        holder.tvMessage.text = item.message
        holder.tvTime.text    = item.createdAt.toReadableDate()
        holder.ivDot.visibility = if (!item.isRead) View.VISIBLE else View.GONE
        holder.itemView.setOnClickListener { onMarkRead(item) }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<NotificationDto>() {
            override fun areItemsTheSame(a: NotificationDto, b: NotificationDto) = a.id == b.id
            override fun areContentsTheSame(a: NotificationDto, b: NotificationDto) = a == b
        }
    }
}
