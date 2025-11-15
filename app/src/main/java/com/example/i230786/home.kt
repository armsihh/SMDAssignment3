package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.RelativeLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


class home : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)


        var homepg=findViewById<ImageButton>(R.id.homebtn)
        var explorepg=findViewById<ImageButton>(R.id.searchbtn)
        var newpostpg=findViewById<ImageButton>(R.id.newpostbtn)
        var notifpg=findViewById<ImageButton>(R.id.notifbtn)
        var myaccountpg=findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.myaccbtn)
        var dmpg=findViewById<ImageButton>(R.id.dmbtn)
        var camerapg=findViewById<ImageButton>(R.id.camerabtn)
        var mystorypg=findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.urstory)
        var friendstorypg=findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.friend1story)
        var friendaccbtn=findViewById<RelativeLayout>(R.id.post2head)

        /*homepg.setOnClickListener {
            val intent1 = Intent(this, home::class.java)
            startActivity(intent1)
            finish()
        }*/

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

        myaccountpg.setOnClickListener {
            val intent1 = Intent(this, myaccount::class.java)
            startActivity(intent1)
        }

        dmpg.setOnClickListener {
            val intent1 = Intent(this, inbox::class.java)
            startActivity(intent1)
        }

        camerapg.setOnClickListener {
            val intent1 = Intent(this, storycamera::class.java)
            startActivity(intent1)
        }

        mystorypg.setOnClickListener {
            val intent1 = Intent(this, mystory::class.java)
            startActivity(intent1)
        }

        friendstorypg.setOnClickListener {
            val intent1 = Intent(this, friendstory::class.java)
            startActivity(intent1)
        }

        friendaccbtn.setOnClickListener {
            var intent=Intent(this, friendfollow::class.java)
            startActivity(intent)
        }

    }
}