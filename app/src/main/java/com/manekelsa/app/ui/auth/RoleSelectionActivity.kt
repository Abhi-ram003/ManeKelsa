package com.manekelsa.app.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.manekelsa.app.databinding.ActivityRoleSelectionBinding
import com.manekelsa.app.model.UserRole
import com.manekelsa.app.util.LanguageUtils

class RoleSelectionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRoleSelectionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoleSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.languageButton.text = LanguageUtils.buttonText()
        binding.languageButton.setOnClickListener { LanguageUtils.toggleLanguage() }
        binding.workerButton.setOnClickListener { openLogin(UserRole.WORKER) }
        binding.employerButton.setOnClickListener { openLogin(UserRole.EMPLOYER) }
    }

    private fun openLogin(role: UserRole) {
        startActivity(
            Intent(this, LoginActivity::class.java)
                .putExtra(LoginActivity.EXTRA_ROLE, role.wireName)
        )
    }
}
