package com.example.i230786

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class createpost : AppCompatActivity() {

    private lateinit var imgPreview: ImageView
    private lateinit var galleryGrid: GridView
    private val imageList = ArrayList<Uri>()
    private var selectedImageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_createpost)

        imgPreview = findViewById(R.id.imgpreview)
        galleryGrid = findViewById(R.id.galleryGrid)

        val cancel = findViewById<TextView>(R.id.cancelbtn)
        val next = findViewById<TextView>(R.id.nextbtn)

        cancel.setOnClickListener {
            finish()
        }

        //move to confirm post
        next.setOnClickListener {
            if (selectedImageUri != null) {
                val intent = Intent(this, confirmpost::class.java)
                intent.putExtra("selectedImageUri", selectedImageUri.toString())
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Select an image first", Toast.LENGTH_SHORT).show()
            }
        }

        checkPermissionAndLoadImages()
    }

    //gallery grid load
    private fun checkPermissionAndLoadImages() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(permission), 100)
        } else {
            loadGalleryImages()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            loadGalleryImages()
        } else {
            Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadGalleryImages() {
        val projection = arrayOf(MediaStore.Images.Media._ID)
        val cursor = contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            MediaStore.Images.Media.DATE_ADDED + " DESC"
        )

        cursor?.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val uri = Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toString())
                imageList.add(uri)
            }
        }


        //gallery recycler view adapter
        val adapter = object : BaseAdapter() {
            override fun getCount() = imageList.size
            override fun getItem(position: Int) = imageList[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup?): android.view.View {
                val view = convertView ?: layoutInflater.inflate(R.layout.item_image, parent, false)
                val imageView = view.findViewById<ImageView>(R.id.imageItem)
                imageView.setImageURI(imageList[position])
                return view
            }
        }

        galleryGrid.adapter = adapter

        galleryGrid.setOnItemClickListener { _, _, position, _ ->
            selectedImageUri = imageList[position]
            imgPreview.setImageURI(selectedImageUri)
        }
    }
}