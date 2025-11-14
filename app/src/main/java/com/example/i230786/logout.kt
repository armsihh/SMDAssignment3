package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.RelativeLayout
import androidx.appcompat.app.AppCompatActivity
import java.net.HttpURLConnection
import java.net.URL

class logout : AppCompatActivity() {

    private val API_LOGOUT = "http://192.168.10.9/smdass3/logout.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_logout)

        SessionManager.init(this)

        val backBtn = findViewById<ImageButton>(R.id.backbtn)
        val logoutBtn = findViewById<RelativeLayout>(R.id.logoutbtn)

        backBtn.setOnClickListener {
            finish()
        }

        logoutBtn.setOnClickListener {
            logoutUser()
        }
    }

    private fun logoutUser() {
        Thread {
            try {
                val url = URL(API_LOGOUT)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true

                val id = SessionManager.getUserId()
                conn.outputStream.write("id=$id".toByteArray())

                conn.inputStream.bufferedReader().readText()

            } catch (_: Exception) {}

            runOnUiThread {
                SessionManager.logout()
                startActivity(Intent(this, login::class.java))
                finish()
            }
        }.start()
    }
}
