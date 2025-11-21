package com.example.i230786

import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject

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
            fetchPostDetailsAndShare(postId!!, user.id)
        }

        recycler.adapter = adapter

        loadUsers()
    }

    private fun generateChatId(a: Int, b: String): Int {
        return (a.toString() + b).hashCode()
    }


    private fun fetchPostDetailsAndShare(postId: String, receiverId: String) {

        val url = "http://192.168.10.9/smdass3/get_single_post.php?post_id=$postId"

        val request = StringRequest(
            Request.Method.GET, url,
            { response ->
                try {
                    val obj = JSONObject(response)

                    val postImage = obj.getString("image")        // Base64
                    val postCaption = obj.getString("caption")
                    val postUsername = obj.getString("username")
                    val postPfp = obj.getString("profile_pic")     // Base64

                    sendPostToChat(
                        receiverId,
                        postId,
                        postImage,
                        postCaption,
                        postUsername,
                        postPfp
                    )

                } catch (e: Exception) {
                    Toast.makeText(this, "Error parsing post!", Toast.LENGTH_SHORT).show()
                }
            },
            {
                Toast.makeText(this, "Failed to load post!", Toast.LENGTH_SHORT).show()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }

    private fun sendPostToChat(
        receiverId: String,
        postId: String,
        postImage: String,
        postCaption: String,
        postUsername: String,
        postPfp: String
    ) {

        val url = "http://192.168.10.9/smdass3/send_message.php"

        val req = object : StringRequest(
            Method.POST, url,
            { response ->
                Log.d("POST_SHARE", "Server response: $response")
                Toast.makeText(this, "Server says: $response", Toast.LENGTH_LONG).show()
                finish()
            },
            {
                Toast.makeText(this, "Volley error: ${it.message}", Toast.LENGTH_SHORT).show()
                Log.e("POST_SHARE", "Volley error: ${it}")
            }
        )
        {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "chat_id" to generateChatId(SessionManager.getUserId(), receiverId).toString(),
                    "sender_id" to SessionManager.getUserId().toString(),
                    "type" to "post",

                    "post_id" to postId,
                    "postImage" to postImage,
                    "postCaption" to postCaption,
                    "postusername" to postUsername,
                    "postpfp" to postPfp
                )
            }
        }

        Volley.newRequestQueue(this).add(req)
    }


    private fun loadUsers() {
        val currentUserId = SessionManager.getUserId().toString()
        val url = "http://192.168.10.9/smdass3/get_all_users.php"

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
