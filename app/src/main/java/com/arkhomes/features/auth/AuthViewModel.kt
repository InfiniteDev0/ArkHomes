package com.arkhomes.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arkhomes.core.data.local.preferences.AppPreferences
import com.arkhomes.core.data.remote.api.ArkHomesApiService
import com.arkhomes.core.data.remote.dto.AuthRequest
import com.arkhomes.core.data.remote.dto.RegisterRequest
import com.arkhomes.core.domain.model.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val api: ArkHomesApiService,
    private val prefs: AppPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = api.login(AuthRequest(email.trim(), password))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    prefs.saveAuthToken(body.token)
                    prefs.saveUserId(body.userId)
                    _uiState.value = AuthUiState(isSuccess = true)
                } else {
                    _uiState.value = AuthUiState(error = "Invalid credentials. Please try again.")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = "Connection failed. Check your internet.")
            }
        }
    }

    fun register(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        role: UserRole = UserRole.TENANT
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = api.register(
                    RegisterRequest(
                        firstName = firstName.trim(),
                        lastName = lastName.trim(),
                        email = email.trim(),
                        password = password,
                        role = role.name
                    )
                )
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    prefs.saveAuthToken(body.token)
                    prefs.saveUserId(body.userId)
                    prefs.saveUserRole(role.name)
                    _uiState.value = AuthUiState(isSuccess = true)
                } else {
                    _uiState.value = AuthUiState(error = "Registration failed. Please try again.")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = "Connection failed. Check your internet.")
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
