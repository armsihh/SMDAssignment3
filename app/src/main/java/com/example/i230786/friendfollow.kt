package com.example.i230786

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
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

class friendfollow : AppCompatActivity() {

    private lateinit var friendPostList: ArrayList<Post>
    private lateinit var friendAdapter: UserPostAdapter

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


        val recyclerView = findViewById<RecyclerView>(R.id.friend_posts)
        friendPostList = ArrayList()
        friendAdapter = UserPostAdapter(friendPostList)
        recyclerView.layoutManager = GridLayoutManager(this, 3)
        recyclerView.adapter = friendAdapter

// Load all profile info
        loadUserData(userId)
        loadFollowerCount(userId)
        loadFollowingCount(userId)
        loadUserPosts(userId)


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
            "http://192.168.10.9/smdass3/follow_status.php?sender_id=$senderId&receiver_id=$receiverId"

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
        val url = "http://192.168.10.9/smdass3/send_request.php"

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
                        friendPostList.clear()

                        for (i in 0 until postsJson.length()) {
                            val item = postsJson.getJSONObject(i)
                            val post = Post(
                                id = item.getString("id"),
                                caption = item.getString("caption"),
                                image = item.getString("image"),
                                timestamp = item.getLong("timestamp")
                            )
                            friendPostList.add(post)
                        }

                        friendAdapter.notifyDataSetChanged()
                        findViewById<TextView>(R.id.postcount).text =
                            friendPostList.size.toString()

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