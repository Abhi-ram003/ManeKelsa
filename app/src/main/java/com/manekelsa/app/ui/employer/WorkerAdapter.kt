package com.manekelsa.app.ui.employer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.manekelsa.app.R
import com.manekelsa.app.databinding.ItemWorkerBinding
import com.manekelsa.app.model.Worker
import com.manekelsa.app.util.DistanceUtils

class WorkerAdapter(
    private val onCall: (Worker) -> Unit,
    private val onOpen: (Worker) -> Unit
) : RecyclerView.Adapter<WorkerAdapter.WorkerViewHolder>() {
    private val items = mutableListOf<Worker>()

    fun submit(workers: List<Worker>) {
        items.clear()
        items.addAll(workers)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkerViewHolder {
        val binding = ItemWorkerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WorkerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WorkerViewHolder, position: Int) = holder.bind(items[position])

    override fun getItemCount() = items.size

    inner class WorkerViewHolder(private val binding: ItemWorkerBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(worker: Worker) = with(binding) {
            workerPhoto.load(worker.imageUrl.ifBlank { R.drawable.ic_worker_avatar }) {
                placeholder(R.drawable.ic_worker_avatar)
                error(R.drawable.ic_worker_avatar)
                crossfade(true)
            }
            workerName.text = worker.name
            workerSkill.text = worker.skill
            workerDistance.text = DistanceUtils.formatKm(worker.distanceKm)
            workerRate.text = root.context.getString(R.string.rate_format, worker.rate)
            ratingText.text = root.context.getString(R.string.rating_format, worker.ratingCount)
            availabilityBadge.text = root.context.getString(
                if (worker.available) R.string.available else R.string.not_available
            )
            val color = ContextCompat.getColor(root.context, if (worker.available) R.color.available_green else R.color.not_available_red)
            availabilityBadge.setBackgroundColor(color)
            callButton.setOnClickListener { onCall(worker) }
            root.setOnClickListener { onOpen(worker) }
        }
    }
}
