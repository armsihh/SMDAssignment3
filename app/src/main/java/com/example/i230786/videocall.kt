package com.example.i230786

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.SurfaceView
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.video.VideoCanvas

class videocall : AppCompatActivity() {

    companion object {

        //from agora api
        private const val APP_ID = "c507de3ede9447cdb17d24eee85a55e9"
        private const val TOKEN = "007eJxTYDi2u6rspUXC4jvi+bbKCnoO268G/RFO2y+0N815a2egYJMCQ7KpgXlKqnFqSqqliYl5ckqSoXmKkUlqaqqFaaKpaaplpbp8ZkMgI8MW/jwWRgYIBPGZGYJ9XRgYAORrHR8="
        private const val CHANNEL_NAME = "SMD"
        private const val REQUEST_CODE_PERMISSIONS = 1002
    }

    private var rtcEngine: RtcEngine? = null
    private var localContainer: FrameLayout? = null
    private var remoteContainer: FrameLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_videocall)

        localContainer = findViewById(R.id.local_video_container)
        remoteContainer = findViewById(R.id.remote_video_container)

        val hangup = findViewById<ImageButton>(R.id.hangupbtn)
        hangup.setOnClickListener { endCall() }

        val permissions = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )
        ActivityCompat.requestPermissions(this, permissions, REQUEST_CODE_PERMISSIONS)
    }


    //init agora
    private fun initializeAgoraEngine() {
        try {
            rtcEngine = RtcEngine.create(baseContext, APP_ID, object : IRtcEngineEventHandler() {
                override fun onUserJoined(uid: Int, elapsed: Int) {
                    runOnUiThread { setupRemoteVideo(uid) }
                }

                override fun onUserOffline(uid: Int, reason: Int) {
                    runOnUiThread { remoteContainer?.removeAllViews() }
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startVideoCall() {
        initializeAgoraEngine()
        rtcEngine?.enableVideo()

        val localView = SurfaceView(this)
        localContainer?.addView(localView)
        rtcEngine?.setupLocalVideo(VideoCanvas(localView, VideoCanvas.RENDER_MODE_HIDDEN, 0))

        val options = ChannelMediaOptions()
        options.clientRoleType = Constants.CLIENT_ROLE_BROADCASTER
        rtcEngine?.joinChannel(TOKEN, CHANNEL_NAME, 0, options)
    }

    private fun setupRemoteVideo(uid: Int) {
        val remoteView = SurfaceView(this)
        remoteContainer?.addView(remoteView)
        rtcEngine?.setupRemoteVideo(VideoCanvas(remoteView, VideoCanvas.RENDER_MODE_HIDDEN, uid))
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
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                startVideoCall()
            }
            else {
                Toast.makeText(this, "Camera and microphone permissions are required", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        endCall()
    }
}