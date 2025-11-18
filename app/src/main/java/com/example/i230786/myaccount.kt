package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import de.hdodenhof.circleimageview.CircleImageView
import org.json.JSONObject

class myaccount : AppCompatActivity() {

    private lateinit var postList: ArrayList<Post>
    private lateinit var adapter: UserPostAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_myaccount)
        val optionsBtn = findViewById<ImageButton>(R.id.options)

        // -------------------------
        // Load user ID from session
        // -------------------------
        val userId = SessionManager.getUserId()
        optionsBtn.setOnClickListener {
            val intent = Intent(this, logout::class.java)
            startActivity(intent)
        }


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
            loadUserPosts(userId.toString())
        } else {
            Toast.makeText(this, "No User ID found!", Toast.LENGTH_LONG).show()
        }

        val recyclerView = findViewById<RecyclerView>(R.id.posts)
        postList = ArrayList()
        adapter = UserPostAdapter(postList)
        recyclerView.layoutManager = GridLayoutManager(this, 3)
        recyclerView.adapter = adapter
    }

    // -------------------------
    // Load User Profile
    // -------------------------
    private fun loadUserData(userId: String) {
        val url = "http://192.168.1.3/smdass3/get_user.php?id=$userId"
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
                val profileBitmap = SessionManager.getProfileBitmap()
                if (profileBitmap != null) {
                    findViewById<CircleImageView>(R.id.profile_pic).setImageBitmap(profileBitmap)
                }
            },
            {
                Toast.makeText(this, "Server Error: ${it.message}", Toast.LENGTH_LONG).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    private fun loadUserPosts(userId: String) {
        val url = "http://192.168.1.3/smdass3/get_user_posts.php?user_id=$userId"
        val request = StringRequest(
            Request.Method.GET, url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("status") == "success") {
                        val postsJson = obj.getJSONArray("posts")
                        postList.clear()
                        for (i in 0 until postsJson.length()) {
                            val item = postsJson.getJSONObject(i)
                            val post = Post(
                                id = item.getString("id"),
                                caption = item.getString("caption"),
                                image = item.getString("image"),
                                timestamp = item.getLong("timestamp")
                            )
                            postList.add(post)
                        }
                        adapter.notifyDataSetChanged()
                        findViewById<TextView>(R.id.postcount).text = postList.size.toString()
                    } else {
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show()
                }
            },
            {
                Toast.makeText(this, "Network error: ${it.message}", Toast.LENGTH_SHORT).show()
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