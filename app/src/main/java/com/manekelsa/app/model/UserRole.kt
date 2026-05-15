package com.manekelsa.app.model

enum class UserRole(val wireName: String) {
    WORKER("worker"),
    EMPLOYER("employer");

    companion object {
        fun from(value: String?) = entries.firstOrNull { it.wireName == value } ?: EMPLOYER
    }
}
