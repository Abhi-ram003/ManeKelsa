package com.manekelsa.app.ui.employer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.manekelsa.app.R
import com.manekelsa.app.databinding.ActivityWorkerDetailBinding
import com.manekelsa.app.model.Worker
import com.manekelsa.app.model.WorkerReview
import java.text.DateFormat
import java.util.Date

class WorkerDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWorkerDetailBinding
    private val viewModel: WorkerListViewModel by viewModels()
    private lateinit var worker: Worker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWorkerDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        worker = intent.getParcelableExtra(EXTRA_WORKER) ?: run {
            finish()
            return
        }

        bind(worker)
        binding.callButton.setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(worker.phone)}")))
        }
        binding.rateButton.setOnClickListener { showRatingDialog() }
        binding.submitReviewButton.setOnClickListener { submitReview() }
        binding.reviewInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.detailScroll.postDelayed({
                    val target = binding.submitReviewButton.bottom + binding.reviewInput.height
                    binding.detailScroll.smoothScrollTo(0, target)
                }, 350)
            }
        }
        viewModel.observeReviews(worker.id) { reviews ->
            binding.reviewsText.text = formatReviews(reviews)
        }
    }

    private fun bind(worker: Worker) = with(binding) {
        workerPhoto.load(worker.imageUrl.ifBlank { R.drawable.ic_worker_avatar })
        workerName.text = worker.name
        workerSkill.text = worker.skill
        phoneText.text = worker.phone
        rateText.text = getString(R.string.rate_format, worker.rate)
        ratingText.text = getString(R.string.rating_format, worker.ratingCount)
        availabilityText.text = getString(if (worker.available) R.string.available else R.string.not_available)
    }

    private fun showRatingDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.rating_title)
            .setMessage(R.string.rating_message)
            .setPositiveButton(R.string.thumbs_up) { _, _ ->
                viewModel.rate(worker.id) {
                    worker = worker.copy(ratingCount = worker.ratingCount + 1)
                    bind(worker)
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun submitReview() {
        val message = binding.reviewInput.text?.toString().orEmpty().trim()
        if (message.isBlank()) {
            Toast.makeText(this, R.string.enter_review, Toast.LENGTH_SHORT).show()
            return
        }

        binding.submitReviewButton.isEnabled = false
        viewModel.addReview(worker.id, message) { saved ->
            binding.submitReviewButton.isEnabled = true
            if (saved) {
                binding.reviewInput.setText("")
                Toast.makeText(this, R.string.review_saved, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, R.string.review_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun formatReviews(reviews: List<WorkerReview>): String {
        if (reviews.isEmpty()) return getString(R.string.no_reviews)
        val dateFormat = DateFormat.getDateInstance(DateFormat.MEDIUM)
        return reviews.joinToString(separator = "\n\n") { review ->
            "${dateFormat.format(Date(review.createdAt))}\n${review.message}"
        }
    }

    companion object {
        const val EXTRA_WORKER = "extra_worker"
    }
}
