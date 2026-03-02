package com.wingspan.kidsapp.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.wingspan.kidsapp.data.models.LoginRequest
import com.wingspan.kidsapp.data.models.LoginResponse
import com.wingspan.kidsapp.data.models.RegisterRequest
import com.wingspan.kidsapp.data.models.ResponseData
import com.wingspan.kidsapp.data.models.repository.AuthRepository
import com.wingspan.kidsapp.utils.Prefs
import com.wingspan.kidsapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val prefs: Prefs
) : ViewModel() {

    // Signup input variables
    var name by mutableStateOf("")
    var nameError by mutableStateOf<String?>(null)

    var email by mutableStateOf("")
    var emailError by mutableStateOf<String?>(null)

    var password by mutableStateOf("")
    var passwordError by mutableStateOf<String?>(null)

    // Login state
    var loginState by mutableStateOf<Resource<LoginResponse?>?>(null)
        private set

    // Registration state
    var registrationState by mutableStateOf<Resource<ResponseData?>?>(null)
        private set

    // 🔹 LOGIN
    fun login() {
        if (!loginValidate()) return

        viewModelScope.launch {
            loginState = Resource.Loading() // Loading indicator
            val request = LoginRequest(email, password)
            Log.d("LoginResponse", "${request}")
            val response = repository.login(request)
            Log.d("LoginResponse", response.toString())

            loginState = when (response) {
                is Resource.Success -> {
                    response.data?.let { userData ->
                        // Save user data and login status
                        prefs.saveLoginData(userData.data.id.toString(), userData.data.name.toString(),
                            userData.data.email.toString(),)
                        Log.d("LoginResponse", "User saved in prefs: $userData...${userData.data.id}")
                    }
                    Resource.Success(response.data)
                }

                is Resource.Error -> {
                    Log.d("LoginResponse", "Error: ${response.message}")
                    Resource.Error(response.message ?: "Login failed")
                }

                else -> Resource.Error("Unexpected error") // ✅ return a Resource here
            }

        }
    }




    // 🔹 REGISTRATION
    fun registration() {
        if (!validate()) return

        viewModelScope.launch {
            registrationState = Resource.Loading()
            val request = RegisterRequest(name, email, password)
            val response = repository.registration(request)

            registrationState = when (response) {
                is Resource.Success -> {
                    response.data?.let { userData ->

                        Log.d("Resistration", "User saved in prefs: ${response.data.message}")
                    }
                    Resource.Success(response.data)
                }

                is Resource.Error -> {
                    Log.d("Resistration", "Error: ${response.message}")
                    Resource.Error(response.message ?: "Login failed")
                }

                else -> Resource.Error("Unexpected error") // ✅ return a Resource here
            }

        }
    }

    // LOGIN validation
    fun loginValidate(): Boolean {
        var isValid = true

        if (email.isBlank()) {
            emailError = "Email cannot be empty"
            isValid = false
        } else {
            emailError = null
        }

        if (password.isBlank()) {
            passwordError = "Password cannot be empty"
            isValid = false
        } else {
            passwordError = null
        }

        return isValid
    }

    // REGISTRATION validation
    fun validate(): Boolean {
        var isValid = true

        if (name.isBlank()) {
            nameError = "Name cannot be empty"
            isValid = false
        } else {
            nameError = null
        }

        if (email.isBlank()) {
            emailError = "Email cannot be empty"
            isValid = false
        } else {
            emailError = null
        }

        if (password.isBlank()) {
            passwordError = "Password cannot be empty"
            isValid = false
        } else {
            passwordError = null
        }

        return isValid
    }
}
