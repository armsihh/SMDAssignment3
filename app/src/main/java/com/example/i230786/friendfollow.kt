package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import de.hdodenhof.circleimageview.CircleImageView

class friendfollow : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_friendfollow)

        // ---------------------------------------------------
        // 1. Get user data from Intent
        // ---------------------------------------------------
        val userId = intent.getStringExtra("id")
        val username = intent.getStringExtra("username")
        val firstName = intent.getStringExtra("first_name")
        val lastName = intent.getStringExtra("last_name")
        val email = intent.getStringExtra("email")

        // ---------------------------------------------------
        // 2. Bind views from XML
        // ---------------------------------------------------
        val usernameTop = findViewById<TextView>(R.id.username)   // top bar
        val nameText = findViewById<TextView>(R.id.name)          // full name
        val bioText = findViewById<TextView>(R.id.bio)            // bio (optional)
        val emailButtonText = findViewById<TextView>(R.id.emailtext)

        // ---------------------------------------------------
        // 3. Display the info on screen
        // ---------------------------------------------------
        usernameTop.text = username
        nameText.text = "$firstName $lastName"
        bioText.text = email

        // OPTIONAL: If you want, assign bio or other fields too
        // bioText.text = "Email: $email"  // example

        // ---------------------------------------------------
        // Bottom Navigation
        // ---------------------------------------------------
        val homepg = findViewById<ImageButton>(R.id.homebtn)
        val explorepg = findViewById<ImageButton>(R.id.searchbtn)
        val newpostpg = findViewById<ImageButton>(R.id.newpostbtn)
        val notifpg = findViewById<ImageButton>(R.id.notifbtn)
        val myaccountpg = findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.myaccbtn)
        val followbtn = findViewById<ImageButton>(R.id.followbtn)
        val backbtn = findViewById<ImageButton>(R.id.backbtn)

        homepg.setOnClickListener { finish() }

        explorepg.setOnClickListener {
            startActivity(Intent(this, explore::class.java))
        }

        newpostpg.setOnClickListener {
            startActivity(Intent(this, createpost::class.java))
        }

        notifpg.setOnClickListener {
            startActivity(Intent(this, followingnotif::class.java))
        }

        myaccountpg.setOnClickListener {
            startActivity(Intent(this, myaccount::class.java))
        }

        followbtn.setOnClickListener {
            startActivity(Intent(this, friendfollowing::class.java))
            finish()
        }

        backbtn.setOnClickListener {
            finish()
        }
    }
}
