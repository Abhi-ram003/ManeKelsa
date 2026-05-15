package com.manekelsa.app.data

import android.content.Context
import com.manekelsa.app.ManeKelsaApp
import com.manekelsa.app.local.LocalUserEntity
import com.manekelsa.app.local.ManeKelsaDatabase
import com.manekelsa.app.model.UserRole
import java.util.UUID

class AuthRepository(
    context: Context = ManeKelsaApp.appContext
) {
    private val userDao = ManeKelsaDatabase.get(context).userDao()
    private val prefs = context.getSharedPreferences("mane_kelsa_auth", Context.MODE_PRIVATE)

    val currentUserId: String?
        get() = prefs.getString(KEY_UID, null)

    suspend fun register(
        name: String,
        email: String,
        password: String,
        phone: String,
        role: UserRole
    ): String {
        val normalizedEmail = email.trim().lowercase()
        require(userDao.findByEmail(normalizedEmail) == null) { "Account already exists. Please login." }
        val uid = UUID.randomUUID().toString()
        userDao.insert(
            LocalUserEntity(
                uid = uid,
                name = name,
                email = normalizedEmail,
                password = password,
                phone = phone,
                role = role.wireName
            )
        )
        saveSession(uid)
        return uid
    }

    suspend fun login(email: String, password: String): String {
        val user = userDao.findByEmail(email.trim().lowercase())
        require(user != null && user.password == password) { "Invalid email or password." }
        saveSession(user.uid)
        return user.uid
    }

    suspend fun saveRole(uid: String, role: UserRole) {
        userDao.updateRole(uid, role.wireName)
    }

    suspend fun signInWithGoogle(idToken: String, role: UserRole): String {
        val uid = "google_${idToken.hashCode()}"
        val existing = userDao.findById(uid)
        if (existing == null) {
            userDao.insert(
                LocalUserEntity(
                    uid = uid,
                    name = "Google User",
                    email = "$uid@google.local",
                    password = "",
                    phone = "",
                    role = role.wireName
                )
            )
        } else {
            userDao.updateRole(uid, role.wireName)
        }
        saveSession(uid)
        return uid
    }

    suspend fun getRole(uid: String): UserRole {
        return UserRole.from(userDao.findById(uid)?.role)
    }

    fun logout() {
        prefs.edit().remove(KEY_UID).apply()
    }

    private fun saveSession(uid: String) {
        prefs.edit().putString(KEY_UID, uid).apply()
    }

    companion object {
        private const val KEY_UID = "uid"
    }
}
