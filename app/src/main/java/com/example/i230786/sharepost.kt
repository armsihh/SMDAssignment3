package com.example.i230786

import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class sharepost : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private val userList = ArrayList<UserForShare>()
    private lateinit var adapter: SharePostsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sharepost)

        val postId = intent.getStringExtra("postId")
        var back = findViewById<ImageButton>(R.id.backBtn)

        back.setOnClickListener { finish() }


        recycler = findViewById(R.id.recyclerViewUsers)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = SharePostsAdapter(userList) { user ->
            Toast.makeText(this, "Sharing post $postId with ${user.username}", Toast.LENGTH_SHORT).show()
            // call API to share post with this user
        }
        recycler.adapter = adapter

        loadUsers()
    }

    private fun loadUsers() {
        val currentUserId = SessionManager.getUserId().toString()
        val url = "http://192.168.1.3/smdass3/get_all_users.php"

        val request = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val arr = JSONArray(response)
                    userList.clear()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val userId = obj.optString("id")
                        if (userId != currentUserId) {
                            userList.add(
                                UserForShare(
                                    id = userId,
                                    username = obj.optString("username"),
                                    profilePic = obj.optString("profile_pic") // make sure API returns base64
                                )
                            )
                        }
                    }
                    adapter.notifyDataSetChanged()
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
