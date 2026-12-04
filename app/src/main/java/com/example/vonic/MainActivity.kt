package com.example.vonic

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vonic.databinding.ActivityMainBinding
import com.example.vonic.ui.history.HistoryAdapter
import com.example.vonic.ui.login.LoginActivity
import com.example.vonic.ui.main.MainViewModel
import com.example.vonic.ui.main.NotificationAdapter
import com.example.vonic.ui.main.PollAdapter
import com.example.vonic.utils.Resource
import com.example.vonic.utils.SessionManager
import com.example.vonic.utils.toShortName
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var session: SessionManager
    private lateinit var pollAdapter: PollAdapter
    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var notifAdapter: NotificationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        if (!session.isLoggedIn()) {
            goToLogin()
            return
        }

        setupWindowInsets()
        setupHeader()
        setupRecyclerViews()
        setupFaqAccordion()
        setupBottomNavigation()
        observeViewModel()

        val token = session.bearerToken()
        viewModel.loadPolls(token, "active")
        viewModel.loadHistoryPreview(token)
        viewModel.loadNotifications(token)
    }

    private fun setupWindowInsets() {
        val origHeaderTop = binding.headerBar.paddingTop
        val origNavBottom = binding.bottomNavigation.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.headerBar.updatePadding(top = origHeaderTop + bars.top)
            binding.bottomNavigation.updatePadding(bottom = origNavBottom + bars.bottom)
            insets
        }
    }

    private fun setupHeader() {
        val fullName = session.getUserName() ?: "Pengguna"
        binding.tvUserName.text = fullName.toShortName()

        // Underline "Lihat Semua" sesuai desain Figma
        binding.tvSeeAllHistory.paintFlags =
            binding.tvSeeAllHistory.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        binding.btnNotification.setOnClickListener {
            hideProfileDropdown()
            toggleNotificationPopover()
        }

        binding.userProfileChip.setOnClickListener {
            hideNotificationPopover()
            toggleProfileDropdown()
        }

        binding.menuProfile.setOnClickListener {
            hideProfileDropdown()
            AlertDialog.Builder(this)
                .setTitle("Profil Pemilih")
                .setMessage(
                    "Nama: ${session.getUserName()}\n" +
                    "Email: ${session.getUserEmail()}\n" +
                    "NIP: ${session.getUserNip() ?: "-"}\n" +
                    "Unit: ${session.getUserUnit() ?: "-"}\n" +
                    "Role: ${session.getUserRole()}"
                )
                .setPositiveButton("OK", null)
                .show()
        }

        binding.menuLogout.setOnClickListener {
            hideProfileDropdown()
            AlertDialog.Builder(this)
                .setTitle("Keluar")
                .setMessage("Apakah Anda yakin ingin keluar dari akun Vonic?")
                .setPositiveButton("Log Out") { _, _ ->
                    session.clearSession()
                    goToLogin()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        binding.tvSeeAllHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        // Sembunyikan popover saat scroll
        binding.scrollView.setOnScrollChangeListener { _, _, _, _, _ ->
            hideProfileDropdown()
            hideNotificationPopover()
        }
    }

    private fun setupRecyclerViews() {
        pollAdapter = PollAdapter { poll ->
            AlertDialog.Builder(this)
                .setTitle("Ikuti Voting: ${poll.title}")
                .setMessage("Anda akan diarahkan ke halaman voting untuk polling ini.")
                .setPositiveButton("Lanjutkan") { _, _ ->
                    viewModel.submitVote(session.bearerToken(), poll.id, listOf())
                }
                .setNegativeButton("Batal", null)
                .show()
        }
        binding.rvPolls.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = pollAdapter
            isNestedScrollingEnabled = false
        }

        historyAdapter = HistoryAdapter { history ->
            AlertDialog.Builder(this)
                .setTitle(history.pollTitle)
                .setMessage(
                    "Destinasi / Pilihan: ${history.destination
                        ?: history.selectedCandidates.joinToString(", ") { it.name }}\n" +
                    "Total Partisipan: ${history.totalParticipants}\n" +
                    "Status: ${history.status.replaceFirstChar { it.uppercaseChar() }}\n" +
                    "Waktu Vote: ${history.votedAt}"
                )
                .setPositiveButton("Tutup", null)
                .show()
        }
        binding.rvHistoryPreview.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = historyAdapter
        }

        notifAdapter = NotificationAdapter { notif ->
            viewModel.markNotifRead(session.bearerToken(), notif.id)
        }
        binding.rvNotifications.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = notifAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun setupFaqAccordion() {
        val faqItems = listOf(
            Triple(binding.faqHeader1, binding.faqAnswer1, binding.faqChevron1),
            Triple(binding.faqHeader2, binding.faqAnswer2, binding.faqChevron2),
            Triple(binding.faqHeader3, binding.faqAnswer3, binding.faqChevron3),
            Triple(binding.faqHeader4, binding.faqAnswer4, binding.faqChevron4)
        )
        faqItems.forEach { (header, answer, chevron) ->
            header.setOnClickListener {
                val willExpand = answer.visibility != View.VISIBLE
                faqItems.forEach { (_, a, c) ->
                    a.visibility = View.GONE
                    c.animate().rotation(0f).setDuration(150).start()
                }
                if (willExpand) {
                    answer.visibility = View.VISIBLE
                    chevron.animate().rotation(180f).setDuration(150).start()
                }
            }
        }
    }

    private fun setupBottomNavigation() {
        binding.navBeranda.setOnClickListener {
            binding.scrollView.smoothScrollTo(0, 0)
        }
        binding.navRiwayat.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.polls.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressPolls.visibility = View.VISIBLE
                    binding.tvNoPoll.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressPolls.visibility = View.GONE
                    val polls = resource.data
                    if (polls.isEmpty()) {
                        binding.tvNoPoll.visibility = View.VISIBLE
                        binding.rvPolls.visibility = View.GONE
                    } else {
                        binding.tvNoPoll.visibility = View.GONE
                        binding.rvPolls.visibility = View.VISIBLE
                        pollAdapter.submitList(polls)
                    }
                }
                is Resource.Error -> {
                    binding.progressPolls.visibility = View.GONE
                    binding.tvNoPoll.visibility = View.VISIBLE
                    Snackbar.make(binding.root, resource.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }

        viewModel.historyPreview.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    val items = resource.data
                    if (items.isEmpty()) {
                        binding.tvNoHistoryPreview.visibility = View.VISIBLE
                        binding.rvHistoryPreview.visibility = View.GONE
                    } else {
                        binding.tvNoHistoryPreview.visibility = View.GONE
                        binding.rvHistoryPreview.visibility = View.VISIBLE
                        historyAdapter.submitList(items)
                    }
                }
                is Resource.Error -> {
                    binding.tvNoHistoryPreview.visibility = View.VISIBLE
                    binding.rvHistoryPreview.visibility = View.GONE
                }
                else -> Unit
            }
        }

        viewModel.notifications.observe(this) { resource ->
            if (resource is Resource.Success) {
                val notifs = resource.data
                notifAdapter.submitList(notifs)
                val unreadCount = notifs.count { !it.isRead }
                binding.viewNotifBadge.visibility = if (unreadCount > 0) View.VISIBLE else View.GONE
            }
        }

        viewModel.voteResult.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> { /* progress shown in dialog */ }
                is Resource.Success -> {
                    Snackbar.make(
                        binding.root,
                        "Pilihanmu sudah tercatat! Terima kasih sudah ikut voting.",
                        Snackbar.LENGTH_LONG
                    ).show()
                    viewModel.loadPolls(session.bearerToken(), "active")
                    viewModel.loadHistoryPreview(session.bearerToken())
                }
                is Resource.Error -> {
                    Snackbar.make(binding.root, resource.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    // ── Dropdown helpers ────────────────────────────────
    private fun toggleProfileDropdown() {
        if (binding.profileDropdownCard.visibility == View.VISIBLE) {
            hideProfileDropdown()
        } else {
            binding.profileDropdownCard.visibility = View.VISIBLE
            binding.profileDropdownCard.alpha = 0f
            binding.profileDropdownCard.animate().alpha(1f).setDuration(150).start()
            binding.ivUserChevron.animate().rotation(180f).setDuration(150).start()
        }
    }

    private fun hideProfileDropdown() {
        if (binding.profileDropdownCard.visibility != View.VISIBLE) return
        binding.profileDropdownCard.animate().alpha(0f).setDuration(150)
            .withEndAction { binding.profileDropdownCard.visibility = View.GONE }.start()
        binding.ivUserChevron.animate().rotation(0f).setDuration(150).start()
    }

    private fun toggleNotificationPopover() {
        if (binding.notificationPopoverCard.visibility == View.VISIBLE) {
            hideNotificationPopover()
        } else {
            binding.notificationPopoverCard.visibility = View.VISIBLE
            binding.notificationPopoverCard.alpha = 0f
            binding.notificationPopoverCard.animate().alpha(1f).setDuration(150).start()
        }
    }

    private fun hideNotificationPopover() {
        if (binding.notificationPopoverCard.visibility != View.VISIBLE) return
        binding.notificationPopoverCard.animate().alpha(0f).setDuration(150)
            .withEndAction { binding.notificationPopoverCard.visibility = View.GONE }.start()
    }

    private fun goToLogin() {
        startActivity(Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
