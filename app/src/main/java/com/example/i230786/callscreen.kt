package com.example.i230786

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import io.agora.rtc2.*

class callscreen : AppCompatActivity() {

    companion object {
        private const val APP_ID = "c507de3ede9447cdb17d24eee85a55e9"
        private const val TOKEN =
            "007eJxTYDi2u6rspUXC4jvi+bbKCnoO268G/RFO2y+0N815a2egYJMCQ7KpgXlKqnFqSqqliYl5ckqSoXmKkUlqaqqFaaKpaaplpbp8ZkMgI8MW/jwWRgYIBPGZGYJ9XRgYAORrHR8="
        private const val CHANNEL_NAME = "SMD"
        private const val REQUEST_CODE_PERMISSIONS = 1001
    }

    private var rtcEngine: RtcEngine? = null
    private lateinit var callerDp: ImageView
    private lateinit var callerName: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_callscreen)

        callerDp = findViewById(R.id.dp)
        callerName = findViewById(R.id.callerName)

        val hangup = findViewById<ImageButton>(R.id.hangupbtn)
        hangup.setOnClickListener { endCall() }

        // Get caller name passed from intent (no Firebase)
        val nameFromIntent = intent.getStringExtra("callerName")
        callerName.text = nameFromIntent ?: "Caller"

        // Set default DP
        callerDp.setImageResource(R.drawable.mypfp)

        // Request microphone permission
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.RECORD_AUDIO),
            REQUEST_CODE_PERMISSIONS
        )
    }

    private fun initializeAgoraEngine() {
        try {
            rtcEngine = RtcEngine.create(baseContext, APP_ID, object : IRtcEngineEventHandler() {
                override fun onJoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
                    runOnUiThread {
                        Toast.makeText(applicationContext, "Joined channel: $channel", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onUserJoined(uid: Int, elapsed: Int) {
                    runOnUiThread {
                        Toast.makeText(applicationContext, "User joined: $uid", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onUserOffline(uid: Int, reason: Int) {
                    runOnUiThread {
                        Toast.makeText(applicationContext, "User left: $uid", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onError(err: Int) {
                    runOnUiThread {
                        Toast.makeText(applicationContext, "Agora error: $err", Toast.LENGTH_SHORT).show()
                    }
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Agora init failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun startVoiceCall() {
        initializeAgoraEngine()
        rtcEngine?.disableVideo()

        val options = ChannelMediaOptions()
        options.clientRoleType = Constants.CLIENT_ROLE_BROADCASTER
        options.channelProfile = Constants.CHANNEL_PROFILE_COMMUNICATION

        rtcEngine?.joinChannel(TOKEN, CHANNEL_NAME, 0, options)
    }

    private fun endCall() {
        rtcEngine?.leaveChannel()
        RtcEngine.destroy()
        rtcEngine = null
        finish()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startVoiceCall()
            } else {
                Toast.makeText(this, "Microphone permission is required", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        endCall()
    }
}
