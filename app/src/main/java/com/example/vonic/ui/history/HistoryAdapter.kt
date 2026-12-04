package com.example.vonic.ui.history

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.vonic.R
import com.example.vonic.data.remote.dto.VoteHistoryDto
import com.example.vonic.utils.toReadableDate

class HistoryAdapter(
    private val fullWidth: Boolean = false,
    private val onDetail: (VoteHistoryDto) -> Unit
) : ListAdapter<VoteHistoryDto, HistoryAdapter.VH>(DIFF) {

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView       = itemView.findViewById(R.id.tvHistoryTitle)
        val tvDesc: TextView?       = itemView.findViewById(R.id.tvHistoryDesc)
        val tvPeriod: TextView?     = itemView.findViewById(R.id.tvHistoryPeriod)
        val tvParticipant: TextView?= itemView.findViewById(R.id.tvHistoryParticipant)
        val btnLihatHasil: Button?  = itemView.findViewById(R.id.btnLihatHasil)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history_card, parent, false)
        if (fullWidth) {
            val density = parent.context.resources.displayMetrics.density
            val hMargin = (16 * density).toInt()
            val bMargin = (12 * density).toInt()
            v.layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(hMargin, 0, hMargin, bMargin)
            }
        }
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.tvTitle.text        = item.pollTitle
        holder.tvDesc?.text        = item.destination ?: item.selectedCandidates.joinToString(", ") { it.name }
        holder.tvPeriod?.text      = item.votedAt.toReadableDate()
        holder.tvParticipant?.text = "${item.totalParticipants}"

        holder.btnLihatHasil?.setOnClickListener { onDetail(item) }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<VoteHistoryDto>() {
            override fun areItemsTheSame(a: VoteHistoryDto, b: VoteHistoryDto) = a.id == b.id
            override fun areContentsTheSame(a: VoteHistoryDto, b: VoteHistoryDto) = a == b
        }
    }
}
