package com.example.vonic.utils

object Constants {
    /**
     * ⚠️ SERVER BASE URL
     * Ganti URL ini sesuai dengan lokasi server Laravel backend Anda:
     * - Emulator Android ke Localhost Laptop: "http://10.0.2.2:8000/"
     * - Perangkat HP Fisik ke Laptop (Wi-Fi sama): "http://192.168.x.x:8000/"
     * - Server Production/Staging: "https://vonic-api.example.com/"
     */
    const val BASE_URL = "https://vonic-navy.vercel.app/"

    /**
     * ⚠️ GOOGLE WEB CLIENT ID
     * Masukkan Web Client ID dari Google Cloud Console proyek Anda di sini.
     */
    const val GOOGLE_WEB_CLIENT_ID = "10033900562-p7e17i6tcpkdhk60cpf3nl5rv57be1n3.apps.googleusercontent.com"

    // SharedPreferences Keys
    const val PREF_NAME      = "vonic_prefs"
    const val KEY_TOKEN      = "auth_token"
    const val KEY_USER_NAME  = "user_name"
    const val KEY_USER_EMAIL = "user_email"
    const val KEY_USER_ROLE  = "user_role"
    const val KEY_USER_NIP   = "user_nip"
    const val KEY_USER_UNIT  = "user_unit"

    // Intent Extras
    const val EXTRA_POLL_ID    = "extra_poll_id"
    const val EXTRA_HISTORY_ID = "extra_history_id"
}
