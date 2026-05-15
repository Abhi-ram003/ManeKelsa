package com.manekelsa.app.ui.employer

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.manekelsa.app.R
import com.manekelsa.app.data.AuthRepository
import com.manekelsa.app.databinding.ActivityEmployerHomeBinding
import com.manekelsa.app.model.Worker
import com.manekelsa.app.ui.auth.RoleSelectionActivity
import com.manekelsa.app.util.LocationProvider
import kotlinx.coroutines.launch

class EmployerHomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEmployerHomeBinding
    private lateinit var adapter: WorkerAdapter
    private lateinit var locationProvider: LocationProvider
    private val viewModel: WorkerListViewModel by viewModels()
    private val authRepository = AuthRepository()

    private val locationPermission = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        loadDeviceLocation()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmployerHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        locationProvider = LocationProvider(this)

        adapter = WorkerAdapter(::dialWorker, ::openWorker)
        binding.workerList.layoutManager = LinearLayoutManager(this)
        binding.workerList.adapter = adapter

        val skills = resources.getStringArray(R.array.skills_filter)
        binding.skillFilter.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, skills))
        binding.skillFilter.setOnItemClickListener { _, _, position, _ ->
            viewModel.setSkillFilter(if (position == 0) "" else skills[position])
        }

        binding.logoutButton.setOnClickListener {
            authRepository.logout()
            startActivity(Intent(this, RoleSelectionActivity::class.java))
            finish()
        }

        viewModel.workers.observe(this) {
            adapter.submit(it)
            binding.emptyText.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
        }

        requestLocation()
    }

    private fun requestLocation() {
        if (locationProvider.hasLocationPermission()) {
            loadDeviceLocation()
        } else {
            locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    private fun loadDeviceLocation() {
        lifecycleScope.launch {
            val location = locationProvider.lastKnownLocation()
            viewModel.setDeviceLocation(location)
            binding.locationText.text = if (location == null) {
                getString(R.string.user_location_missing)
            } else {
                getString(R.string.user_location_format, location.latitude, location.longitude)
            }
        }
    }

    private fun dialWorker(worker: Worker) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(worker.phone)}"))
        startActivity(intent)
    }

    private fun openWorker(worker: Worker) {
        startActivity(Intent(this, WorkerDetailActivity::class.java).putExtra(WorkerDetailActivity.EXTRA_WORKER, worker))
    }
}
