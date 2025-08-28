package com.example.myviewplaygroundapp

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myviewplaygroundapp.views.AnnotationImageOverlayView

class MainActivity : AppCompatActivity() {

    private lateinit var annotationCanvas: AnnotationImageOverlayView
    private lateinit var takenPhotoUri: Uri
    private var pendingRequestPermission: String? = null
    private val requestPermissionCallbackMap = mutableMapOf<String, PermissionRequestCallback>()

    val permissionRequestLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGrant ->
        pendingRequestPermission?.let {
            val permissionCallback = requestPermissionCallbackMap.remove(it)
            if (isGrant) {
                permissionCallback?.onGranted()
            } else {
                permissionCallback?.onDenied(
                    ActivityCompat.shouldShowRequestPermissionRationale(this, it)
                )
            }
        }
        // TODO this null fallback to what?
    }

    val photoTaker = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            annotationCanvas.setImageURI(takenPhotoUri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        annotationCanvas = findViewById(R.id.annotation_overlay_view)

        val photoPicker = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let {
                annotationCanvas.setImageURI(it)
            }
        }

        findViewById<Button>(R.id.take_photo_btn)?.apply {
            setOnClickListener {
                checkPermissionAndTakePhoto()
            }
        }

        findViewById<Button>(R.id.add_image_btn)?.apply {
            setOnClickListener {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }
        findViewById<Button>(R.id.clear_all_btn)?.apply {
            setOnClickListener {
                annotationCanvas.reset()
            }
        }
    }

    private fun checkPermissionAndTakePhoto() {
        requestPermission(Manifest.permission.CAMERA, object : PermissionRequestCallback {
            override fun onGranted() {
                takenPhotoUri = createTakenPhotoUri(this@MainActivity) ?: return
                photoTaker.launch(takenPhotoUri)
            }

            override fun onDenied(canRequestAgain: Boolean) {
                Toast.makeText(this@MainActivity, "camera permission not granted", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun requestPermission(requestedPermission: String, callback: PermissionRequestCallback) {
        if (ContextCompat.checkSelfPermission(this, requestedPermission) == PackageManager.PERMISSION_GRANTED) {
            callback.onGranted()
        } else {
            pendingRequestPermission = requestedPermission
            requestPermissionCallbackMap[requestedPermission] = callback
            permissionRequestLauncher.launch(requestedPermission)
        }
    }

    private fun createTakenPhotoUri(context: Context): Uri? {
        // TODO dig into MediaStore and this
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        }
        return context.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        )
    }
}

interface PermissionRequestCallback {
    fun onGranted()
    fun onDenied(canRequestAgain: Boolean)
}