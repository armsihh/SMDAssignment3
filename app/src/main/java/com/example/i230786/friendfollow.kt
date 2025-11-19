package com.example.i230786

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import de.hdodenhof.circleimageview.CircleImageView
import org.json.JSONObject

class friendfollow : AppCompatActivity() {

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_friendfollow)

        // ---------------------------------------------------
        // Get user data from Intent
        // ---------------------------------------------------
        val userId = intent.getStringExtra("id")!!
        val username = intent.getStringExtra("username")!!
        val firstName = intent.getStringExtra("first_name")!!
        val lastName = intent.getStringExtra("last_name")!!
        val email = intent.getStringExtra("email")!!

        // ---------------------------------------------------
        // Bind Views
        // ---------------------------------------------------
        findViewById<TextView>(R.id.username).text = username
        findViewById<TextView>(R.id.name).text = "$firstName $lastName"
        findViewById<TextView>(R.id.bio).text = email

        val followBtn = findViewById<Button>(R.id.followButton)
        val backBtn = findViewById<ImageButton>(R.id.backbtn)

        // ---------- Bottom Navigation ----------
        findViewById<ImageButton>(R.id.homebtn).setOnClickListener { finish() }

        findViewById<ImageButton>(R.id.searchbtn).setOnClickListener {
            startActivity(Intent(this, explore::class.java))
        }

        findViewById<ImageButton>(R.id.newpostbtn).setOnClickListener {
            startActivity(Intent(this, createpost::class.java))
        }

        findViewById<ImageButton>(R.id.notifbtn).setOnClickListener {
            startActivity(Intent(this, followingnotif::class.java))
        }

        findViewById<CircleImageView>(R.id.myaccbtn).setOnClickListener {
            startActivity(Intent(this, myaccount::class.java))
        }

        backBtn.setOnClickListener { finish() }

        // ---------------------------------------------------
        // Check follow status first
        // ---------------------------------------------------
        checkFollowStatus(userId, followBtn)

        // ---------------------------------------------------
        // Follow Button Click
        // ---------------------------------------------------
        followBtn.setOnClickListener {
            sendFollowRequest(userId, followBtn)
        }
    }

    // ---------------------------------------------------
    // Check Follow Status
    // ---------------------------------------------------
    private fun checkFollowStatus(receiverId: String, followBtn: Button) {
        val senderId = SessionManager.getUserId().toString()
        val url =
            "http://192.168.18.20/smdass3/follow_status.php?sender_id=$senderId&receiver_id=$receiverId"

        val req = StringRequest(Request.Method.GET, url,
            { response ->
                val obj = JSONObject(response)
                val status = obj.getString("status")

                when (status) {
                    "requested" -> followBtn.text = "Requested"
                    "accepted" -> followBtn.text = "Following"
                    else -> followBtn.text = "Follow"
                }
            },
            {}
        )

        Volley.newRequestQueue(this).add(req)
    }

    // ---------------------------------------------------
    // Send Follow Request
    // ---------------------------------------------------
    private fun sendFollowRequest(receiverId: String, followBtn: Button) {
        val senderId = SessionManager.getUserId().toString()
        val url = "http://192.168.18.20/smdass3/send_request.php"

        val req = object : StringRequest(Method.POST, url,
            {
                followBtn.text = "Requested"
            },
            {}
        ) {
            override fun getParams(): MutableMap<String, String> {
                val map = HashMap<String, String>()
                map["sender_id"] = senderId
                map["receiver_id"] = receiverId
                return map
            }
        }

        Volley.newRequestQueue(this).add(req)
    }
}