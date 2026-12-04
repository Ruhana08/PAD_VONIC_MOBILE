package com.example.vonic

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vonic.databinding.ActivityHistoryBinding
import com.example.vonic.ui.history.HistoryAdapter
import com.example.vonic.ui.history.HistoryViewModel
import com.example.vonic.utils.Resource
import com.example.vonic.utils.SessionManager
import com.example.vonic.utils.hide
import com.example.vonic.utils.show
import com.google.android.material.snackbar.Snackbar

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private val viewModel: HistoryViewModel by viewModels()
    private lateinit var session: SessionManager
    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        setupWindowInsets()
        setupRecyclerView()
        setupBottomNavigation()
        setupPaginationButtons()
        observeViewModel()

        viewModel.loadHistory(session.bearerToken(), page = 1)
    }

    private fun setupWindowInsets() {
        val origHeaderPad = binding.headerBar.paddingTop
        val origNavPad    = binding.bottomNavigation.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.headerBar.updatePadding(top = origHeaderPad + bars.top)
            binding.bottomNavigation.updatePadding(bottom = origNavPad + bars.bottom)
            insets
        }
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter(fullWidth = true) { history ->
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
        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(this@HistoryActivity)
            adapter = historyAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun observeViewModel() {
        viewModel.history.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressHistory.show()
                    binding.rvHistory.hide()
                    binding.tvNoHistory.hide()
                }
                is Resource.Success -> {
                    binding.progressHistory.hide()
                    if (resource.data.isEmpty()) {
                        binding.rvHistory.hide()
                        binding.tvNoHistory.show()
                    } else {
                        binding.rvHistory.show()
                        binding.tvNoHistory.hide()
                        historyAdapter.submitList(resource.data)
                    }
                    updatePaginationUI()
                }
                is Resource.Error -> {
                    binding.progressHistory.hide()
                    binding.rvHistory.show()
                    Snackbar.make(binding.root, resource.message, Snackbar.LENGTH_LONG).show()
                    updatePaginationUI()
                }
            }
        }
    }

    private fun setupPaginationButtons() {
        binding.btnPrevPage.setOnClickListener {
            viewModel.prevPage(session.bearerToken())
        }
        binding.btnNextPage.setOnClickListener {
            viewModel.nextPage(session.bearerToken())
        }
    }

    private fun updatePaginationUI() {
        val page = viewModel.getCurrentPage()
        binding.tvPageBadge.text = "Hal. $page"
        binding.btnPrevPage.alpha = if (page == 1) 0.4f else 1.0f
        binding.btnPrevPage.isEnabled = page > 1
    }

    private fun setupBottomNavigation() {
        binding.navBeranda.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            })
            finish()
        }
        binding.navRiwayat.setOnClickListener {
            binding.scrollView.smoothScrollTo(0, 0)
        }
    }
}
