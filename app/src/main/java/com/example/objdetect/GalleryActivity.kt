package com.example.objdetect

import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.content.Intent
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class GalleryActivity : AppCompatActivity(), ObjectDetectorHelper.DetectorListener {

    private lateinit var objectDetectorHelper: ObjectDetectorHelper
    private lateinit var imageView: ImageView
    private lateinit var btnBack: Button

    private val GALLERY_REQUEST_CODE = 102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gallery)

        imageView = findViewById(R.id.imageView)
        btnBack = findViewById(R.id.btnBack)

        objectDetectorHelper = ObjectDetectorHelper(this, this)

        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, GALLERY_REQUEST_CODE)

        btnBack.setOnClickListener {
            finish()
        }
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK && requestCode == GALLERY_REQUEST_CODE && data != null && data.data != null) {
            val uri: Uri = data.data!!

            val bitmap = try {
                if (Build.VERSION.SDK_INT < 28) {
                    MediaStore.Images.Media.getBitmap(contentResolver, uri)
                } else {
                    val source = ImageDecoder.createSource(contentResolver, uri)
                    ImageDecoder.decodeBitmap(source)
                }
            } catch (e: Exception) {
                Log.e("GalleryActivity", "Image decode error", e)
                null
            }

            bitmap?.let {
                val convertedBitmap = it.copy(Bitmap.Config.ARGB_8888, true)
                imageView.setImageBitmap(convertedBitmap)
                objectDetectorHelper.detect(convertedBitmap)
            } ?: run {
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show()
            }

        } else {
            Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onResults(results: List<ObjectDetectorHelper.Detection>) {
        runOnUiThread {
            if (results.isNotEmpty()) {
                val topResult = results.maxByOrNull { it.score }
                topResult?.let {
                    val label = it.label
                    val confidence = (it.score * 100).toInt()
                    Toast.makeText(this, "Detected: $label ($confidence%)", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, "No objects detected", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onError(error: String) {
        runOnUiThread {
            Toast.makeText(this, "Detection error: $error", Toast.LENGTH_SHORT).show()
        }
    }
}
