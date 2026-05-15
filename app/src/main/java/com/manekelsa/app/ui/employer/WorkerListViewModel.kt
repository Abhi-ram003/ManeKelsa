package com.manekelsa.app.ui.employer

import android.location.Location
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manekelsa.app.data.WorkerRepository
import com.manekelsa.app.model.Worker
import com.manekelsa.app.model.WorkerReview
import com.manekelsa.app.util.DistanceUtils
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class WorkerListViewModel(private val repository: WorkerRepository = WorkerRepository()) : ViewModel() {
    private val _workers = MutableLiveData<List<Worker>>(emptyList())
    val workers: LiveData<List<Worker>> = _workers
    private var allWorkers: List<Worker> = emptyList()
    private var selectedSkill: String = ""
    private var deviceLocation: Location? = null

    init {
        viewModelScope.launch {
            repository.observeWorkers()
                .catch {
                    allWorkers = sampleWorkers
                    _workers.value = sortAndFilter(allWorkers)
                }
                .collect {
                    allWorkers = mergeWithSampleWorkers(it)
                    _workers.value = sortAndFilter(allWorkers)
                }
        }
    }

    fun setSkillFilter(skill: String) {
        selectedSkill = skill
        _workers.value = sortAndFilter(allWorkers)
    }

    fun setDeviceLocation(location: Location?) {
        deviceLocation = location
        _workers.value = sortAndFilter(allWorkers)
    }

    private fun sortAndFilter(source: List<Worker>): List<Worker> {
        return source
            .filter { selectedSkill.isBlank() || it.skill.equals(selectedSkill, ignoreCase = true) }
            .map { worker ->
                val distance = deviceLocation?.let {
                    DistanceUtils.distanceKm(it.latitude, it.longitude, worker.lat, worker.lng)
                }
                worker.copy(distanceKm = distance)
            }
            .sortedWith(compareByDescending<Worker> { it.available }.thenBy { it.distanceKm ?: Double.MAX_VALUE })
    }

    fun rate(workerId: String, onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching { repository.incrementRating(workerId) }
            onDone()
        }
    }

    fun observeReviews(workerId: String, onReviews: (List<WorkerReview>) -> Unit) {
        viewModelScope.launch {
            repository.observeReviews(workerId)
                .catch { onReviews(emptyList()) }
                .collectLatest { onReviews(it) }
        }
    }

    fun addReview(workerId: String, message: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val saved = runCatching {
                repository.addReview(workerId, message.trim())
            }.isSuccess
            onDone(saved)
        }
    }

    private fun mergeWithSampleWorkers(realWorkers: List<Worker>): List<Worker> {
        val realIds = realWorkers.map { it.id }.toSet()
        return realWorkers + sampleWorkers.filterNot { it.id in realIds }
    }

    private val sampleWorkers = listOf(
        Worker(
            id = "sample_worker_1",
            name = "Ramesh",
            skill = "Plumber",
            rate = 700,
            phone = "9000000001",
            lat = 12.9716,
            lng = 77.5946,
            available = true,
            ratingCount = 18
        ),
        Worker(
            id = "sample_worker_2",
            name = "Lakshmi",
            skill = "Cleaner",
            rate = 450,
            phone = "9000000002",
            lat = 12.9752,
            lng = 77.6068,
            available = true,
            ratingCount = 27
        ),
        Worker(
            id = "sample_worker_3",
            name = "Manjunath",
            skill = "Gardener",
            rate = 500,
            phone = "9000000003",
            lat = 12.9606,
            lng = 77.5801,
            available = false,
            ratingCount = 11
        ),
        Worker(
            id = "sample_worker_4",
            name = "Asha",
            skill = "Cook",
            rate = 650,
            phone = "9000000004",
            lat = 12.9867,
            lng = 77.5667,
            available = true,
            ratingCount = 34
        ),
        Worker(
            id = "sample_worker_5",
            name = "Suresh",
            skill = "Electrician",
            rate = 800,
            phone = "9000000005",
            lat = 12.9352,
            lng = 77.6245,
            available = false,
            ratingCount = 9
        )
    )
}
