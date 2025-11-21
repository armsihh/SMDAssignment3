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
        val phoneField = findViewById<EditText>(R.id.phonefield)
        val genderField = findViewById<EditText>(R.id.genderfield)
        val websiteField = findViewById<EditText>(R.id.websitefield)
        val bioField = findViewById<EditText>(R.id.biofield)

        val userId = SessionManager.getUserId()
        Log.d(TAG, "Fetching data for user id: $userId")

        fetchUserData(userId, fnameField, lnameField, usernameField, emailField,
            phoneField, genderField, websiteField, bioField, pfpView
        )

        changePfpBtn.setOnClickListener {
            val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            galleryIntent.type = "image/*"
            startActivityForResult(galleryIntent, PICK_IMAGE)
        }

        backBtn.setOnClickListener { finish() }

        doneBtn.setOnClickListener {
            Log.d(TAG, "Updating core and additional info...")

            // Update core info
            updateCoreProfile(
                userId = userId,
                firstName = fnameField.text.toString(),
                lastName = lnameField.text.toString(),
                username = usernameField.text.toString(),
                email = emailField.text.toString(),
                profileBitmap = profileBitmap
            )

            // Update optional info
            updateUserInfo(
                userId = userId,
                phone = phoneField.text.toString(),
                gender = genderField.text.toString(),
                website = websiteField.text.toString(),
                bio = bioField.text.toString()
            )
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                val inputStream = contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                bitmap?.let {
                    profileBitmap = it
// Use the existing reference instead of findViewById
                    val pfpView = findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.pfp)
                    pfpView.setImageBitmap(it)
                    Log.d(TAG, "Profile picture updated from gallery")
                }
            }
        }
    }

    private fun fetchUserData(
        userId: Int,
        fnameField: EditText,
        lnameField: EditText,
        usernameField: EditText,
        emailField: EditText,
        phoneField: EditText,
        genderField: EditText,
        websiteField: EditText,
        bioField: EditText,
        pfpView: CircleImageView
    ) {
        val url = "http://192.168.10.9/smdass3/get_user_full.php?id=$userId"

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

                        phoneField.setText(obj.optString("phone"))
                        genderField.setText(obj.optString("gender"))
                        websiteField.setText(obj.optString("website"))
                        bioField.setText(obj.optString("bio"))

                        val profileBase64 = obj.optString("profile_pic")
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
            { error -> Log.e(TAG, "Volley error", error) }
        )

        Volley.newRequestQueue(this).add(request)
    }

    private fun updateCoreProfile(
        userId: Int,
        firstName: String,
        lastName: String,
        username: String,
        email: String,
        profileBitmap: Bitmap?
    ) {
        val url = "http://192.168.10.9/smdass3/update_core.php"
        val profileBase64 = profileBitmap?.let {
            val baos = ByteArrayOutputStream()
            it.compress(Bitmap.CompressFormat.JPEG, 80, baos)
            Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT)
        }

        val request = object : StringRequest(Request.Method.POST, url,
            { response -> Log.d(TAG, "Core update response: $response") },
            { error -> Log.e(TAG, "Volley error core", error) }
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

    private fun updateUserInfo(
        userId: Int,
        phone: String,
        gender: String,
        website: String,
        bio: String
    ) {
        val url = "http://192.168.10.9/smdass3/update_info.php"

        val request = object : StringRequest(Request.Method.POST, url,
            { response ->
                Log.d(TAG, "Info update response: $response")
                finish() // Finish activity after info update
            },
            { error -> Log.e(TAG, "Volley error info", error) }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val map = HashMap<String, String>()
                map["user_id"] = userId.toString()
                map["phone"] = phone
                map["gender"] = gender
                map["website"] = website
                map["bio"] = bio
                return map
            }
        }
        Volley.newRequestQueue(this).add(request)
    }
}
