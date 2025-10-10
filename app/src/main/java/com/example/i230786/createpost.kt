package com.example.i230786

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class createpost : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_createpost)

        var cancel=findViewById<TextView>(R.id.cancelbtn)
        var next=findViewById<TextView>(R.id.nextbtn)

        cancel.setOnClickListener {
            finish()
        }

        next.setOnClickListener {
            finish()
        }
    }
}