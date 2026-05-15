package com.manekelsa.app.ui.worker

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manekelsa.app.data.AuthRepository
import com.manekelsa.app.data.WorkerRepository
import com.manekelsa.app.model.Worker
import com.manekelsa.app.model.WorkerReview
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class WorkerViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val workerRepository: WorkerRepository = WorkerRepository()
) : ViewModel() {
    private val _worker = MutableLiveData<Worker?>()
    val worker: LiveData<Worker?> = _worker

    fun load() {
        val uid = authRepository.currentUserId ?: return
        viewModelScope.launch {
            _worker.value = workerRepository.getWorker(uid)
        }
    }

    fun save(worker: Worker, onResult: (Result<Unit>) -> Unit) {
        val uid = authRepository.currentUserId ?: return onResult(Result.failure(IllegalStateException("Not signed in")))
        viewModelScope.launch {
            runCatching { workerRepository.saveWorker(uid, worker) }.also(onResult)
        }
    }

    fun setAvailability(available: Boolean, onResult: (Result<Unit>) -> Unit) {
        val uid = authRepository.currentUserId ?: return onResult(Result.failure(IllegalStateException("Not signed in")))
        viewModelScope.launch {
            runCatching { workerRepository.setAvailability(uid, available) }
                .onSuccess { _worker.value = _worker.value?.copy(available = available) }
                .also(onResult)
        }
    }

    fun observeMyReviews(onReviews: (List<WorkerReview>) -> Unit) {
        val uid = authRepository.currentUserId ?: return onReviews(emptyList())
        viewModelScope.launch {
            workerRepository.observeReviews(uid)
                .catch { onReviews(emptyList()) }
                .collectLatest { onReviews(it) }
        }
    }

    fun logout() = authRepository.logout()
}
