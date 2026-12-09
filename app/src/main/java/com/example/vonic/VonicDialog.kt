package com.example.vonic

import android.app.Activity
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import java.text.NumberFormat
import java.util.Locale
import com.example.vonic.databinding.DialogLoginEmailBinding
import com.example.vonic.databinding.DialogVonicConfirmBinding
import com.example.vonic.databinding.DialogVonicEditProfileBinding
import com.example.vonic.databinding.DialogVonicNotificationsBinding
import com.example.vonic.databinding.DialogVonicResultBinding
import com.example.vonic.databinding.ViewVonicFlashBinding

object VonicDialog {

    enum class FlashType {
        SUCCESS, ERROR, WARNING, INFO
    }

    /**
     * Menampilkan Modal Konfirmasi Elegan dengan Model Tombol Vonic (Batal Outline + Action Gradient)
     */
    fun showConfirm(
        activity: Activity,
        title: String,
        message: String,
        positiveText: String = "Ya, Lanjutkan",
        negativeText: String = "Batal",
        isDanger: Boolean = false,
        onPositive: () -> Unit
    ) {
        val binding = DialogVonicConfirmBinding.inflate(LayoutInflater.from(activity))
        val dialog = AlertDialog.Builder(activity)
            .setView(binding.root)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        binding.tvConfirmTitle.text = title
        binding.tvConfirmMessage.text = message
        binding.tvConfirmActionText.text = positiveText
        binding.tvConfirmCancelText.text = negativeText

        if (isDanger) {
            binding.ivConfirmIcon.setImageResource(R.drawable.ic_close)
            binding.ivConfirmIcon.setColorFilter(ContextCompat.getColor(activity, R.color.accent_danger))
            binding.btnConfirmAction.setBackgroundResource(R.drawable.bg_button_danger_12dp)
            binding.tvConfirmActionText.setTextColor(ContextCompat.getColor(activity, R.color.neutral_white))
        } else {
            binding.btnConfirmAction.setBackgroundResource(R.drawable.bg_button_primary)
            binding.tvConfirmActionText.setTextColor(ContextCompat.getColor(activity, R.color.neutral_white))
        }

        binding.btnConfirmCancel.setOnClickListener { dialog.dismiss() }

        binding.btnConfirmAction.setOnClickListener {
            dialog.dismiss()
            onPositive()
        }

        dialog.show()
    }

    /**
     * Menampilkan Modal Pop-up Quick-View Hasil Voting Terpilih (Sesuai Web Vonic)
     */
    /**
     * Pop-up Hasil Voting Model Slide Up & Down (BottomSheetDialog) sesuai desain Vonic Web/Mobile
     */
    fun showVoteResult(
        activity: Activity,
        eventTitle: String,
        subtitle: String = "Hasil rekapitulasi pemilihan terbuka",
        pesertaText: String = "-",
        destination: String = "-",
        lokasi: String = "-",
        jarak: String = "-",
        durasi: String = "-",
        benefit: String = "-",
        harga: Long? = null,
        destImageUrl: String? = null,
        shirtName: String = "-",
        shirtSizes: String? = null,
        shirtImageUrl: String? = null
    ) {
        val binding = DialogVonicResultBinding.inflate(LayoutInflater.from(activity))
        val sheet = BottomSheetDialog(activity)
        sheet.setContentView(binding.root)

        sheet.setOnShowListener {
            val bottomSheet = sheet.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let { bs ->
                bs.setBackgroundColor(Color.TRANSPARENT)
                val behavior = BottomSheetBehavior.from(bs)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
                behavior.isDraggable = true
            }
        }

        binding.tvResultEventTitle.text = eventTitle
        binding.tvResultSubtitle.text = subtitle
        binding.tvResultPeserta.text = pesertaText.ifBlank { "-" }
        binding.tvWinnerDestination.text = destination.ifBlank { "-" }
        binding.tvDestLokasi.text = lokasi.ifBlank { "-" }
        binding.tvDestJarak.text = jarak.ifBlank { "-" }
        binding.tvDestDurasi.text = durasi.ifBlank { "-" }
        binding.tvDestBenefit.text = benefit.ifBlank { "-" }
        binding.tvDestHarga.text = if (harga != null && harga > 0) {
            val fmt = NumberFormat.getNumberInstance(Locale("in", "ID"))
            "Rp ${fmt.format(harga)}"
        } else {
            "-"
        }

        binding.tvWinnerShirt.text = shirtName.ifBlank { "-" }
        if (!shirtSizes.isNullOrBlank() && shirtSizes != "-") {
            binding.tvShirtSizes.visibility = View.VISIBLE
            binding.tvShirtSizes.text = "Ukuran: $shirtSizes"
        } else {
            binding.tvShirtSizes.visibility = View.GONE
        }

        loadImageAsync(destImageUrl, binding.ivWinnerDestination)
        loadImageAsync(shirtImageUrl, binding.ivWinnerShirt)

        binding.btnDoneResult.setOnClickListener { sheet.dismiss() }
        sheet.show()
    }

