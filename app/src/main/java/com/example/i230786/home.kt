package com.example.i230786

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Base64
import android.provider.MediaStore
import android.util.Log
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import de.hdodenhof.circleimageview.CircleImageView
import org.json.JSONObject
import java.io.ByteArrayOutputStream

class home : AppCompatActivity() {

    private val CAMERA_PERMISSION_CODE = 100
    private val IMAGE_CAPTURE_CODE = 101
    private val STORY_RESULT_CODE = 200

    private lateinit var storyRV: RecyclerView
    private lateinit var storyList: ArrayList<Story>
    private lateinit var storyAdapter: StoryAdapter

    // -------------------------------------------------------
    // THE LOGGED-IN USER VALUES (From SessionManager)
    // -------------------------------------------------------
    private val USER_ID by lazy { SessionManager.getUserId().toString() }
    private val USERNAME by lazy { SessionManager.getUsername() ?: "User" }
    private val USER_PROFILE_PIC_BASE64 by lazy { SessionManager.getProfilePicBase64() ?: "" }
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

        // -------------------------------------------------------
        // STORY RECYCLER VIEW SETUP
        // -------------------------------------------------------
        storyRV = findViewById(R.id.storyRecyclerView)
        storyList = ArrayList()
        storyAdapter = StoryAdapter(this, storyList)

        storyRV.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        storyRV.adapter = storyAdapter

        loadStories()

        // -------------------------------------------------------
        // NAVIGATION BUTTONS
        // -------------------------------------------------------
        val explorepg = findViewById<ImageButton>(R.id.searchbtn)
        val newpostpg = findViewById<ImageButton>(R.id.newpostbtn)
        val notifpg = findViewById<ImageButton>(R.id.notifbtn)
        val myaccountpg = findViewById<CircleImageView>(R.id.myaccbtn)
        val dmpg = findViewById<ImageButton>(R.id.dmbtn)
        val camerapg = findViewById<ImageButton>(R.id.camerabtn)

        explorepg.setOnClickListener { startActivity(Intent(this, explore::class.java)) }
        newpostpg.setOnClickListener { startActivity(Intent(this, createpost::class.java)) }
        notifpg.setOnClickListener { startActivity(Intent(this, followingnotif::class.java)) }
        myaccountpg.setOnClickListener { startActivity(Intent(this, myaccount::class.java)) }
        dmpg.setOnClickListener { startActivity(Intent(this, inbox::class.java)) }

        camerapg.setOnClickListener { checkCameraPermission() }
    }

    // -------------------------------------------------------
    // CAMERA PERMISSION HANDLING
    // -------------------------------------------------------
    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_CODE
            )
        } else {
            openCamera()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera()
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // -------------------------------------------------------
    // OPEN CAMERA
    // -------------------------------------------------------
    private fun openCamera() {
        val intent = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, IMAGE_CAPTURE_CODE)
    }

    // -------------------------------------------------------
    // LOAD STORIES (GET API)
    // -------------------------------------------------------
    private fun loadStories() {

        val url = "http://192.168.10.9/smdass3/get_stories.php"

        val request = StringRequest(
            Request.Method.GET, url,
            { response ->
                try {
                    val json = JSONObject(response)

                    if (!json.getBoolean("success")) {
                        Toast.makeText(this, "No stories found", Toast.LENGTH_SHORT).show()
                        return@StringRequest
                    }

                    val arr = json.getJSONArray("stories")
                    storyList.clear()

                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)

                        storyList.add(
                            Story(
                                userId = o.getString("user_id"),
                                username = o.getString("username"),
                                profilePicBase64 = o.getString("profile_pic_base64"),
                                storyBase64 = o.getString("story_base64"),
                                timestamp = o.getLong("timestamp"),
                                nodeKey = o.getString("story_id")
                            )
                        )
                    }

                    storyAdapter.notifyDataSetChanged()

                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Volley error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }

    // -------------------------------------------------------
    // UPLOAD STORY (POST API)
    // -------------------------------------------------------
    private fun uploadStory(base64Story: String) {

        val url = "http://192.168.10.9/smdass3/upload_story.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                Toast.makeText(this, "Story uploaded!", Toast.LENGTH_SHORT).show()
                loadStories()
            },
            { error ->
                Toast.makeText(this, "Upload failed: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "user_id" to USER_ID,
                    "username" to USERNAME,
                    "profile_pic_base64" to USER_PROFILE_PIC_BASE64,
                    "story_base64" to base64Story
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    // -------------------------------------------------------
    // HANDLE CAMERA + STORY EDITOR RESULT
    // -------------------------------------------------------
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == IMAGE_CAPTURE_CODE && resultCode == RESULT_OK) {

            val bmp = data?.extras?.get("data") as Bitmap
            val baos = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, 90, baos)

            val base64Image = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT)

            val i = Intent(this, editstory::class.java)
            i.putExtra("image", base64Image)
            startActivityForResult(i, STORY_RESULT_CODE)
        }

        if (requestCode == STORY_RESULT_CODE && resultCode == RESULT_OK) {
            val finalStory = data?.getStringExtra("finalStory")
            if (!finalStory.isNullOrEmpty()) uploadStory(finalStory)
        }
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
