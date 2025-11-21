package com.example.i230786

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import de.hdodenhof.circleimageview.CircleImageView
import org.json.JSONObject
import java.io.ByteArrayOutputStream

class editprofile : AppCompatActivity() {

    private val PICK_IMAGE = 100
    private var profileBitmap: Bitmap? = null
    private val TAG = "EditProfile"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editprofile)

        val backBtn = findViewById<TextView>(R.id.backbtn)
        val doneBtn = findViewById<TextView>(R.id.donebtn)
        val changePfpBtn = findViewById<TextView>(R.id.changepfpbtn)
        val pfpView = findViewById<CircleImageView>(R.id.pfp)

        val fnameField = findViewById<EditText>(R.id.fnamefield)
        val lnameField = findViewById<EditText>(R.id.lnamefield)
        val usernameField = findViewById<EditText>(R.id.usernamefield)
        val emailField = findViewById<EditText>(R.id.emailfield)

        val userId = SessionManager.getUserId()
        Log.d(TAG, "Fetching data for user id: $userId")

        val url = "http://192.168.10.9/smdass3/get_user.php?id=$userId"

        val request = StringRequest(Request.Method.GET, url,
            { response ->
                Log.d(TAG, "Server response: $response")
                try {
                    val obj = JSONObject(response)
                    if (!obj.has("error")) {
                        fnameField.setText(obj.optString("first_name"))
                        lnameField.setText(obj.optString("last_name"))
                        usernameField.setText(obj.optString("username"))
                        emailField.setText(obj.optString("email"))

                        val profileBase64 = obj.optString("profile_pic")
                        Log.d(TAG, "Profile pic length: ${profileBase64.length}")

                        if (profileBase64.isNotEmpty()) {
                            val bytes = Base64.decode(profileBase64, Base64.DEFAULT)
                            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            pfpView.setImageBitmap(bitmap)
                            profileBitmap = bitmap
                        }
                    } else {
                        Log.e(TAG, "Error in response: ${obj.optString("error")}")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "JSON parse error", e)
                }
            },
            { error ->
                Log.e(TAG, "Volley error", error)
            }
        )

        Volley.newRequestQueue(this).add(request)

        changePfpBtn.setOnClickListener {
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(cameraIntent, PICK_IMAGE)
        }

        backBtn.setOnClickListener { finish() }

        doneBtn.setOnClickListener {
            Log.d(TAG, "Updating profile...")
            updateProfile(
                userId = userId,
                firstName = fnameField.text.toString(),
                lastName = lnameField.text.toString(),
                username = usernameField.text.toString(),
                email = emailField.text.toString(),
                profileBitmap = profileBitmap
            )
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            val bitmap = data?.extras?.get("data") as? Bitmap
            bitmap?.let {
                profileBitmap = it
                findViewById<CircleImageView>(R.id.pfp).setImageBitmap(it)
                Log.d(TAG, "Profile picture updated from camera")
            }
        }
    }

    private fun updateProfile(
        userId: Int,
        firstName: String,
        lastName: String,
        username: String,
        email: String,
        profileBitmap: Bitmap?
    ) {
        val url = "http://192.168.10.9/smdass3/update_profile.php"

        val profileBase64 = profileBitmap?.let {
            val baos = ByteArrayOutputStream()
            it.compress(Bitmap.CompressFormat.JPEG, 80, baos)
            Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT)
        }

        val request = object : StringRequest(Request.Method.POST, url,
            { response ->
                Log.d(TAG, "Update response: $response")
                try {
                    val obj = JSONObject(response)
                    if (obj.optBoolean("success")) {
                        SessionManager.saveUser(
                            id = userId,
                            username = username,
                            firstTime = SessionManager.getFirstTime(),
                            base64Pic = profileBase64 ?: SessionManager.getProfilePic()
                        )
                        finish()
                    } else {
                        Log.e(TAG, "Update failed: ${obj.optString("msg")}")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "JSON parse error on update", e)
                }
            },
            { error -> Log.e(TAG, "Volley error on update", error) }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val map = HashMap<String, String>()
                map["user_id"] = userId.toString()
                map["first_name"] = firstName
                map["last_name"] = lastName
                map["username"] = username
                map["email"] = email
                profileBase64?.let { map["profile_pic"] = it }
                return map
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}
