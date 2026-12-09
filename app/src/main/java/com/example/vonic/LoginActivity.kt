
package com.example.vonic

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import com.example.vonic.databinding.ActivityLoginBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var googleAuthHelper: GoogleAuthHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        googleAuthHelper = GoogleAuthHelper(this)

        setupWindowInsets()

        // Login hanya melalui Google SSO
        binding.btnLoginWithEmail.setOnClickListener {
            loginWithSso()
        }

        // Dev login (tekan tahan tombol login) untuk testing akun sivitas dummy di emulator
        binding.btnLoginWithEmail.setOnLongClickListener {
            showDevEmailLoginDialog()
            true
        }

        // Validasi token tersimpan ke server sebelum auto-login
        if (TokenStore.load(this) != null) {
            setLoading(true)
            lifecycleScope.launch {
                VonicRepository.me()
                    .onSuccess {
                        goToMain()
                    }
                    .onFailure {
                        TokenStore.clear(this@LoginActivity)
                        setLoading(false)
                    }
            }
        }
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            binding.headerInstitusi.updatePadding(
                top = systemBars.top + 24
            )

            binding.tvFooter.updatePadding(
                bottom = systemBars.bottom + 12
            )

            insets
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.pbLoginLoading.visibility =
            if (isLoading) View.VISIBLE else View.GONE

        binding.tvBtnLogin.visibility =
            if (isLoading) View.INVISIBLE else View.VISIBLE

        binding.ivBtnLogin.visibility =
            if (isLoading) View.INVISIBLE else View.VISIBLE

        binding.btnLoginWithEmail.isEnabled = !isLoading
    }

    private fun loginWithSso() {
        lifecycleScope.launch {
            setLoading(true)

            try {
                val idToken = try {
                    googleAuthHelper.getGoogleIdToken()
                } catch (e: Exception) {
                    android.util.Log.e(
                        "VonicSSO",
                        "Google SSO gagal",
                        e
                    )

                    null
                }

                if (!idToken.isNullOrEmpty()) {
                    executeBackendLogin(
                        emailOrToken = idToken,
                        password = "sso"
                    )
                } else {
                    Snackbar.make(
                        binding.root,
                        "Login Google dibatalkan atau gagal. Silakan coba lagi.",
                        Snackbar.LENGTH_LONG
                    ).show()
                }

            } finally {
                setLoading(false)
            }
        }
    }

    private suspend fun executeBackendLogin(
        emailOrToken: String,
        password: String
    ) {
        VonicRepository.login(emailOrToken, password)
            .onSuccess { loginData ->

                val resolvedEmail = loginData.user?.email
                    ?.takeIf { it.isNotBlank() }
                    ?: if (emailOrToken.contains("@")) {
                        emailOrToken
                    } else {
                        ""
                    }

                val userName = loginData.user?.name
                    ?: resolvedEmail.substringBefore("@")
                        .replace(".", " ")
                        .split(" ")
                        .joinToString(" ") {
                            it.replaceFirstChar { char ->
                                char.uppercase()
                            }
                        }

                saveSessionAndProceed(
                    token = loginData.token,
                    userName = userName,
                    userEmail = resolvedEmail
                )
            }
            .onFailure { e ->

                when (e) {
                    is ConnectException -> {
                        showNetworkErrorDialog(
                            "Tidak dapat terhubung ke server database.\n\n" +
                                    "Pastikan backend Laravel sudah dinyalakan."
                        )
                    }

                    is UnknownHostException -> {
                        showNetworkErrorDialog(
                            "Host server tidak ditemukan. Periksa koneksi dan BASE_URL."
                        )
                    }

                    is SocketTimeoutException -> {
                        showNetworkErrorDialog(
                            "Koneksi ke server timeout. Silakan coba lagi."
                        )
                    }

                    is HttpException -> {
                        val errorString =
                            e.response()?.errorBody()?.string()

                        val parsedMsg = try {
                            JSONObject(errorString ?: "")
                                .optString(
                                    "message",
                                    "Login gagal (${e.code()})"
                                )
                        } catch (_: Exception) {
                            "Login gagal (HTTP ${e.code()})"
                        }

                        Snackbar.make(
                            binding.root,
                            parsedMsg,
                            Snackbar.LENGTH_LONG
                        ).show()
                    }

                    else -> {
                        Snackbar.make(
                            binding.root,
                            "Error: ${e.localizedMessage ?: e.javaClass.simpleName}",
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                }
            }
    }

    private fun showDevEmailLoginDialog() {
        val input = android.widget.EditText(this).apply {
            hint = "budi.santoso@mail.ugm.ac.id"
            setText("budi.santoso@mail.ugm.ac.id")
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            setPadding(48, 32, 48, 32)
        }
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Dev Login (Akun Sivitas)")
            .setMessage("Masukkan email @mail.ugm.ac.id yang terdaftar sebagai user:")
            .setView(input)
            .setPositiveButton("Masuk") { _, _ ->
                val email = input.text.toString().trim()
                if (email.isNotEmpty()) {
                    lifecycleScope.launch {
                        setLoading(true)
                        try {
                            executeBackendLogin(emailOrToken = email, password = "")
                        } finally {
                            setLoading(false)
                        }
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showNetworkErrorDialog(message: String) {
        VonicDialog.showConfirm(
            activity = this,
            title = "Koneksi Database Gagal",
            message = message,
            positiveText = "Coba Lagi",
            negativeText = "Tutup",
            isDanger = false
        ) {
            loginWithSso()
        }
    }

    private fun saveSessionAndProceed(
        token: String,
        userName: String,
        userEmail: String = ""
    ) {
        TokenStore.save(this, token)

        getSharedPreferences("vonic_prefs", MODE_PRIVATE)
            .edit()
            .putString("user_name", userName)
            .putString("user_email", userEmail)
            .apply()

        Toast.makeText(
            this,
            "Login berhasil. Selamat datang!",
            Toast.LENGTH_SHORT
        ).show()

        goToMain()
    }

    private fun goToMain() {
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )

        finish()
    }
}
