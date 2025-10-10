package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class login : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        var signuptxt = findViewById<TextView>(R.id.signupbtn)
        var loginbtn = findViewById<ImageButton>(R.id.loginbtn)

        signuptxt.setOnClickListener {
            val intent2 = Intent(this, signup::class.java)
            startActivity(intent2)
        }

        loginbtn.setOnClickListener {
            val intent3 = Intent(this, home::class.java)
            startActivity(intent3)
            finish()
        }


    }
}