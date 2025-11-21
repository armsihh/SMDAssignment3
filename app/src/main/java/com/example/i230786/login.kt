package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.messaging.FirebaseMessaging
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class login : AppCompatActivity() {

    private val API_LOGIN = "http://192.168.10.9/smdass3/login.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        SessionManager.init(this)

        val emailField = findViewById<EditText>(R.id.usernamefield)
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
            FirebaseMessaging.getInstance().token.addOnCompleteListener {
                val tok = it.result
                Toast.makeText(this, "TOKEN: $tok", Toast.LENGTH_LONG).show()
                Log.d("FCM_TEST", "TOKEN = $tok")
            }

        }
    }


    private fun loginUser(email: String, password: String) {
        Thread {
            try {
                val url = URL(API_LOGIN)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.outputStream.write("email=$email&password=$password".toByteArray())

                val response = conn.inputStream.bufferedReader().readText()
                val json = JSONObject(response)

                runOnUiThread {
                    if (json.getBoolean("status")) {
                        val userObj = json.getJSONObject("user")
                        val userId = userObj.getInt("id")

                        SessionManager.saveUser(
                            userId,
                            userObj.getString("username"),
                            userObj.getInt("first_time"),
                            userObj.getString("profile_pic")
                        )

                        // 🔥 SAVE FCM TOKEN TO SERVER AFTER LOGIN
                        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                            saveFcmTokenToServer(userId, token)
                        }


                        // set online
                        Thread {
                            try {
                                val onlineUrl = URL("http://192.168.10.9/smdass3/go_online.php")
                                val onlineConn = onlineUrl.openConnection() as HttpURLConnection
                                onlineConn.requestMethod = "POST"
                                onlineConn.doOutput = true
                                onlineConn.outputStream.write("id=$userId".toByteArray())
                                onlineConn.inputStream.bufferedReader().readText()
                            } catch (_: Exception) {}
                        }.start()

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

    private fun saveFcmTokenToServer(userId: Int, token: String) {
        val url = "http://192.168.10.9/smdass3/save_fcm_token.php"

        Thread {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.doOutput = true

                val data = "user_id=$userId&fcm_token=$token"
                connection.outputStream.write(data.toByteArray())

                val response = connection.inputStream.bufferedReader().readText()
                runOnUiThread {
                    Toast.makeText(this, "FCM Token Saved", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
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
