package com.example.i230786

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.database.ContentObserver
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import de.hdodenhof.circleimageview.CircleImageView
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody


class chat : AppCompatActivity() {

    private val BASE_URL = "http://192.168.1.3/smdass3/"
    private val FCM_WORKER_URL = "https://black-mountain-ff90.i230504.workers.dev/"
    private val client = OkHttpClient()



    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ChatAdapter
    private val messageList = ArrayList<Message>()
    private var lastScreenshotSentAt = 0L


    private lateinit var messageInput: EditText
    private lateinit var sendBtn: ImageButton
    private lateinit var galleryBtn: ImageButton

    private lateinit var editOverlay: View
    private lateinit var editingIndicator: View
    private lateinit var cancelEditBtn: ImageButton

    private var editMessage: Message? = null

    private var chatId = 0
    private var chatUserId = 0
    private var chatUsername = ""
    private var chatUserPfp = ""

    private val PICK_IMAGE = 11
    private val handler = Handler(Looper.getMainLooper())
    private val POLL_INTERVAL = 1500L
    private var lastTimestamp = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chat)

        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES),
            100
        )

        chatId = intent.getIntExtra("chatId", 0)
        chatUserId = intent.getStringExtra("chatUserId")?.toIntOrNull() ?: 0
        chatUsername = intent.getStringExtra("chatUsername") ?: ""
        chatUserPfp = intent.getStringExtra("chatUserPfp") ?: ""

        Log.d("CHAT", "chatId: $chatId, chatUserId: $chatUserId, chatUsername: $chatUsername")
        initUI()
        initAdapter()

        markOtherPersonMessagesSeen()

        fetchMessages()
    }

    override fun onResume() {
        super.onResume()
        handler.post(fetchRunnable)
        startScreenshotObserver()
        markOtherPersonMessagesSeen()
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(fetchRunnable)
        stopScreenshotObserver()
    }

    override fun onDestroy() {
        super.onDestroy()
        deleteSeenMessages()
    }


    // ------------------------------------------------------------------
    // UI INITIALIZATION
    // ------------------------------------------------------------------


    private fun sendMessageNotification(toToken: String, messageText: String, senderName: String) {
        Thread {
            try {
                val json = JSONObject().apply {
                    put("token", toToken)
                    put("title", senderName)
                    put("message", messageText)
                    put("type", "new_message")
                    put("senderName", senderName)
                }

                val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

                val request = okhttp3.Request.Builder()
                    .url(FCM_WORKER_URL)
                    .post(body)
                    .build()

                client.newCall(request).execute().use {
                    Log.d("NOTIF", "Message notification sent")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    private fun initUI() {
        val backBtn = findViewById<ImageButton>(R.id.backbtn)
        val dp = findViewById<CircleImageView>(R.id.dp)
        val name = findViewById<TextView>(R.id.username)
        val voiceCallBtn = findViewById<ImageButton>(R.id.voicecallbtn)
        val videoCallBtn = findViewById<ImageButton>(R.id.videocallbtn)

        name.text = chatUsername

        if (chatUserPfp.isNotEmpty()) {
            try {
                val bytes = Base64.decode(chatUserPfp, Base64.DEFAULT)
                dp.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
            } catch (_: Exception) {
                dp.setImageResource(R.drawable.pfp1)
            }
        }

        backBtn.setOnClickListener {
            deleteSeenMessages()
            finish()

        }

        messageInput = findViewById(R.id.message_input)
        sendBtn = findViewById(R.id.sendmsgbtn)
        galleryBtn = findViewById(R.id.gallerybtn)
        editOverlay = findViewById(R.id.editOverlay)
        editingIndicator = findViewById(R.id.editingIndicatorLayout)
        cancelEditBtn = findViewById(R.id.cancelEditBtn)

        cancelEditBtn.setOnClickListener { stopEditing() }

        sendBtn.setOnClickListener {
            val text = messageInput.text.toString().trim()
            if (text.isNotEmpty()) {
                if (editMessage == null) sendTextMessage(text)
                else confirmEditMessage(text)
            }
        }


        voiceCallBtn.setOnClickListener {
            val intent = Intent(this, callscreen::class.java)
            intent.putExtra("callerUid", chatUserId)
            startActivity(intent)
        }

        videoCallBtn.setOnClickListener {
            startActivity(Intent(this, videocall::class.java))
        }

        galleryBtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, PICK_IMAGE)
        }
    }

    private fun initAdapter() {
        recyclerView = findViewById(R.id.recyclerViewChat)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = ChatAdapter(
            messages = messageList,
            currentUserId = SessionManager.getUserId(),
            onEditClick = { startEditing(it) },
            onDeleteClick = { deleteMessage(it) },
            receiverPfpBase64 = chatUserPfp
        )

        recyclerView.adapter = adapter
    }

    // ------------------------------------------------------------------
    // FETCH MESSAGES (polling)
    // ------------------------------------------------------------------

    private val fetchRunnable = object : Runnable {
        override fun run() {
            fetchMessages()
            handler.postDelayed(this, POLL_INTERVAL)
        }
    }

    private fun fetchMessages() {
        val url = BASE_URL + "get_messages.php?chat_id=$chatId&since=$lastTimestamp"

        val request = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                val arr = JSONArray(response)
                if (arr.length() == 0) return@StringRequest

                var added = 0

                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val msg = parseMessage(obj)

                    // 🔥 Prevent duplicates by id
                    if (messageList.any { it.id == msg.id }) continue

                    messageList.add(msg)
                    added++

                    if (msg.timestamp > lastTimestamp) {
                        lastTimestamp = msg.timestamp
                    }
                }

                if (added > 0) {
                    adapter.notifyItemRangeInserted(messageList.size - added, added)
                    recyclerView.scrollToPosition(messageList.size - 1)
                }
            },
            { Log.e("CHAT", "fetch error: ${it.message}") }
        )

        Volley.newRequestQueue(this).add(request)
    }


    private fun parseMessage(o: JSONObject): Message {
        return Message(
            id = o.optInt("id"),
            chat_id = o.optInt("chat_id"),
            sender_id = o.optInt("sender_id"),
            type = o.optString("type"),
            text = o.optString("text", null),
            image = o.optString("image", null),
            post_id = if (o.isNull("post_id")) null else o.optInt("post_id"),
            postpfp = o.optString("postpfp", null),
            postusername = o.optString("postusername", null),
            postImage = o.optString("postImage", null),
            postCaption = o.optString("postCaption", null),
            timestamp = o.optLong("timestamp"),
            seen = o.optInt("seen")
        )
    }

    // ------------------------------------------------------------------
    // SENDING MESSAGES
    // ------------------------------------------------------------------

    private fun sendTextMessage(text: String) {
        getReceiverToken(chatUserId) { token ->

            if (token.isNotEmpty()) {
                SessionManager.getUsername()?.let {
                    sendMessageNotification(
                        toToken = token,
                        messageText = text,
                        senderName = it
                    )
                }
            }

            sendToServer(
                mapOf(
                    "chat_id" to chatId.toString(),
                    "sender_id" to SessionManager.getUserId().toString(),
                    "type" to "text",
                    "text" to text
                )
            ) {
                messageInput.text.clear()
            }
        }
    }


    private fun getReceiverToken(receiverId: Int, callback: (String) -> Unit) {
        val url = "$BASE_URL/get_fcm_token.php?user_id=$receiverId"

        val request = StringRequest(Request.Method.GET, url,
            { token ->
                callback(token.trim())
            },
            {
                Log.e("FCM", "Failed to load token: ${it.message}")
                callback("")
            })

        Volley.newRequestQueue(this).add(request)
    }


    private fun sendImageMessage(base64: String) {
        sendToServer(
            mapOf(
                "chat_id" to chatId.toString(),
                "sender_id" to SessionManager.getUserId().toString(),
                "type" to "image",
                "image" to base64
            )
        )
    }

    private fun sendPostMessage(postId: Int, pfp: String, username: String, image: String, caption: String) {
        sendToServer(
            mapOf(
                "chat_id" to chatId.toString(),
                "sender_id" to SessionManager.getUserId().toString(),
                "type" to "post",
                "post_id" to postId.toString(),
                "postpfp" to pfp,
                "postusername" to username,
                "postImage" to image,
                "postCaption" to caption
            )
        )
    }

    private fun sendScreenshotMessage(text: String) {
        sendToServer(
            mapOf(
                "chat_id" to chatId.toString(),
                "sender_id" to SessionManager.getUserId().toString(),
                "type" to "screenshot",
                "text" to text
            )
        )
    }

    private fun sendToServer(params: Map<String, String>, after: (() -> Unit)? = null) {
        val request = object : StringRequest(
            Method.POST,
            BASE_URL + "send_message.php",
            { response ->
                try {
                    val obj = JSONObject(response)
                    val msg = parseMessage(obj)
                    messageList.add(msg)
                    adapter.notifyItemInserted(messageList.size - 1)
                    recyclerView.scrollToPosition(messageList.size - 1)
                    if (msg.timestamp > lastTimestamp) lastTimestamp = msg.timestamp
                } catch (_: Exception) { }
                after?.invoke()
            },
            { Toast.makeText(this, "Send failed", Toast.LENGTH_SHORT).show() }
        ) {
            override fun getParams(): MutableMap<String, String> = params.toMutableMap()
        }

        Volley.newRequestQueue(this).add(request)
    }

    // ------------------------------------------------------------------
    // HANDLE IMAGE PICK
    // ------------------------------------------------------------------

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        if (req == PICK_IMAGE && res == Activity.RESULT_OK && data?.data != null) {
            val base64 = uriToBase64(data.data!!)
            if (base64 != null) sendImageMessage(base64)
        }
    }

    private fun uriToBase64(uri: Uri): String? {
        return try {
            val stream: InputStream? = contentResolver.openInputStream(uri)
            val bytes = stream?.readBytes()
            Base64.encodeToString(bytes, Base64.DEFAULT)
        } catch (e: Exception) {
            null
        }
    }

    // ------------------------------------------------------------------
    // EDIT & DELETE
    // ------------------------------------------------------------------

    private fun startEditing(msg: Message) {
        editMessage = msg
        messageInput.setText(msg.text)
        editingIndicator.visibility = View.VISIBLE
        editOverlay.visibility = View.VISIBLE
        galleryBtn.visibility = View.GONE
    }

    private fun stopEditing() {
        editMessage = null
        messageInput.text.clear()
        editingIndicator.visibility = View.GONE
        editOverlay.visibility = View.GONE
        galleryBtn.visibility = View.VISIBLE
    }

    private fun confirmEditMessage(newText: String) {
        val msg = editMessage ?: return

        val request = object : StringRequest(
            Method.POST,
            BASE_URL + "edit_message.php",
            { response ->
                val obj = JSONObject(response)
                if (obj.optString("status") == "success") {
                    msg.text = newText
                    adapter.notifyDataSetChanged()
                }
                stopEditing()
            },
            { stopEditing() }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return mutableMapOf(
                    "message_id" to msg.id.toString(),
                    "sender_id" to SessionManager.getUserId().toString(),
                    "text" to newText
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun deleteMessage(msg: Message) {
        val request = object : StringRequest(
            Method.POST,
            BASE_URL + "delete_message.php",
            {
                val index = messageList.indexOfFirst { it.id == msg.id }
                if (index != -1) {
                    messageList.removeAt(index)
                    adapter.notifyItemRemoved(index)
                }
            },
            {}
        ) {
            override fun getParams(): MutableMap<String, String> {
                return mutableMapOf(
                    "message_id" to msg.id.toString(),
                    "sender_id" to SessionManager.getUserId().toString()
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    // ------------------------------------------------------------------
    // SCREENSHOT DETECTION
    // ------------------------------------------------------------------

    private var screenshotObserver: ContentObserver? = null
    private var lastShot = 0L

    private fun startScreenshotObserver() {
        val handler = Handler(mainLooper)
        screenshotObserver = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean) {
                checkScreenshots()
            }
        }

        contentResolver.registerContentObserver(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            true,
            screenshotObserver!!
        )
    }

    private fun stopScreenshotObserver() {
        screenshotObserver?.let {
            contentResolver.unregisterContentObserver(it)
            screenshotObserver = null
        }
    }

    private fun checkScreenshots() {
        val projection = arrayOf(
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_ADDED
        )

        val cursor = contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )

        cursor?.use {
            if (it.moveToFirst()) {
                val name = it.getString(0).lowercase()
                val time = it.getLong(1)          // seconds since epoch-ish

                // Only react to SCREENSHOT images
                if ("screenshot" in name) {

                    val nowSeconds = System.currentTimeMillis() / 1000

                    // 🛡️ Cooldown: ignore multiple triggers within 2 seconds
                    if (nowSeconds - lastScreenshotSentAt > 2) {
                        lastScreenshotSentAt = nowSeconds

                        // Optional: avoid re-sending for same file based on DATE_ADDED
                        if (time != lastShot) {
                            lastShot = time
                            val text = "${SessionManager.getUsername()} took a screenshot!"
                            sendScreenshotMessage(text)
                        }
                    }
                }
            }
        }
    }

    private fun markOtherPersonMessagesSeen() {
        val url = BASE_URL + "mark_seen.php"

        val request = object : StringRequest(
            Method.POST,
            url,
            { response ->
                // update local messages from other person
                messageList.forEach { if (it.sender_id != SessionManager.getUserId()) it.seen = 1 }
                adapter.notifyDataSetChanged()
            },
            { Log.e("CHAT", "Failed to mark seen: ${it.message}") }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return mutableMapOf(
                    "chat_id" to chatId.toString(),
                    "receiver_id" to SessionManager.getUserId().toString()
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun deleteSeenMessages() {
        val url = BASE_URL + "delete_seen.php"
        Log.d("CHAT_DELETE", "starting delete request → $url")

        val request = object : StringRequest(
            Method.POST,
            url,
            { response ->
                Log.d("CHAT_DELETE", "server response → $response")

                val iterator = messageList.iterator()
                val currentUserId = SessionManager.getUserId()

                Log.d("CHAT_DELETE", "current user id → $currentUserId")
                Log.d("CHAT_DELETE", "messages before delete → ${messageList.size}")

                var deletedCount = 0

                while (iterator.hasNext()) {
                    val msg = iterator.next()
                    Log.d("CHAT_DELETE", "checking msg id=${msg.id}, sender=${msg.sender_id}, seen=${msg.seen}")

                    if (msg.sender_id != currentUserId && msg.seen == 1) {
                        iterator.remove()
                        deletedCount++
                        Log.d("CHAT_DELETE", "deleted msg id=${msg.id}")
                    }
                }

                Log.d("CHAT_DELETE", "total deleted → $deletedCount")
                Log.d("CHAT_DELETE", "messages after delete → ${messageList.size}")

                adapter.notifyDataSetChanged()
                Log.d("CHAT_DELETE", "adapter updated")
            },
            { error ->
                Log.e("CHAT_DELETE", "request failed → ${error.message}")
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = mutableMapOf(
                    "chat_id" to chatId.toString(),
                    "user_id" to SessionManager.getUserId().toString()
                )

                Log.d("CHAT_DELETE", "sending params → $params")
                return params
            }
        }

        Log.d("CHAT_DELETE", "adding request to queue…")
        Volley.newRequestQueue(this).add(request)
        adapter.notifyDataSetChanged()
    }



}