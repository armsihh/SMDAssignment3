package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class signinoptions : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signinoptions)

        SessionManager.init(this)

        val usernameTxt = findViewById<TextView>(R.id.username)
        val dpView = findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.dp)

        usernameTxt.text = SessionManager.getUsername() ?: "User"
        dpView.setImageBitmap(SessionManager.getProfileBitmap())

        val signupTxt = findViewById<TextView>(R.id.signupbtn)
        val switchAcct = findViewById<TextView>(R.id.switchaccttxt)
        val loginBtn = findViewById<ImageButton>(R.id.loginbtn)

        signupTxt.setOnClickListener {
            startActivity(Intent(this, signup::class.java))
        }

        switchAcct.setOnClickListener {
            startActivity(Intent(this, login::class.java))
        }

        loginBtn.setOnClickListener {
            startActivity(Intent(this, login::class.java))
            finish()
        }
    }
}
