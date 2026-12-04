package com.example.vonic.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.vonic.utils.Constants.KEY_TOKEN
import com.example.vonic.utils.Constants.KEY_USER_EMAIL
import com.example.vonic.utils.Constants.KEY_USER_NAME
import com.example.vonic.utils.Constants.KEY_USER_NIP
import com.example.vonic.utils.Constants.KEY_USER_ROLE
import com.example.vonic.utils.Constants.KEY_USER_UNIT
import com.example.vonic.utils.Constants.PREF_NAME

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveSession(token: String, name: String, email: String, role: String,
                    nip: String?, unit: String?) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_NAME, name)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_ROLE, role)
            .putString(KEY_USER_NIP, nip)
            .putString(KEY_USER_UNIT, unit)
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)
    fun getUserName(): String? = prefs.getString(KEY_USER_NAME, null)
    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)
    fun getUserRole(): String? = prefs.getString(KEY_USER_ROLE, null)
    fun getUserNip(): String? = prefs.getString(KEY_USER_NIP, null)
    fun getUserUnit(): String? = prefs.getString(KEY_USER_UNIT, null)

    fun isLoggedIn(): Boolean = getToken() != null

    fun clearSession() = prefs.edit().clear().apply()

    /** Header "Bearer <token>" untuk Retrofit */
    fun bearerToken(): String = "Bearer ${getToken()}"
}
