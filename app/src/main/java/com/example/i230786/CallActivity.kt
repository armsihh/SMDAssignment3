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


class CallActivity : AppCompatActivity() {

    companion object {
        const val APP_ID = "c507de3ede9447cdb17d24eee85a55e9"
        const val REQUEST_CODE_PERMISSIONS = 1010
    }

    private var rtcEngine: RtcEngine? = null
    private var token: String = ""
    private var channelName: String = ""
    private var localUid: Int = 0
    private var isVideoCall: Boolean = false

    private var localContainer: FrameLayout? = null
    private var remoteContainer: FrameLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_call)

        channelName = intent.getStringExtra("channelName") ?: "defaultChannel"
        token = intent.getStringExtra("token") ?: ""
        localUid = intent.getIntExtra("uid", 0)
        isVideoCall = intent.getBooleanExtra("isVideoCall", false)

        localContainer = findViewById(R.id.local_video_container)
        remoteContainer = findViewById(R.id.remote_video_container)

        findViewById<ImageButton>(R.id.hangupbtn).setOnClickListener { endCall() }

        //get permissions
        val permissions = if (isVideoCall) {
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        } else {
            arrayOf(Manifest.permission.RECORD_AUDIO)
        }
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

                override fun onError(err: Int) {
                    runOnUiThread {
                        Toast.makeText(applicationContext, "Agora error: $err", Toast.LENGTH_SHORT).show()
                    }
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startCall() {
        initializeAgoraEngine()

        val options = ChannelMediaOptions()
        options.clientRoleType = Constants.CLIENT_ROLE_BROADCASTER

        if (isVideoCall) {
            rtcEngine?.enableVideo()
            setupLocalVideo()
        } else {
            rtcEngine?.disableVideo()
        }

        rtcEngine?.joinChannel(token, channelName, localUid, options)
    }

    private fun setupLocalVideo() {
        val localView = SurfaceView(this)
        localContainer?.addView(localView)
        rtcEngine?.setupLocalVideo(VideoCanvas(localView, VideoCanvas.RENDER_MODE_HIDDEN, localUid))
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

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                startCall()
            } else {
                Toast.makeText(this, "Permissions are required to start the call", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        endCall()
    }
}