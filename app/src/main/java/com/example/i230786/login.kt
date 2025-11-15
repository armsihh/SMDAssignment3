package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class login : AppCompatActivity() {

    private val API_LOGIN = "http://192.168.10.9/smdass3/login.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        SessionManager.init(this)

        val emailField = findViewById<EditText>(R.id.usernamefield)  // Email field
        val passwordField = findViewById<EditText>(R.id.passwordfield)
        val loginBtn = findViewById<ImageButton>(R.id.loginbtn)
        val signupTxt = findViewById<TextView>(R.id.signupbtn)

        signupTxt.setOnClickListener {
            startActivity(Intent(this, signup::class.java))
        }

        loginBtn.setOnClickListener {
            val email = emailField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter email & password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginUser(email, password)
        }
    }

    private fun loginUser(email: String, password: String) {

        Thread {
            try {
                val url = URL(API_LOGIN)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true

                val postData = "email=$email&password=$password"
                conn.outputStream.write(postData.toByteArray())

                val response = conn.inputStream.bufferedReader().readText()
                val json = JSONObject(response)

                runOnUiThread {

                    if (json.getBoolean("status")) {

                        val userObj = json.getJSONObject("user")

                        val userId = userObj.getInt("id")

                        // Save user ID in SharedPreferences (separate)
                        val prefs = getSharedPreferences("USER_DATA", MODE_PRIVATE)
                        prefs.edit().putString("user_id", userId.toString()).apply()

                        // Also save in SessionManager
                        SessionManager.saveUser(
                            userId,
                            userObj.getString("username"),
                            userObj.getInt("first_time"),
                            userObj.getString("profile_pic")
                        )

                        Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()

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

    override fun onStart() {
        super.onStart()
        if (SessionManager.isLoggedIn()) {
            startActivity(Intent(this, home::class.java))
            finish()
        }
    }
}
