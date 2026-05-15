package com.manekelsa.app.ui.worker

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
import com.manekelsa.app.R
import com.manekelsa.app.databinding.ActivityWorkerProfileEditBinding
import com.manekelsa.app.model.Worker
import com.manekelsa.app.util.LocationProvider
import kotlinx.coroutines.launch

class WorkerProfileEditActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWorkerProfileEditBinding
    private lateinit var locationProvider: LocationProvider
    private val viewModel: WorkerViewModel by viewModels()
    private var lat = 0.0
    private var lng = 0.0
    private var imageUri: String = ""
    private var existing: Worker? = null

    private val locationPermission = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        captureLocation()
    }

    private val imagePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            imageUri = uri.toString()
            showProfileImage()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWorkerProfileEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        locationProvider = LocationProvider(this)

        val skills = resources.getStringArray(R.array.worker_skills)
        binding.skillInput.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, skills))

        binding.locationButton.setOnClickListener { requestLocation() }
        binding.photoButton.setOnClickListener { imagePicker.launch(arrayOf("image/*")) }
        binding.saveButton.setOnClickListener { save() }
        binding.locationText.text = getString(R.string.worker_location_missing)

        viewModel.worker.observe(this) { worker ->
            existing = worker
            if (worker != null) {
                binding.nameInput.setText(worker.name)
                binding.skillInput.setText(worker.skill, false)
                binding.rateInput.setText(worker.rate.toString())
                binding.phoneInput.setText(worker.phone)
                imageUri = worker.imageUrl
                showProfileImage()
                lat = worker.lat
                lng = worker.lng
                showLocation()
            }
        }
        viewModel.load()
    }

    private fun requestLocation() {
        if (locationProvider.hasLocationPermission()) captureLocation()
        else locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    private fun captureLocation() {
        lifecycleScope.launch {
            val location = locationProvider.lastKnownLocation()
            if (location != null) {
                lat = location.latitude
                lng = location.longitude
                showLocation()
            } else {
                Toast.makeText(this@WorkerProfileEditActivity, R.string.location_not_found, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showLocation() {
        binding.locationText.text = getString(R.string.location_format, lat, lng)
    }

    private fun save() {
        val name = binding.nameInput.text?.toString().orEmpty().trim()
        val skill = binding.skillInput.text?.toString().orEmpty().trim()
        val rate = binding.rateInput.text?.toString()?.toIntOrNull() ?: 0
        val phone = binding.phoneInput.text?.toString().orEmpty().trim()

        if (name.isBlank() || skill.isBlank() || rate <= 0 || phone.isBlank() || lat == 0.0 || lng == 0.0) {
            Toast.makeText(this, R.string.enter_complete_profile, Toast.LENGTH_LONG).show()
            return
        }

        val worker = Worker(
            name = name,
            skill = skill,
            rate = rate,
            phone = phone,
            lat = lat,
            lng = lng,
            imageUrl = imageUri.ifBlank { existing?.imageUrl.orEmpty() },
            available = existing?.available ?: false,
            ratingCount = existing?.ratingCount ?: 0
        )
        viewModel.save(worker) { result ->
            result.onSuccess {
                Toast.makeText(this, R.string.profile_saved, Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure {
                Toast.makeText(this, it.localizedMessage, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showProfileImage() {
        binding.profileImage.load(imageUri.ifBlank { R.drawable.ic_worker_avatar }) {
            placeholder(R.drawable.ic_worker_avatar)
            error(R.drawable.ic_worker_avatar)
        }
    }
}
