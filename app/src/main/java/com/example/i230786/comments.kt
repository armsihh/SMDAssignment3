package com.example.i230786

import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject

class comments : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: CommentsAdapter
    private val list = ArrayList<Comment>()

    private lateinit var commentInput: EditText
    private lateinit var postBtn: TextView

    private var postId = -1

    companion object {
        const val TAG = "COMMENTS_DEBUG"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_comments)

        SessionManager.init(this)

        // Find the profile ImageView
        val profile = findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.profileImage)
        var back = findViewById<ImageView>(R.id.backBtn)

        back.setOnClickListener { finish() }


        // Load current user's profile pic from SessionManager
        val profileBase64 = SessionManager.getProfilePic()
        if (!profileBase64.isNullOrEmpty()) {
            val bytes = android.util.Base64.decode(profileBase64, android.util.Base64.DEFAULT)
            val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            profile.setImageBitmap(bitmap)
        } else {
            // Optional: set a default image if profile pic is empty
            profile.setImageResource(R.drawable.mypfp)
        }

        postId = intent.getIntExtra("postId",-1)
        Log.d(TAG, "Loaded postId: $postId")

        recycler = findViewById(R.id.commentsRecycler)
        commentInput = findViewById(R.id.commentInput)
        postBtn = findViewById(R.id.postBtn)

        recycler.layoutManager = LinearLayoutManager(this)
        adapter = CommentsAdapter(list)
        recycler.adapter = adapter

        loadComments()

        postBtn.setOnClickListener { addComment() }
    }


    // -------------------------------------------------------------------
    // LOAD COMMENTS (GET request)
    // -------------------------------------------------------------------
    private fun loadComments() {
        val url = "http://192.168.10.9/smdass3/get_comments.php?post_id=$postId"
        Log.d(TAG, "Fetching comments from: $url")

        val request = StringRequest(
            Request.Method.GET, url,
            { response ->
                Log.d(TAG, "GET response: $response")
                try {
                    val arr = JSONArray(response)
                    list.clear()

                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        list.add(
                            Comment(
                                o.getInt("id"),
                                o.getInt("post_id"),
                                o.getInt("user_id"),
                                o.getString("username"),
                                o.getString("profile_pic"),
                                o.getString("comment_text"),
                                o.getString("created_at")
                            )
                        )
                    }

                    adapter.notifyDataSetChanged()
                    Log.d(TAG, "Loaded ${list.size} comments")

                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Error loading comments", Toast.LENGTH_SHORT).show()
                    Log.e(TAG, "JSON parsing error", e)
                }
            },
            { error ->
                error.printStackTrace()
                Toast.makeText(this, "Request failed", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "Volley GET error: ${error.message}")
            }
        )

        Volley.newRequestQueue(this).add(request)
    }

    // -------------------------------------------------------------------
    // ADD COMMENT (POST request)
    // -------------------------------------------------------------------
    private fun addComment() {
        val text = commentInput.text.toString().trim()
        if (text.isEmpty()) {
            Toast.makeText(this, "Enter a comment", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "http://192.168.10.9/smdass3/add_comment.php"
        Log.d(TAG, "Posting comment to: $url")
        Log.d(TAG, "Comment text: $text")

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                Log.d(TAG, "POST raw: $response")

                try {
                    val json = JSONObject(response)

                    if (json.optBoolean("success")) {
                        commentInput.setText("")
                        loadComments()
                    } else {
                        val msg = json.optString("message", "Unknown error")
                        val code = json.optInt("error_code", -1)
                        Toast.makeText(this, "Failed ($code): $msg", Toast.LENGTH_SHORT).show()
                        Log.e(TAG, "Insert failed ($code): $msg")
                    }

                } catch (e: Exception) {
                    Log.e(TAG, "JSON parsing failed: $response", e)
                }
            }
            ,
            { error ->
                Toast.makeText(this, "Failed to post comment", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "Volley POST error: ${error.message}")
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return mutableMapOf(
                    "post_id" to postId.toString(),
                    "user_id" to SessionManager.getUserId().toString(),
                    "username" to SessionManager.getUsername()!!,
                    "profile_pic" to SessionManager.getProfilePic(),
                    "comment_text" to text
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}
