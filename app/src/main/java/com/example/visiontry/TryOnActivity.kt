package com.example.visiontry

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.visiontry.databinding.ActivityTryOnBinding

class TryOnActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTryOnBinding

    // Default to front camera for try-on
    private var currentCamera = CameraSelector.LENS_FACING_FRONT

    companion object {
        private const val CAMERA_PERMISSION_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTryOnBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Show which product is being tried on
        val productName = intent.getStringExtra("product_name") ?: "Spectacles"
        binding.tvProductHint.text = "Trying: $productName"

        // Get the tryon image URL passed from ProductDetailActivity
        val tryonUrl = intent.getStringExtra("product_tryon_url") ?: ""

// Load glasses overlay from Firebase Storage URL if available
        if (tryonUrl.isNotEmpty()) {
            Glide.with(this)
                .load(tryonUrl)
                .into(binding.glassesOverlay)
        }

        // Check camera permission first
        if (hasCameraPermission()) {
            startCamera()
        } else {
            requestCameraPermission()
        }

        setupButtons()
    }

    private fun setupButtons() {

        binding.btnBack.setOnClickListener { finish() }

        // Flip camera between front and back
        binding.btnFlipCamera.setOnClickListener {
            currentCamera = if (currentCamera == CameraSelector.LENS_FACING_FRONT) {
                CameraSelector.LENS_FACING_BACK
            } else {
                CameraSelector.LENS_FACING_FRONT
            }
            startCamera() // Restart with new camera
        }

        // Frame style buttons — change glasses overlay drawable
        binding.btnClassic.setOnClickListener {
            binding.glassesOverlay.setImageResource(R.drawable.glasses_classic)
            // Highlight selected button
            binding.btnClassic.backgroundTintList =
                ContextCompat.getColorStateList(this, androidx.appcompat.R.color.primary_material_light)
            binding.btnRound.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#2D2D4E"))
            binding.btnWayfarer.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#2D2D4E"))
            Toast.makeText(this, "Classic frame selected", Toast.LENGTH_SHORT).show()
        }

        binding.btnRound.setOnClickListener {
            binding.glassesOverlay.setImageResource(R.drawable.glasses_round)
            binding.btnRound.backgroundTintList =
                ContextCompat.getColorStateList(this, androidx.appcompat.R.color.primary_material_light)
            binding.btnClassic.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#2D2D4E"))
            binding.btnWayfarer.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#2D2D4E"))
            Toast.makeText(this, "Round frame selected", Toast.LENGTH_SHORT).show()
        }

        binding.btnWayfarer.setOnClickListener {
            binding.glassesOverlay.setImageResource(R.drawable.glasses_wayfarer)
            binding.btnWayfarer.backgroundTintList =
                ContextCompat.getColorStateList(this, androidx.appcompat.R.color.primary_material_light)
            binding.btnClassic.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#2D2D4E"))
            binding.btnRound.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#2D2D4E"))
            Toast.makeText(this, "Wayfarer frame selected", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            // Set up preview
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.cameraPreview.surfaceProvider)
            }

            // Choose front or back camera
            val cameraSelector = CameraSelector.Builder()
                .requireLensFacing(currentCamera)
                .build()

            try {
                // Unbind all use cases before rebinding
                cameraProvider.unbindAll()
                // Bind camera to this activity's lifecycle
                cameraProvider.bindToLifecycle(this, cameraSelector, preview)

            } catch (e: Exception) {
                Toast.makeText(this, "Camera failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            CAMERA_PERMISSION_CODE
        )
    }

    // Called after user allows/denies camera permission
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera()
            } else {
                Toast.makeText(
                    this,
                    "Camera permission is required for Try-On feature",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        }
    }
}