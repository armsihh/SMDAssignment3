package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class inbox : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private val userList = ArrayList<UserForInbox>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_inbox)

        val backBtn = findViewById<ImageButton>(R.id.backbtn)
        val camBtn = findViewById<ImageButton>(R.id.camerabtn)

        recycler = findViewById(R.id.recyclerView)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = InboxAdapter(userList) { user ->
            val intent = Intent(this, chat::class.java)
            intent.putExtra("user_id", user.id)
            intent.putExtra("username", user.username)
            startActivity(intent)
        }

        backBtn.setOnClickListener { finish() }
        camBtn.setOnClickListener {
            startActivity(Intent(this, storycamera::class.java))
        }

        loadUsers()
    }

    private fun loadUsers() {
        val currentUserId = SessionManager.getUserId().toString()
        val url = "http://192.168.1.3/smdass3/get_all_users.php"

        val request = StringRequest(
            com.android.volley.Request.Method.GET, url,
            { response ->
                try {
                    val arr = JSONArray(response)
                    userList.clear()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val userId = obj.optString("id")
                        if (userId != currentUserId) { // skip current user
                            userList.add(
                                UserForInbox(
                                    id = userId,
                                    username = obj.optString("username"),
                                    profilePic = obj.optString("profile_pic"),
                                    onlineStatus = obj.optInt("online_status", 0)
                                )
                            )
                        }
                    }
                    recycler.adapter?.notifyDataSetChanged()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Error parsing users", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                error.printStackTrace()
                Toast.makeText(this, "Error loading users", Toast.LENGTH_SHORT).show()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }

}
