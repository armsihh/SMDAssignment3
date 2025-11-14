package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class myaccount : AppCompatActivity()
{
    override fun onCreate(savedInstanceState: Bundle?)
    {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_myaccount)

        var homepg=findViewById<ImageButton>(R.id.homebtn)
        var explorepg=findViewById<ImageButton>(R.id.searchbtn)
        var newpostpg=findViewById<ImageButton>(R.id.newpostbtn)
        var notifpg=findViewById<ImageButton>(R.id.notifbtn)
        var myaccountpg=findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.myaccbtn)
        var hlpage=findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.hl1)
        var storypg=findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.profile_pic)
        var editpg=findViewById<ImageView>(R.id.editprofilebtn)
        var options = findViewById<ImageView>(R.id.options)

        options.setOnClickListener {
            startActivity(Intent(this, logout::class.java))
        }

        homepg.setOnClickListener {
            val intent1 = Intent(this, home::class.java)
            startActivity(intent1)
            finish()
        }

        explorepg.setOnClickListener {
            val intent1 = Intent(this, explore::class.java)
            startActivity(intent1)
        }

        newpostpg.setOnClickListener {
            val intent1 = Intent(this, createpost::class.java)
            startActivity(intent1)
        }

        notifpg.setOnClickListener {
            val intent1 = Intent(this, followingnotif::class.java)
            startActivity(intent1)
        }

        /*myaccountpg.setOnClickListener {
            val intent1 = Intent(this, myaccount::class.java)
            startActivity(intent1)
        }*/

        hlpage.setOnClickListener {
            val intent1 = Intent(this, highlight::class.java)
            startActivity(intent1)
        }

        storypg.setOnClickListener {
            val intent=Intent(this, mystory::class.java)
            startActivity(intent)
        }

        editpg.setOnClickListener {
            var intent=Intent(this,editprofile::class.java)
            startActivity(intent)
        }
    }
}