    private fun loadImageAsync(url: String?, target: ImageView) {
        if (url.isNullOrBlank()) {
            target.visibility = View.GONE
            return
        }
        val resolvedUrl = if (url.startsWith("http://") || url.startsWith("https://")) {
            url
        } else {
            com.example.vonic.utils.Constants.BASE_URL.trimEnd('/') + "/" + url.trimStart('/')
        }
        CoroutineScope(Dispatchers.Main).launch {
            val bmp = withContext(Dispatchers.IO) {
                runCatching {
                    URL(resolvedUrl).openStream().use { BitmapFactory.decodeStream(it) }
                }.getOrNull()
            }
            if (bmp != null) {
                target.setImageBitmap(bmp)
                target.visibility = View.VISIBLE
            } else {
                target.visibility = View.GONE
            }
        }
    }

    /**
     * Pop-up Login Email UGM (konsisten 12dp & putih)
     */
    fun showEmailLogin(
        activity: Activity,
        onSubmit: (String) -> Unit
    ) {
        val binding = DialogLoginEmailBinding.inflate(LayoutInflater.from(activity))
        val dialog = AlertDialog.Builder(activity)
            .setView(binding.root)
            .create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        binding.btnCloseLoginDialog.setOnClickListener { dialog.dismiss() }
        binding.btnDialogCancel.setOnClickListener { dialog.dismiss() }
        binding.btnDialogSubmit.setOnClickListener {
            val email = binding.etLoginEmail.text?.toString()?.trim().orEmpty()
            if (email.isBlank()) {
                showFlash(activity, "Email UGM wajib diisi.", FlashType.WARNING)
                return@setOnClickListener
            }
            dialog.dismiss()
            onSubmit(email)
        }
        dialog.show()
    }

    /**
     * Pop-up Notifikasi (konsisten 12dp & putih)
     */
    fun showNotifications(
        activity: Activity,
        title: String,
        message: String,
        showMarkRead: Boolean = false,
        onMarkRead: (() -> Unit)? = null
    ) {
        val binding = DialogVonicNotificationsBinding.inflate(LayoutInflater.from(activity))
        val dialog = AlertDialog.Builder(activity)
            .setView(binding.root)
            .create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        binding.tvNotifTitle.text = title
        binding.tvNotifMessage.text = message
        binding.btnNotifMarkRead.visibility = if (showMarkRead) View.VISIBLE else View.GONE

        binding.btnCloseNotif.setOnClickListener { dialog.dismiss() }
        binding.btnNotifClose.setOnClickListener { dialog.dismiss() }
        binding.btnNotifMarkRead.setOnClickListener {
            dialog.dismiss()
            onMarkRead?.invoke()
        }
        dialog.show()
    }

