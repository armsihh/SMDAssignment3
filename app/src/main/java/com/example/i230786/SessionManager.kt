package com.example.i230786

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64

object SessionManager {

    private const val PREF_NAME = "user_session"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USERNAME = "username"
    private const val KEY_FIRST_TIME = "first_time"
    private const val KEY_PROFILE_PIC = "profile_pic"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveUser(id: Int, username: String, firstTime: Int, base64Pic: String) {
        prefs.edit()
            .putInt(KEY_USER_ID, id)
            .putString(KEY_USERNAME, username)
            .putInt(KEY_FIRST_TIME, firstTime)
            .putString(KEY_PROFILE_PIC, base64Pic)
            .apply()
    }

    fun getProfilePicBase64(): String? {
        return prefs.getString(KEY_PROFILE_PIC, null)
    }

    fun getProfilePic(): String {
        return prefs.getString(KEY_PROFILE_PIC, "") ?: ""
    }


    fun isLoggedIn(): Boolean = prefs.contains(KEY_USER_ID)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun getUsername(): String? = prefs.getString(KEY_USERNAME, null)

    fun getFirstTime(): Int = prefs.getInt(KEY_FIRST_TIME, 1)

    fun getProfileBitmap(): Bitmap? {
        val base64 = prefs.getString(KEY_PROFILE_PIC, null) ?: return null
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}
