package com.manekelsa.app.model

data class AppUser(
    val name: String = "",
    val role: String = UserRole.EMPLOYER.wireName,
    val phone: String = ""
)
