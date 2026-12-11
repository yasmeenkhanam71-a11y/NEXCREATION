package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.UserEntity
import com.example.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isForgotPassMode: Boolean = false
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    val currentUser: StateFlow<UserEntity?> = authRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _appDarkMode = MutableStateFlow(true) // Dark Blue & White 3D NEXARVIS Command-Centre theme by default
    val appDarkMode: StateFlow<Boolean> = _appDarkMode.asStateFlow()

    private val _isSessionChecked = MutableStateFlow(false)
    val isSessionChecked: StateFlow<Boolean> = _isSessionChecked.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                authRepository.autoLoginDefaultUser()
            } finally {
                _isSessionChecked.value = true
            }
        }
    }

    fun toggleDarkMode() {
        val newMode = !_appDarkMode.value
        _appDarkMode.value = newMode
        val user = currentUser.value
        if (user != null) {
            viewModelScope.launch {
                authRepository.updateProfile(
                    name = user.name,
                    phone = user.phone,
                    preferredSubject = user.preferredSubject,
                    studyLevel = user.studyLevel,
                    darkMode = newMode,
                    voicePitch = user.voicePitch,
                    voiceSpeed = user.voiceSpeed
                )
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        _appDarkMode.value = enabled
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val res = authRepository.login(email, pass)
            if (res.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = null)
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = res.exceptionOrNull()?.message ?: "Login failed"
                )
            }
        }
    }

    fun signUp(name: String, email: String, phone: String, pass: String, role: String = "user") {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val res = authRepository.signUp(name, email, phone, pass, role)
            if (res.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = null)
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = res.exceptionOrNull()?.message ?: "Sign up failed"
                )
            }
        }
    }

    fun googleSignIn(name: String = "Google User", email: String = "", avatarUrl: String = "") {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val res = authRepository.googleSignIn(name, email, avatarUrl)
            if (res.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = null)
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = res.exceptionOrNull()?.message ?: "Google Sign-In failed"
                )
            }
        }
    }

    fun appleSignIn(
        name: String = "Apple User",
        email: String = "user@privaterelay.appleid.com",
        appleId: String = ""
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val res = authRepository.appleSignIn(name, email, appleId)
            if (res.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = null)
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = res.exceptionOrNull()?.message ?: "Apple Sign-In failed"
                )
            }
        }
    }

    fun hasActiveSession(): Boolean = authRepository.hasActiveSession()

    fun getRememberedAccountHint(): Pair<String, String> = authRepository.getRememberedAccountHint()

    fun getRecognizedDeviceAccounts(): List<com.example.auth.RecognizedDeviceAccount> =
        authRepository.getRecognizedDeviceAccounts()

    fun resetPassword(email: String, newPass: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val res = authRepository.resetPassword(email, newPass)
            if (res.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = "Password reset successfully. Please login.",
                    isForgotPassMode = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = res.exceptionOrNull()?.message ?: "Password reset failed"
                )
            }
        }
    }

    fun updateProfile(
        name: String,
        phone: String,
        preferredSubject: String,
        studyLevel: String,
        darkMode: Boolean,
        voicePitch: Float,
        voiceSpeed: Float
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val res = authRepository.updateProfile(
                name, phone, preferredSubject, studyLevel, darkMode, voicePitch, voiceSpeed
            )
            if (res.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = "Profile updated successfully"
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = res.exceptionOrNull()?.message ?: "Profile update failed"
                )
            }
        }
    }

    fun logout() {
        authRepository.logout()
    }

    val chatMessageCountInCycle: StateFlow<Int> = authRepository.chatMessageCountInCycle

    suspend fun deductCredit(amount: Int = 1): Boolean {
        return authRepository.deductCredit(amount)
    }

    suspend fun recordChatMessageAndDeductCredit(): Triple<Boolean, Boolean, Int> {
        return authRepository.recordChatMessageAndDeductCredit()
    }

    fun hasAvailableCredits(): Boolean {
        return authRepository.hasAvailableCredits()
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun setForgotPassMode(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(isForgotPassMode = enabled, errorMessage = null)
    }

    fun upgradeToUnlimited(
        planName: String,
        transactionRef: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val res = authRepository.upgradeUserToUnlimited(planName, transactionRef)
            if (res.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = "Congratulations! $planName successfully activated!"
                )
                onResult(true, "Upgrade activated successfully!")
            } else {
                val err = res.exceptionOrNull()?.message ?: "Upgrade failed. Please verify payment details."
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err
                )
                onResult(false, err)
            }
        }
    }

    fun isSecretVipConfigured(): Boolean = authRepository.isSecretVipConfigured()

    fun isEnvSecretVipConfigured(): Boolean = authRepository.isEnvSecretVipConfigured()

    fun activateFirstRunSecretVip(
        email: String,
        password: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val res = authRepository.activateFirstRunSecretVip(email, password)
            if (res.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = "Lifetime Secret VIP activated! Unlimited access unlocked."
                )
                onResult(true, "Lifetime Secret VIP activated! Unlimited access unlocked.")
            } else {
                val err = res.exceptionOrNull()?.message ?: "Could not activate Secret VIP."
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = err)
                onResult(false, err)
            }
        }
    }

    fun activateSecretFreeUpgrade(onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        onResult(false, "Sign in with your Secret VIP email & password or verify a payment reference.")
    }

    fun getTrialStatus(): com.example.data.repository.UserTrialStatus {
        return authRepository.getTrialStatus(currentUser.value)
    }
}
