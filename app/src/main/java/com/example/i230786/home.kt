package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class home : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private val list = ArrayList<PostWithDetails>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        val explorepg = findViewById<ImageButton>(R.id.searchbtn)
        val newpostpg = findViewById<ImageButton>(R.id.newpostbtn)
        val notifpg = findViewById<ImageButton>(R.id.notifbtn)
        val myaccountpg = findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.myaccbtn)
        val dmpg = findViewById<ImageButton>(R.id.dmbtn)
        val camerapg = findViewById<ImageButton>(R.id.camerabtn)


        explorepg.setOnClickListener { startActivity(Intent(this, explore::class.java)) }
        newpostpg.setOnClickListener { startActivity(Intent(this, createpost::class.java)) }
        notifpg.setOnClickListener { startActivity(Intent(this, followingnotif::class.java)) }
        myaccountpg.setOnClickListener { startActivity(Intent(this, myaccount::class.java)) }
        dmpg.setOnClickListener { startActivity(Intent(this, inbox::class.java)) }

        camerapg.setOnClickListener {
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            if (cameraIntent.resolveActivity(packageManager) != null) {
                startActivityForResult(cameraIntent, 1002)
            } else {
                Toast.makeText(this, "Camera not available", Toast.LENGTH_SHORT).show()
            }
        }

        recycler = findViewById(R.id.postsRecyclerView)
        recycler.layoutManager = LinearLayoutManager(this)

        fetchPosts()
    }

    override fun onResume() {
        super.onResume()
        fetchPosts()
    }

    private fun fetchPosts() {
        val url = "http://192.168.1.3/smdass3/get_posts.php"
        val userId = SessionManager.getUserId().toString()
        Log.d("HOME_DEBUG", "Fetching posts for user: $userId")

        val request = object : StringRequest(
            Method.POST, url,
            { response ->
                Log.d("HOME_DEBUG", "Server response: $response")
                if (response.isNullOrEmpty() || response == "null") {
                    Log.d("HOME_DEBUG", "Response empty or null")
                    showEmptyList()
                } else {
                    try {
                        val arr = JSONArray(response)
                        Log.d("HOME_DEBUG", "JSONArray length: ${arr.length()}")
                        if (arr.length() == 0) {
                            showEmptyList()
                        } else {
                            list.clear()
                            for (i in 0 until arr.length()) {
                                val obj = arr.getJSONObject(i)
                                list.add(
                                    PostWithDetails(
                                        id = obj.optString("id", ""),
                                        username = obj.optString("username", ""),
                                        profilePic = obj.optString("profile_pic", ""),
                                        caption = obj.optString("caption", ""),
                                        image = obj.optString("image", ""),
                                        likeCount = obj.optInt("likeCount", 0),
                                        userLiked = obj.optInt("userLiked", 0) == 1,
                                        timestamp = obj.optString("created_at", "")
                                    )
                                )
                            }
                            recycler.adapter = PostWithDetailsAdapter(list) { post ->
                                toggleLike(post)
                            }
                            Log.d("HOME_DEBUG", "Adapter set with ${list.size} posts")
                        }
                    } catch (e: Exception) {
                        Log.e("HOME_DEBUG", "JSON parsing error", e)
                        showEmptyList()
                    }
                }
            },
            { error ->
                Log.e("HOME_DEBUG", "Volley error", error)
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams() = hashMapOf("user_id" to userId)
        }

        Volley.newRequestQueue(this).add(request)
    }


    private fun toggleLike(post: PostWithDetails) {
        val url = "http://192.168.1.3/smdass3/toggle_like.php"
        val userId = SessionManager.getUserId().toString()
        Log.d("HOME_DEBUG", "Toggling like for post ${post.id} by user $userId")

        val request = object : StringRequest(
            Method.POST, url,
            { response ->
                Log.d("HOME_DEBUG", "Toggle response: $response")
                if (response == "liked") {
                    post.userLiked = true
                    post.likeCount += 1
                } else {
                    post.userLiked = false
                    post.likeCount -= 1
                }
                recycler.adapter?.notifyDataSetChanged()
            },
            { error ->
                Log.e("HOME_DEBUG", "Toggle like error", error)
                Toast.makeText(this, error.message ?: "like error", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams() = hashMapOf(
                "user_id" to userId,
                "post_id" to post.id
            )
        }

        Volley.newRequestQueue(this).add(request)
    }



    private fun showEmptyList() {
        list.clear()
        recycler.adapter = PostWithDetailsAdapter(list) {}
        Toast.makeText(this, "no posts available", Toast.LENGTH_SHORT).show()
    }
}
