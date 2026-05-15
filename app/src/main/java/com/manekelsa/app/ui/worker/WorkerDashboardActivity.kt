package com.manekelsa.app.ui.worker

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.manekelsa.app.R
import com.manekelsa.app.databinding.ActivityWorkerDashboardBinding
import com.manekelsa.app.model.WorkerReview
import com.manekelsa.app.ui.auth.RoleSelectionActivity
import java.text.DateFormat
import java.util.Date

class WorkerDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWorkerDashboardBinding
    private val viewModel: WorkerViewModel by viewModels()
    private var openedProfileEditor = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWorkerDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.editProfileButton.setOnClickListener {
            startActivity(Intent(this, WorkerProfileEditActivity::class.java))
        }
        binding.logoutButton.setOnClickListener {
            viewModel.logout()
            startActivity(Intent(this, RoleSelectionActivity::class.java))
            finish()
        }
        binding.availabilitySwitch.setOnCheckedChangeListener { _, checked ->
            viewModel.setAvailability(checked) { result ->
                result.onFailure { Toast.makeText(this, it.localizedMessage, Toast.LENGTH_LONG).show() }
            }
        }

        viewModel.worker.observe(this) { worker ->
            binding.profileImage.load(worker?.imageUrl?.ifBlank { R.drawable.ic_worker_avatar } ?: R.drawable.ic_worker_avatar) {
                placeholder(R.drawable.ic_worker_avatar)
                error(R.drawable.ic_worker_avatar)
            }
            binding.workerName.text = worker?.name ?: getString(R.string.complete_profile)
            binding.workerSkill.text = worker?.skill.orEmpty()
            binding.ratingText.text = getString(R.string.rating_format, worker?.ratingCount ?: 0)
            binding.availabilitySwitch.isChecked = worker?.available == true
            if (worker == null && !openedProfileEditor) {
                openedProfileEditor = true
                startActivity(Intent(this, WorkerProfileEditActivity::class.java))
            }
        }
        viewModel.observeMyReviews { reviews ->
            binding.reviewsText.text = formatReviews(reviews)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    private fun formatReviews(reviews: List<WorkerReview>): String {
        if (reviews.isEmpty()) return getString(R.string.no_reviews)
        val dateFormat = DateFormat.getDateInstance(DateFormat.MEDIUM)
        return reviews.joinToString(separator = "\n\n") { review ->
            "${dateFormat.format(Date(review.createdAt))}\n${review.message}"
        }
    }
}
