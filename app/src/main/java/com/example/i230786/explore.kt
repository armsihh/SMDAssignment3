package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class explore : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_explore)

        var homepg=findViewById<ImageButton>(R.id.homebtn)
        var explorepg=findViewById<ImageButton>(R.id.searchbtn)
        var newpostpg=findViewById<ImageButton>(R.id.newpostbtn)
        var notifpg=findViewById<ImageButton>(R.id.notifbtn)
        var myaccountpg=findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.myaccbtn)
        var searchbar=findViewById<EditText>(R.id.searchbar)

        homepg.setOnClickListener {
            val intent1 = Intent(this, home::class.java)
            startActivity(intent1)
            finish()
        }

        /*explorepg.setOnClickListener {
            val intent1 = Intent(this, explore::class.java)
            startActivity(intent1)
        }*/

        newpostpg.setOnClickListener {
            val intent1 = Intent(this, createpost::class.java)
            startActivity(intent1)
        }

        notifpg.setOnClickListener {
            val intent1 = Intent(this, followingnotif::class.java)
            startActivity(intent1)
        }

        val profileBitmap = SessionManager.getProfileBitmap()
        if (profileBitmap != null) {
            myaccountpg.setImageBitmap(profileBitmap)
        } else {
            // Fallback to default drawable
            myaccountpg.setImageResource(R.drawable.mypfp)
        }

        myaccountpg.setOnClickListener {
            val intent1 = Intent(this, myaccount::class.java)
            startActivity(intent1)
        }

        searchbar.setOnClickListener {
            val intent1 = Intent(this, search::class.java)
            startActivity(intent1)
        }

    }
}