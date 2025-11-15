package com.example.i230786

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

@SuppressLint("CustomSplashScreen")
class splashscreen : AppCompatActivity() {

    private val SPLASH_TIMEOUT: Long = 5000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splashscreen)

        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this@splashscreen, signinoptions::class.java) // Target is signup
            startActivity(intent)
            finish()
        }, SPLASH_TIMEOUT)
    }
}