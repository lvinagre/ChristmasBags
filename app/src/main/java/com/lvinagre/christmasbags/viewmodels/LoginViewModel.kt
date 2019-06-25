package com.lvinagre.christmasbags.viewmodels

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.lvinagre.christmasbags.services.DatabaseService


class LoginViewModel() : ViewModel() {
    private var enabled: MutableLiveData<Boolean>
    private var username: MutableLiveData<String>
    private var email: MutableLiveData<String>
    private val errorMessage: MutableLiveData<String>

    init {
        enabled = MutableLiveData()
        username = MutableLiveData()
        email = MutableLiveData()
        errorMessage = MutableLiveData()
        isAppEnabled()
    }

    fun getEnabled(): LiveData<Boolean> = enabled

    fun getUsername(): LiveData<String> = username

    fun getEmail(): LiveData<String> = email

    fun getErrorMessage(): LiveData<String> = errorMessage

    // Sets the current user info into the ViewModel
    // ================================================================================================================================================
    fun setCurrentUser(usernameParam: String?, emailParam: String?) {
        usernameParam?.let {
            username.value = it
        }

        emailParam?.let {
            email.value  = it
        }
    }
    // ================================================================================================================================================

    // Check if user inserted a valid name
    // ================================================================================================================================================
    fun validName(): Boolean = username.value
        ?.let {
            return it.isNotEmpty()
        } ?: false
    // ================================================================================================================================================

    // Check if user inserted a valid email
    // ================================================================================================================================================
    fun validEmail(): Boolean = email.value
        ?.let {
            return it.isNotEmpty() && it.matches(Patterns.EMAIL_ADDRESS.toRegex())
        } ?: false
    // ================================================================================================================================================

    // Check if app is enabled (christmas period)
    // ================================================================================================================================================
    fun isAppEnabled() = DatabaseService
        .getAppEnabled()
        .addOnCompleteListener {
            enabled.postValue(it.result?.get(DatabaseService.db_config_general_enabled).toString().toBoolean())
        }
        .addOnFailureListener {
            errorMessage.postValue(it.message)
        }
    // ================================================================================================================================================
}