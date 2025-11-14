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

        val emailField = findViewById<EditText>(R.id.usernamefield)   // This is actually email
        val passwordField = findViewById<EditText>(R.id.passwordfield)
        val loginBtn = findViewById<ImageButton>(R.id.loginbtn)
        val signupTxt = findViewById<TextView>(R.id.signupbtn)

        signupTxt.setOnClickListener {
            startActivity(Intent(this, signup::class.java))
        }

        loginBtn.setOnClickListener {
            val email = emailField.text.toString()
            val password = passwordField.text.toString()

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

                // IMPORTANT: send "email=" (NOT username=)
                val postData = "email=$email&password=$password"
                conn.outputStream.write(postData.toByteArray())

                val response = conn.inputStream.bufferedReader().readText()
                val json = JSONObject(response)

                runOnUiThread {
                    if (json.getBoolean("status")) {

                        val userObj = json.getJSONObject("user")

                        SessionManager.saveUser(
                            userObj.getInt("id"),
                            userObj.getString("username"),
                            userObj.getInt("first_time"),
                            userObj.getString("profile_pic")
                        )

                        if (userObj.getInt("first_time") == 1) {
                            startActivity(Intent(this, home::class.java))
                        } else {
                            startActivity(Intent(this, home::class.java))
                        }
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
