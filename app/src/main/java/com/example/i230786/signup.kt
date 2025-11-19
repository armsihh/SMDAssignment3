package com.example.i230786

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

class signup : AppCompatActivity() {

    private val API_SIGNUP = "http://192.168.18.20/smdass3/signup.php"
    private lateinit var dp: de.hdodenhof.circleimageview.CircleImageView
    private var encodedImage: String = ""
    companion object { private const val PICK_IMAGE = 1001 }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        val usernameField = findViewById<EditText>(R.id.usernamefield)
        val fnameField = findViewById<EditText>(R.id.fnamefield)
        val lnameField = findViewById<EditText>(R.id.lnamefield)
        val emailField = findViewById<EditText>(R.id.emailfield)
        val passwordField = findViewById<EditText>(R.id.pwfield)
        val signupBtn = findViewById<ImageButton>(R.id.signupbtn)
        val cameraBtn = findViewById<ImageButton>(R.id.camera)
        dp = findViewById(R.id.dp)

        cameraBtn.setOnClickListener { pickImage() }

        signupBtn.setOnClickListener {
            val username = usernameField.text.toString()
            val fname = fnameField.text.toString()
            val lname = lnameField.text.toString()
            val email = emailField.text.toString()
            val password = passwordField.text.toString()

            if (username.isEmpty() || fname.isEmpty() || lname.isEmpty() ||
                email.isEmpty() || password.isEmpty() || encodedImage.isEmpty()
            ) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            signupUser(username, fname, lname, email, password, encodedImage)
        }
    }

    private fun signupUser(username: String, fname: String, lname: String, email: String, password: String, image: String) {
        Thread {
            try {
                val url = URL(API_SIGNUP)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                val safeImage = Uri.encode(image)
                val postData = "username=$username&first_name=$fname&last_name=$lname&email=$email&password=$password&profile_pic=$safeImage"
                conn.outputStream.write(postData.toByteArray())

                val response = conn.inputStream.bufferedReader().readText()
                val json = JSONObject(response)

                runOnUiThread {
                    if (json.getBoolean("status")) {
                        val userId = json.getInt("id") // make sure signup.php returns new user id
                        SessionManager.saveUser(userId, username, 1, image)

                        // set online
                        Thread {
                            try {
                                val onlineUrl = URL("http://192.168.18.20/smdass3/go_online.php")
                                val onlineConn = onlineUrl.openConnection() as HttpURLConnection
                                onlineConn.requestMethod = "POST"
                                onlineConn.doOutput = true
                                onlineConn.outputStream.write("id=$userId".toByteArray())
                                onlineConn.inputStream.bufferedReader().readText()
                            } catch (_: Exception) {}
                        }.start()

                        Toast.makeText(this, "Account created", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, home::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun pickImage() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK && data != null) {
            val uri = data.data
            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
            dp.setImageBitmap(bitmap)
            encodedImage = encode(bitmap)
        }
    }

    private fun encode(bitmap: Bitmap): String {
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 75, baos)
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }
}
