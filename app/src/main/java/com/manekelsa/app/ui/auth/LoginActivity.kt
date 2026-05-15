package com.manekelsa.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.manekelsa.app.R
import com.manekelsa.app.databinding.ActivityLoginBinding
import com.manekelsa.app.model.UserRole
import com.manekelsa.app.ui.employer.EmployerHomeActivity
import com.manekelsa.app.ui.worker.WorkerDashboardActivity
import com.manekelsa.app.util.LanguageUtils

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var selectedRole: UserRole
    private var registerMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        selectedRole = UserRole.from(intent.getStringExtra(EXTRA_ROLE))
        binding.roleGroup.visibility = View.GONE
        binding.languageButton.text = LanguageUtils.buttonText()
        binding.languageButton.setOnClickListener { LanguageUtils.toggleLanguage() }
        showLoginMode()

        binding.loginButton.setOnClickListener {
            if (registerMode) showLoginMode() else submit(isRegister = false)
        }
        binding.registerButton.setOnClickListener {
            if (registerMode) submit(isRegister = true) else showRegisterMode()
        }
    }

    private fun showLoginMode() {
        registerMode = false
        binding.nameLayout.visibility = View.GONE
        binding.phoneLayout.visibility = View.GONE
        binding.emailLayout.visibility = View.VISIBLE
        binding.passwordLayout.visibility = View.VISIBLE
        binding.loginTitle.text = getString(
            if (selectedRole == UserRole.WORKER) R.string.worker_login_title else R.string.employer_login_title
        )
        binding.loginButton.text = getString(R.string.login)
        binding.registerButton.text = getString(R.string.register)
    }

    private fun showRegisterMode() {
        registerMode = true
        binding.nameLayout.visibility = View.VISIBLE
        binding.emailLayout.visibility = View.VISIBLE
        binding.passwordLayout.visibility = View.VISIBLE
        binding.phoneLayout.visibility = View.VISIBLE
        binding.loginTitle.text = getString(
            if (selectedRole == UserRole.WORKER) R.string.worker_register_title else R.string.employer_register_title
        )
        binding.loginButton.text = getString(R.string.back_to_login)
        binding.registerButton.text = getString(R.string.create_account)
    }

    private fun submit(isRegister: Boolean) {
        val name = binding.nameInput.text?.toString().orEmpty().trim()
        val email = binding.emailInput.text?.toString().orEmpty().trim()
        val password = binding.passwordInput.text?.toString().orEmpty()
        val phone = binding.phoneInput.text?.toString().orEmpty().trim()

        if (email.isBlank() || password.length < 6 || (isRegister && (name.isBlank() || phone.isBlank()))) {
            Toast.makeText(this, R.string.enter_valid_details, Toast.LENGTH_LONG).show()
            return
        }

        setAuthButtonsEnabled(false)

        val callback: (Result<UserRole>) -> Unit = { result ->
            setAuthButtonsEnabled(true)
            result.onSuccess(::routeToRole)
                .onFailure { Toast.makeText(this, it.localizedMessage, Toast.LENGTH_LONG).show() }
        }

        if (isRegister) viewModel.register(name, email, password, phone, selectedRole, callback)
        else viewModel.login(email, password, selectedRole, callback)
    }

    private fun setAuthButtonsEnabled(enabled: Boolean) {
        binding.loginButton.isEnabled = enabled
        binding.registerButton.isEnabled = enabled
    }

    private fun routeToRole(role: UserRole) {
        val target = if (role == UserRole.WORKER) WorkerDashboardActivity::class.java else EmployerHomeActivity::class.java
        startActivity(Intent(this, target))
        finish()
    }

    companion object {
        const val EXTRA_ROLE = "extra_role"
    }
}
