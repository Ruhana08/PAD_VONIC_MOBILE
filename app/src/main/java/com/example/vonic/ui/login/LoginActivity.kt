package com.example.vonic.ui.login

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.vonic.GoogleAuthHelper
import com.example.vonic.MainActivity
import com.example.vonic.R
import com.example.vonic.data.remote.api.ApiClient
import com.example.vonic.data.remote.dto.LoginRequest
import com.example.vonic.databinding.ActivityLoginBinding
import com.example.vonic.utils.Constants
import com.example.vonic.utils.SessionManager
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager
    private lateinit var googleAuthHelper: GoogleAuthHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        googleAuthHelper = GoogleAuthHelper(this)

        // Jika sudah login → langsung ke MainActivity
        if (session.isLoggedIn()) {
            goToMain()
            return
        }

        setupStyledText()

        binding.btnLoginWithEmail.setOnClickListener {
            loginWithSso()
        }
    }

    private fun setupStyledText() {
        // Highlight kata "Vonic" dengan warna biru primary + bold seperti desain Figma
        val descText = "Selamat datang di Sistem Pemilihan Destinasi Kegiatan Bersama Vonic. Silakan masuk untuk memberikan hak suara Anda!"
        val vonicIdx = descText.indexOf("Vonic")
        if (vonicIdx >= 0) {
            val ssb = SpannableStringBuilder(descText)
            ssb.setSpan(
                ForegroundColorSpan(ContextCompat.getColor(this, R.color.primary_main)),
                vonicIdx,
                vonicIdx + "Vonic".length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            ssb.setSpan(
                StyleSpan(Typeface.BOLD),
                vonicIdx,
                vonicIdx + "Vonic".length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            binding.tvDesc.text = ssb
        }

        // Bold "SSO UGM" pada tombol login
        val btnText = "Login melalui SSO UGM"
        val ssoIdx = btnText.indexOf("SSO UGM")
        if (ssoIdx >= 0) {
            val ssbBtn = SpannableStringBuilder(btnText)
            ssbBtn.setSpan(
                StyleSpan(Typeface.BOLD),
                ssoIdx,
                ssoIdx + "SSO UGM".length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            binding.tvBtnLogin.text = ssbBtn
        }
    }

    private fun loginWithSso() {
        lifecycleScope.launch {
            binding.pbLoginLoading.visibility = View.VISIBLE
            binding.btnLoginWithEmail.isEnabled = false

            try {
                // 1. Ambil ID Token dari Google SSO
                val idToken = try {
                    googleAuthHelper.getGoogleIdToken()
                } catch (e: Exception) {
                    null
                }

                if (!idToken.isNullOrEmpty()) {
                    // 2. Kirim token SSO ke backend database Laravel
                    executeBackendLogin(emailOrToken = idToken, password = "sso")
                } else {
                    // Jika Google SSO di emulator/device belum siap atau user batal
                    showSsoOptionDialog("Google SSO belum terkonfigurasi pada emulator/perangkat ini.")
                }

            } finally {
                binding.pbLoginLoading.visibility = View.GONE
                binding.btnLoginWithEmail.isEnabled = true
            }
        }
    }

    private suspend fun executeBackendLogin(emailOrToken: String, password: String) {
        try {
            val response = ApiClient.vonicApiService.login(
                LoginRequest(email = emailOrToken, password = password)
            )

            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                val loginData = apiResponse.data

                if (apiResponse.success && loginData != null) {
                    val user = loginData.user

                    session.saveSession(
                        token = loginData.token,
                        name = user.name,
                        email = user.email,
                        role = user.role,
                        nip = user.nip,
                        unit = user.unit
                    )
                    goToMain()
                } else {
                    val errMsg = apiResponse.message ?: "Login gagal. Akun tidak ditemukan."
                    Snackbar.make(binding.root, errMsg, Snackbar.LENGTH_LONG).show()
                }
            } else {
                val errorString = response.errorBody()?.string()
                val parsedMsg = try {
                    JSONObject(errorString ?: "").optString("message", "Login gagal (${response.code()})")
                } catch (e: Exception) {
                    "Login gagal (HTTP ${response.code()})"
                }
                Snackbar.make(binding.root, parsedMsg, Snackbar.LENGTH_LONG).show()
            }

        } catch (e: ConnectException) {
            showNetworkErrorDialog("Tidak dapat terhubung ke server database di:\n${Constants.BASE_URL}\n\nPastikan backend Laravel Anda sudah dinyalakan.")
        } catch (e: UnknownHostException) {
            showNetworkErrorDialog("Host server tidak ditemukan (${Constants.BASE_URL}). Periksa koneksi / BASE_URL.")
        } catch (e: SocketTimeoutException) {
            showNetworkErrorDialog("Koneksi ke server timeout. Silakan coba lagi.")
        } catch (e: Exception) {
            Snackbar.make(binding.root, "Error: ${e.localizedMessage ?: e.javaClass.simpleName}", Snackbar.LENGTH_LONG).show()
        }
    }

    private fun showSsoOptionDialog(detailMsg: String) {
        AlertDialog.Builder(this)
            .setTitle("Info Login SSO UGM")
            .setMessage("$detailMsg\n\nPilih opsi login untuk pengujian:")
            .setPositiveButton("Gunakan Akun Uji SSO") { _, _ ->
                lifecycleScope.launch {
                    binding.pbLoginLoading.visibility = View.VISIBLE
                    binding.btnLoginWithEmail.isEnabled = false
                    executeBackendLogin(emailOrToken = "sivitas.dtedi@ugm.ac.id", password = "sso")
                    binding.pbLoginLoading.visibility = View.GONE
                    binding.btnLoginWithEmail.isEnabled = true
                }
            }
            .setNeutralButton("Mode Demo App") { _, _ ->
                session.saveSession(
                    token = "demo_bearer_token_12345",
                    name = "Melisa Danuar",
                    email = "melisa.danuar@ugm.ac.id",
                    role = "pemilih",
                    nip = "199203152026012001",
                    unit = "DTEDI SV UGM"
                )
                goToMain()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showNetworkErrorDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Koneksi Database Gagal")
            .setMessage(message)
            .setPositiveButton("Mode Demo App") { _, _ ->
                session.saveSession(
                    token = "demo_bearer_token_12345",
                    name = "Melisa Danuar",
                    email = "melisa.danuar@ugm.ac.id",
                    role = "pemilih",
                    nip = "199203152026012001",
                    unit = "DTEDI SV UGM"
                )
                goToMain()
            }
            .setNegativeButton("Coba Lagi") { _, _ -> loginWithSso() }
            .show()
    }

    private fun goToMain() {
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )
        finish()
    }
}
