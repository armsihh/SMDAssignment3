package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.RelativeLayout
import androidx.appcompat.app.AppCompatActivity
import java.net.HttpURLConnection
import java.net.URL

class logout : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_logout)

        SessionManager.init(this)

        val backBtn = findViewById<ImageButton>(R.id.backbtn)
        val logoutBtn = findViewById<RelativeLayout>(R.id.logoutbtn)

        backBtn.setOnClickListener { finish() }

        logoutBtn.setOnClickListener { logoutUser() }
    }

    private fun logoutUser() {
        val userId = SessionManager.getUserId()

        // set offline
        Thread {
            try {
                val url = URL("http://192.168.18.20/smdass3/go_offline.php")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.outputStream.write("id=$userId".toByteArray())
                conn.inputStream.bufferedReader().readText()
            } catch (_: Exception) {}
        }.start()

        SessionManager.logout()
        startActivity(Intent(this, login::class.java))
        finish()
    }
}
