package com.example.vonic.utils

import android.view.View
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.example.vonic.R
import java.text.SimpleDateFormat
import java.util.Locale

/** Tampilkan / sembunyikan View */
fun View.show() { visibility = View.VISIBLE }
fun View.hide() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

/** Load gambar dari URL dengan Glide, fallback ke ic_candidate_placeholder */
fun ImageView.loadUrl(url: String?) {
    Glide.with(this.context)
        .load(url)
        .placeholder(R.drawable.ic_candidate_placeholder)
        .error(R.drawable.ic_candidate_placeholder)
        .centerCrop()
        .into(this)
}

/** Format tanggal dari "2026-09-01T00:00:00" → "1 Sep 2026" */
fun String.toReadableDate(): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale("id", "ID"))
        val date = sdf.parse(this.take(19)) ?: run {
            // coba format yyyy-MM-dd
            val sdf2 = SimpleDateFormat("yyyy-MM-dd", Locale("id", "ID"))
            sdf2.parse(this.take(10)) ?: return this
        }
        val out = SimpleDateFormat("d MMM yyyy", Locale("id", "ID"))
        out.format(date)
    } catch (e: Exception) {
        this
    }
}

/** Singkat nama: "Melisa Danuar, S.Kom" → "Melisa D." */
fun String.toShortName(): String {
    val nameOnly = this.split(",")[0].trim()
    val words = nameOnly.split("\\s+".toRegex()).filter { it.isNotEmpty() }
    return when {
        words.size >= 2 -> "${words.first()} ${words.last().first().uppercaseChar()}."
        words.size == 1 -> words[0]
        else -> this
    }
}
