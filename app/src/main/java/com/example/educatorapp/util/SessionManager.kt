package com.example.educatorapp.util

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("UserSession", Context.MODE_PRIVATE)

    companion object {
        private const val USER_EMAIL = "user_email"
        private const val JOINED_DATE="joined_date"
        private  const val IS_LOGGED_IN = "is_logged_in"
        private const val USER_NAME = "user_name"
        private const val USER_ROLE = "user_role"
        private const val USER_ID = "user_id"
    }

    //Session Creation
    fun createSession(name: String, email: String, role: String, userId: Int = 0, dateJoined: Long? = null) {
        val editor = prefs.edit()
        editor.putBoolean(IS_LOGGED_IN, true)
        editor.putInt(USER_ID, userId)
        editor.putString(USER_NAME,name)
        editor.putString(USER_EMAIL, email)
        editor.putString(USER_ROLE, role)

        // Store joined date
        if (dateJoined != null) {
            editor.putString(JOINED_DATE, convertTimestampToDate(dateJoined))
        } else if (!prefs.contains(JOINED_DATE)) {
            editor.putString(JOINED_DATE, getCurrentDate())
        }

        editor.commit()
    }

    private fun convertTimestampToDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(IS_LOGGED_IN, false)
    }
    // get User Name
    fun getUserName(): String? {
        return prefs.getString(USER_NAME, null)
    }
    // get UserEmail
    fun getUserEmail(): String? {
        return prefs.getString(USER_EMAIL, null)
    }
    //get UserRole
    fun getUserRole(): String? {
        return prefs.getString(USER_ROLE, null)
    }
    //get UserId
    fun getUserId(): Int {
        return prefs.getInt(USER_ID, 0)
    }
    // Joined Date
    fun getJoinedDate(): String? {
        return prefs.getString(JOINED_DATE, null)
    }
    // Getting currentdate
    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date())
    }

    // ── Profile fields (generic key-value store) ──────────────────
    fun saveProfileField(key: String, value: String) {
        prefs.edit().putString("profile_$key", value).commit()
    }

    fun getProfileField(key: String, default: String = ""): String {
        return prefs.getString("profile_$key", default) ?: default
    }

    //logout
    fun logout() {
        prefs.edit().clear().commit()
    }
}