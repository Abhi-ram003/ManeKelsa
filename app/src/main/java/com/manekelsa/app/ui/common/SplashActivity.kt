package com.manekelsa.app.ui.common

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.manekelsa.app.data.AuthRepository
import com.manekelsa.app.databinding.ActivitySplashBinding
import com.manekelsa.app.model.UserRole
import com.manekelsa.app.ui.auth.RoleSelectionActivity
import com.manekelsa.app.ui.employer.EmployerHomeActivity
import com.manekelsa.app.ui.worker.WorkerDashboardActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {
    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ActivitySplashBinding.inflate(layoutInflater).root)

        lifecycleScope.launch {
            delay(700)
            val uid = authRepository.currentUserId
            if (uid == null) {
                startActivity(Intent(this@SplashActivity, RoleSelectionActivity::class.java))
            } else {
                val role = runCatching { authRepository.getRole(uid) }.getOrDefault(UserRole.EMPLOYER)
                val target = if (role == UserRole.WORKER) WorkerDashboardActivity::class.java else EmployerHomeActivity::class.java
                startActivity(Intent(this@SplashActivity, target))
            }
            finish()
        }
    }
}
