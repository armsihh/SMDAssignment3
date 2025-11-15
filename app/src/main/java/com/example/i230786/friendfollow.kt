package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


class friendfollow : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_friendfollow)

        var homepg=findViewById<ImageButton>(R.id.homebtn)
        var explorepg=findViewById<ImageButton>(R.id.searchbtn)
        var newpostpg=findViewById<ImageButton>(R.id.newpostbtn)
        var notifpg=findViewById<ImageButton>(R.id.notifbtn)
        var myaccountpg=findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.myaccbtn)
        var followbtn=findViewById<ImageButton>(R.id.followbtn)
        var backbtn=findViewById<ImageButton>(R.id.backbtn)

        homepg.setOnClickListener {
            /*val intent1 = Intent(this, home::class.java)
            startActivity(intent1)*/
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

        myaccountpg.setOnClickListener {
            val intent1 = Intent(this, myaccount::class.java)
            startActivity(intent1)
        }

        followbtn.setOnClickListener {
            var intent1 = Intent(this, friendfollowing::class.java)
            startActivity(intent1)
            finish()
        }

        backbtn.setOnClickListener {
            finish()
        }

    }
}