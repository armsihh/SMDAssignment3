package com.example.i230786

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import java.io.ByteArrayOutputStream

class confirmpost : AppCompatActivity() {

    private lateinit var confirmImage: ImageView
    private lateinit var captionBox: EditText
    private lateinit var dp: de.hdodenhof.circleimageview.CircleImageView
    private lateinit var postBtn: TextView

    private var selectedUri: Uri? = null
    private var selectedBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirmpost)

        // Views
        confirmImage = findViewById(R.id.confirmImage)
        captionBox = findViewById(R.id.captionEditText)
        dp = findViewById(R.id.dp)
        postBtn = findViewById(R.id.postBtn)

        // Load selected image
        val uriString = intent.getStringExtra("selectedImageUri")
        if (uriString != null) {
            selectedUri = Uri.parse(uriString)
            confirmImage.setImageURI(selectedUri)

            selectedBitmap = MediaStore.Images.Media.getBitmap(contentResolver, selectedUri)
        }

        // Load DP from session
        SessionManager.init(this)
        val userBitmap = SessionManager.getProfileBitmap()
        if (userBitmap != null) dp.setImageBitmap(userBitmap)

        // BACK BUTTON
        findViewById<ImageButton>(R.id.backBtn).setOnClickListener {
            finish()
        }

        // POST BTN
        postBtn.setOnClickListener { uploadPost() }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
        val bytes = out.toByteArray()
        return Base64.encodeToString(bytes, Base64.DEFAULT)
    }

    private fun uploadPost() {
        if (selectedBitmap == null) {
            Toast.makeText(this, "Image missing", Toast.LENGTH_SHORT).show()
            return
        }

        val encodedImage = bitmapToBase64(selectedBitmap!!)
        val caption = captionBox.text.toString()
        val userId = SessionManager.getUserId().toString()

        val url = "http://192.168.18.20/smdass3/upload_post.php"

        val request = object : StringRequest(
            Method.POST, url,
            { response ->
                Toast.makeText(this, "Posted successfully!", Toast.LENGTH_SHORT).show()
                finish()
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                Log.e("Upload Error", error.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId
                params["caption"] = caption
                params["image"] = encodedImage
                return params
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}
