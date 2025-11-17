package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import de.hdodenhof.circleimageview.CircleImageView
import org.json.JSONObject

class myaccount : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_myaccount)

        // -------------------------
        // Load user ID from session
        // -------------------------
        val userId = SessionManager.getUserId()

        if (userId != -1) {
            loadUserData(userId.toString())
            loadFollowingCount(userId.toString())
        } else {
            Toast.makeText(this, "Error: No User ID Found!", Toast.LENGTH_LONG).show()
        }

        // Navigation
        findViewById<ImageButton>(R.id.searchbtn).setOnClickListener {
            startActivity(Intent(this, explore::class.java))
        }

        findViewById<ImageView>(R.id.options).setOnClickListener {
            startActivity(Intent(this, logout::class.java))
        }
    }

    // -------------------------
    // Load User Profile
    // -------------------------
    private fun loadUserData(userId: String) {
        val url = "http://192.168.10.9/smdass3/get_user.php?id=$userId"

        val request = StringRequest(
            Request.Method.GET, url,
            { response ->
                val obj = JSONObject(response)

                findViewById<TextView>(R.id.username).text = obj.getString("username")
                findViewById<TextView>(R.id.name).text =
                    obj.getString("first_name") + " " + obj.getString("last_name")
                findViewById<TextView>(R.id.bio).text = obj.getString("email")

                // Load saved bitmap
                findViewById<CircleImageView>(R.id.profile_pic)
                    .setImageBitmap(SessionManager.getProfileBitmap())
            },
            {
                Toast.makeText(this, "Server Error: ${it.message}", Toast.LENGTH_LONG).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    // -------------------------
    // Load Following Count
    // -------------------------
    private fun loadFollowingCount(userId: String) {
        val url = "http://192.168.10.9/smdass3/get_following_count.php?user_id=$userId"

        val req = StringRequest(Request.Method.GET, url,
            { response ->
                val obj = JSONObject(response)
                findViewById<TextView>(R.id.followingcount).text = obj.getString("total")
            },
            {}
        )

        Volley.newRequestQueue(this).add(req)
    }
}
