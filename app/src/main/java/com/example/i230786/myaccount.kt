package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.*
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
        optionsBtn.setOnClickListener {
            val intent = Intent(this, logout::class.java)
            startActivity(intent)
        }

        var editprofilebtn = findViewById<ImageButton>(R.id.editprofilebtn)

        editprofilebtn.setOnClickListener {
            val intent = Intent(this, editprofile::class.java)
            startActivity(intent)
        }


        var homebtn = findViewById<ImageButton>(R.id.homebtn)
        homebtn.setOnClickListener {
            val intent = Intent(this, home::class.java)
            startActivity(intent)
            finish()
        }

        var notifbtn = findViewById<ImageButton>(R.id.notifbtn)
        notifbtn.setOnClickListener {
            val intent = Intent(this, followingnotif::class.java)
            startActivity(intent)
        }

        var createpostbtn = findViewById<ImageButton>(R.id.newpostbtn)
        createpostbtn.setOnClickListener {
            val intent = Intent(this, createpost::class.java)
            startActivity(intent)
        }

        var searchbtn = findViewById<ImageButton>(R.id.searchbtn)
        searchbtn.setOnClickListener {
            val intent = Intent(this, explore::class.java)
            startActivity(intent)
        }

        val myaccountpg = findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.myaccbtn)
        val profileBitmap = SessionManager.getProfileBitmap()
        if (profileBitmap != null) {
            myaccountpg.setImageBitmap(profileBitmap)
        } else {
            // Fallback to default drawable
            myaccountpg.setImageResource(R.drawable.mypfp)
        }

        val userId = SessionManager.getUserId()
        if (userId != -1) {
            loadUserData(userId.toString())
            loadUserPosts(userId.toString())
            loadFollowingCount(userId.toString())
            loadFollowerCount(userId.toString())

        } else {
            Toast.makeText(this, "No User ID found!", Toast.LENGTH_LONG).show()
        }

        val recyclerView = findViewById<RecyclerView>(R.id.posts)
        postList = ArrayList()
        adapter = UserPostAdapter(postList)
        recyclerView.layoutManager = GridLayoutManager(this, 3)
        recyclerView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadUserData(SessionManager.getUserId().toString())
    }

    private fun loadUserData(userId: String) {
        val url = "http://192.168.10.9/smdass3/get_user_full.php?id=$userId"

        val request = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val obj = JSONObject(response)

                    // set username and name
                    findViewById<TextView>(R.id.username).text = obj.optString("username")
                    findViewById<TextView>(R.id.name).text =
                        obj.optString("first_name") + " " + obj.optString("last_name")

                    // set bio (from users_info)
                    findViewById<TextView>(R.id.bio).text = obj.optString("bio")

                    // set profile pic if available
                    val profileBase64 = obj.optString("profile_pic")
                    if (profileBase64.isNotEmpty()) {
                        val bytes = android.util.Base64.decode(profileBase64, android.util.Base64.DEFAULT)
                        val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        findViewById<CircleImageView>(R.id.profile_pic).setImageBitmap(bitmap)
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show()
                }
            },
            {
                Toast.makeText(this, "Server Error: ${it.message}", Toast.LENGTH_LONG).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }


    private fun loadUserPosts(userId: String) {
        val url = "http://192.168.10.9/smdass3/get_user_posts.php?user_id=$userId"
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

    private fun loadFollowerCount(userId: String) {
        val url = "http://192.168.10.9/smdass3/get_follow_counts.php?user_id=$userId"

        val req = StringRequest(Request.Method.GET, url,
            { response ->
                val obj = JSONObject(response)
                findViewById<TextView>(R.id.followercount).text = obj.getString("total")
            },
            {}
        )
        Volley.newRequestQueue(this).add(req)
    }


}