    /**
     * Pop-up Edit Profil (konsisten 12dp & putih)
     */
    fun showEditProfile(
        activity: Activity,
        user: User?,
        onSave: (nama: String, noTelp: String?, pekerjaan: String?, unitKerja: String?) -> Unit
    ) {
        val binding = DialogVonicEditProfileBinding.inflate(LayoutInflater.from(activity))
        val dialog = AlertDialog.Builder(activity)
            .setView(binding.root)
            .create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val nameFilter = android.text.InputFilter { source, start, end, _, _, _ ->
            val sb = StringBuilder()
            for (i in start until end) {
                val c = source[i]
                if (c.isLetter() || c == ' ') sb.append(c)
            }
            if (sb.length == end - start) null else sb.toString()
        }
        val phoneFilter = android.text.InputFilter { source, start, end, _, _, _ ->
            val sb = StringBuilder()
            for (i in start until end) {
                val c = source[i]
                if (c.isDigit()) sb.append(c)
            }
            if (sb.length == end - start) null else sb.toString()
        }

        binding.etEditName.filters = arrayOf(nameFilter, android.text.InputFilter.LengthFilter(20))
        binding.etEditPhone.filters = arrayOf(phoneFilter, android.text.InputFilter.LengthFilter(13))

        val initialName = (user?.name ?: "").filter { it.isLetter() || it == ' ' }.take(20)
        val initialPhone = (user?.noTelp ?: "").filter { it.isDigit() }.take(13)
        binding.etEditName.setText(initialName)
        binding.etEditPhone.setText(initialPhone)

        binding.btnCloseEditProfile.setOnClickListener { dialog.dismiss() }
        binding.btnEditCancel.setOnClickListener { dialog.dismiss() }
        binding.btnEditSave.setOnClickListener {
            val nama = binding.etEditName.text?.toString()?.trim().orEmpty()
            val phone = binding.etEditPhone.text?.toString()?.trim().orEmpty()
            if (nama.isBlank()) {
                showFlash(activity, "Nama tidak boleh kosong.", FlashType.WARNING)
                return@setOnClickListener
            }
            if (nama.length > 20 || !nama.matches(Regex("^[\\p{L}\\s]+$"))) {
                showFlash(activity, "Nama maksimal 20 karakter dan hanya boleh huruf.", FlashType.WARNING)
                return@setOnClickListener
            }
            if (phone.isNotEmpty() && (phone.length > 13 || !phone.matches(Regex("^\\d+$")))) {
                showFlash(activity, "No. Telepon maksimal 13 angka.", FlashType.WARNING)
                return@setOnClickListener
            }
            dialog.dismiss()
            onSave(
                nama,
                phone.ifEmpty { null },
                user?.pekerjaan,
                user?.unitKerja
            )
        }
        dialog.show()
    }

    /**
     * Menampilkan Flash Message Melayang Atas (Sesuai flash-message.blade.php Vonic)
     */
    fun showFlash(
        activity: Activity,
        message: String,
        type: FlashType = FlashType.SUCCESS
    ) {
        val root = activity.findViewById<ViewGroup>(android.R.id.content) ?: return
        val flashBinding = ViewVonicFlashBinding.inflate(LayoutInflater.from(activity), root, false)

        when (type) {
            FlashType.SUCCESS -> {
                flashBinding.tvFlashTitle.text = "Berhasil"
                flashBinding.tvFlashTitle.setTextColor(ContextCompat.getColor(activity, R.color.accent_success))
                flashBinding.ivFlashIcon.setImageResource(R.drawable.ic_check_circle_green)
                flashBinding.ivFlashIcon.setColorFilter(ContextCompat.getColor(activity, R.color.accent_success))
            }
            FlashType.ERROR -> {
                flashBinding.tvFlashTitle.text = "Terjadi Kesalahan"
                flashBinding.tvFlashTitle.setTextColor(ContextCompat.getColor(activity, R.color.accent_danger))
                flashBinding.ivFlashIcon.setImageResource(R.drawable.ic_close)
                flashBinding.ivFlashIcon.setColorFilter(ContextCompat.getColor(activity, R.color.accent_danger))
            }
            FlashType.WARNING -> {
                flashBinding.tvFlashTitle.text = "Perhatian"
                flashBinding.tvFlashTitle.setTextColor(ContextCompat.getColor(activity, R.color.secondary_1))
                flashBinding.ivFlashIcon.setImageResource(R.drawable.ic_info_circle)
                flashBinding.ivFlashIcon.setColorFilter(ContextCompat.getColor(activity, R.color.secondary_1))
            }
            FlashType.INFO -> {
                flashBinding.tvFlashTitle.text = "Informasi"
                flashBinding.tvFlashTitle.setTextColor(ContextCompat.getColor(activity, R.color.primary_1))
                flashBinding.ivFlashIcon.setImageResource(R.drawable.ic_info_circle)
                flashBinding.ivFlashIcon.setColorFilter(ContextCompat.getColor(activity, R.color.primary_1))
            }
        }

        flashBinding.tvFlashMessage.text = message

        val params = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.TOP
            topMargin = 40
        }

        root.addView(flashBinding.root, params)

        flashBinding.root.alpha = 0f
        flashBinding.root.translationY = -40f
        flashBinding.root.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(250)
            .start()

        val dismissAction = {
            flashBinding.root.animate()
                .alpha(0f)
                .translationY(-40f)
                .setDuration(200)
                .withEndAction { root.removeView(flashBinding.root) }
                .start()
        }

        flashBinding.btnDismissFlash.setOnClickListener { dismissAction() }

        // Otomatis hilang dalam 4 detik
        flashBinding.root.postDelayed({
            if (flashBinding.root.parent != null) {
                dismissAction()
            }
        }, 4000)
    }
}
