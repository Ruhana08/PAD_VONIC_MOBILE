package com.example.vonic.ui.main

import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.vonic.data.remote.dto.PollDto
import com.example.vonic.databinding.ItemPollCardBinding
import com.example.vonic.utils.toReadableDate

class PollAdapter(
    private val onVoteClick: (PollDto) -> Unit
) : ListAdapter<PollDto, PollAdapter.VH>(DIFF) {

    inner class VH(val binding: ItemPollCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPollCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val poll = getItem(position)
        val b = holder.binding

        b.tvPollTitle.text = poll.title
        b.tvParticipant.text = poll.totalParticipants.toString()
        b.tvPeriod.text = "${poll.startDate.toReadableDate()} - ${poll.endDate.toReadableDate()}"

        when (poll.status) {
            "active" -> {
                b.tvTimer.visibility = View.VISIBLE
                b.tvTimer.text = "Aktif"

                if (poll.hasVoted) {
                    b.tvStatus.text = "Selesai"
                    b.ivStatusCheck.visibility = View.VISIBLE
                    b.tvPollDesc.visibility = View.VISIBLE

                    val text = "Terima kasih telah berpartisipasi dalam ${poll.title}"
                    val idx = text.indexOf(poll.title)
                    if (idx >= 0) {
                        val ssb = SpannableStringBuilder(text)
                        ssb.setSpan(
                            StyleSpan(Typeface.BOLD),
                            idx,
                            idx + poll.title.length,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                        b.tvPollDesc.text = ssb
                    } else {
                        b.tvPollDesc.text = text
                    }

                    b.tvBtnActionText.text = "Sudah Mengikuti"
                    b.ivBtnActionArrow.visibility = View.GONE
                    b.btnAction.isEnabled = false
                    b.btnAction.alpha = 0.6f
                    b.btnAction.setOnClickListener(null)
                } else {
                    b.tvStatus.text = "Belum Memilih"
                    b.ivStatusCheck.visibility = View.GONE
                    b.tvPollDesc.visibility = View.VISIBLE
                    b.tvPollDesc.text = "Segera ikuti voting sebelum waktu berakhir!"
                    b.tvBtnActionText.text = "Ikuti Voting"
                    b.ivBtnActionArrow.visibility = View.VISIBLE
                    b.btnAction.isEnabled = true
                    b.btnAction.alpha = 1f
                    b.btnAction.setOnClickListener { onVoteClick(poll) }
                }
            }
            "closed" -> {
                b.tvTimer.visibility = View.GONE
                b.tvStatus.text = "Hasil Tersedia"
                b.ivStatusCheck.visibility = View.VISIBLE
                b.tvPollDesc.visibility = View.VISIBLE
                b.tvPollDesc.text = "Hasil polling telah diumumkan."
                b.tvBtnActionText.text = "Lihat Hasil"
                b.ivBtnActionArrow.visibility = View.VISIBLE
                b.btnAction.isEnabled = true
                b.btnAction.alpha = 1f
                b.btnAction.setOnClickListener { onVoteClick(poll) }
            }
            else -> {
                b.tvTimer.visibility = View.GONE
                b.tvStatus.text = "—"
                b.ivStatusCheck.visibility = View.GONE
                b.tvPollDesc.visibility = View.GONE
                b.tvBtnActionText.text = "Belum Tersedia"
                b.ivBtnActionArrow.visibility = View.GONE
                b.btnAction.isEnabled = false
                b.btnAction.alpha = 0.5f
                b.btnAction.setOnClickListener(null)
            }
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<PollDto>() {
            override fun areItemsTheSame(a: PollDto, b: PollDto) = a.id == b.id
            override fun areContentsTheSame(a: PollDto, b: PollDto) = a == b
        }
    }
}
