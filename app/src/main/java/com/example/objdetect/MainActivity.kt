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
import android.speech.tts.TextToSpeech
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : AppCompatActivity(), ObjectDetectorHelper.DetectorListener {

    private lateinit var objectDetectorHelper: ObjectDetectorHelper
    private lateinit var imageView: ImageView
    private lateinit var btnCamera: Button
    private lateinit var btnGallery: Button
    private lateinit var btnBack: Button
    private lateinit var cameraPreview: CameraPreview
    private lateinit var textToSpeech: TextToSpeech

    private val GALLERY_REQUEST_CODE = 102
    private val PERMISSION_REQUEST_CODE = 100

    private val REQUIRED_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.CAMERA, Manifest.permission.READ_MEDIA_IMAGES)
    } else {
        arrayOf(Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    // Cooldown variables for TTS
    private var lastSpokenTime = 0L
    private val speakCooldownMs = 3000L // 3 seconds cooldown

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.language = Locale.US
            }
        }

        if (!allPermissionsGranted()) {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, PERMISSION_REQUEST_CODE)
        } else {
            initUI()
        }
    }

    private fun initUI() {
        setContentView(R.layout.activity_main)

        imageView = findViewById(R.id.imageView)
        btnCamera = findViewById(R.id.btnCamera)
        btnGallery = findViewById(R.id.btnGallery)
        btnBack = findViewById(R.id.btnBack)
        cameraPreview = findViewById(R.id.cameraPreview)

        objectDetectorHelper = ObjectDetectorHelper(this, this)

        btnCamera.setOnClickListener {
            findViewById<View>(R.id.topLayout).visibility = View.GONE
            findViewById<View>(R.id.cameraContainer).visibility = View.VISIBLE
            imageView.visibility = View.GONE
            findViewById<OverlayView>(R.id.overlayView).visibility = View.VISIBLE
            btnBack.visibility = View.GONE

            cameraPreview.startCamera()
            Toast.makeText(this, "Camera started", Toast.LENGTH_SHORT).show()
        }

        btnGallery.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, GALLERY_REQUEST_CODE)
        }

        btnBack.setOnClickListener {
            resetToMenu()
        }
    }

    private fun resetToMenu() {
        findViewById<View>(R.id.topLayout).visibility = View.VISIBLE
        findViewById<View>(R.id.cameraContainer).visibility = View.GONE
        imageView.visibility = View.GONE
        findViewById<OverlayView>(R.id.overlayView).clearDetections()
        findViewById<OverlayView>(R.id.overlayView).visibility = View.GONE
        btnBack.visibility = View.GONE
    }

    private fun allPermissionsGranted(): Boolean {
        return REQUIRED_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this, "Permissions granted", Toast.LENGTH_SHORT).show()
                initUI()
            } else {
                Toast.makeText(this, "Permissions not granted. App cannot function.", Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK && requestCode == GALLERY_REQUEST_CODE && data != null) {
            val uri: Uri? = data.data
            val bitmap = uri?.let {
                try {
                    if (Build.VERSION.SDK_INT < 28) {
                        MediaStore.Images.Media.getBitmap(contentResolver, it)
                    } else {
                        val source = ImageDecoder.createSource(contentResolver, it)
                        ImageDecoder.decodeBitmap(source)
                    }
                } catch (e: Exception) {
                    Log.e("MainActivity", "Image decode error", e)
                    null
                }
            }

            bitmap?.let {
                val convertedBitmap = it.copy(Bitmap.Config.ARGB_8888, true)

                imageView.setImageBitmap(convertedBitmap)
                imageView.visibility = View.VISIBLE
                findViewById<View>(R.id.topLayout).visibility = View.GONE
                findViewById<View>(R.id.cameraContainer).visibility = View.GONE
                findViewById<OverlayView>(R.id.overlayView).visibility = View.VISIBLE
                btnBack.visibility = View.VISIBLE

                objectDetectorHelper.detect(convertedBitmap)
            } ?: run {
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun detectObjects(bitmap: Bitmap) {
        objectDetectorHelper.detect(bitmap)
    }

    override fun onResults(results: List<ObjectDetectorHelper.Detection>) {
        runOnUiThread {
            val overlayView = findViewById<OverlayView>(R.id.overlayView)

            if (findViewById<View>(R.id.cameraContainer).visibility == View.VISIBLE) {
                cameraPreview.drawDetections(results)

                val currentTime = System.currentTimeMillis()
                if (results.isNotEmpty() && currentTime - lastSpokenTime > speakCooldownMs) {
                    val spokenText = results.joinToString(", ") { it.label }
                    textToSpeech.speak("Detected: $spokenText", TextToSpeech.QUEUE_FLUSH, null, null)
                    lastSpokenTime = currentTime
                }
                // Removed "No objects detected" voice for live camera
            } else {
                overlayView.drawDetections(results)

                if (results.isNotEmpty()) {
                    val spokenText = results.joinToString(", ") { it.label }
                    textToSpeech.speak("Detected: $spokenText", TextToSpeech.QUEUE_FLUSH, null, null)
                } else {
                    textToSpeech.speak("No objects detected", TextToSpeech.QUEUE_FLUSH, null, null)
                }
            }
        }
    }

    override fun onError(error: String) {
        Toast.makeText(this, "Detection error: $error", Toast.LENGTH_SHORT).show()
    }

    override fun onBackPressed() {
        val isCameraVisible = findViewById<View>(R.id.cameraContainer).visibility == View.VISIBLE
        val isGalleryVisible = btnBack.visibility == View.VISIBLE

        if (isCameraVisible || isGalleryVisible) {
            resetToMenu()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::textToSpeech.isInitialized) {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }
}
