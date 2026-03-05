package com.code.id.pokemoncodeid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code.id.pokemoncodeid.data.local.PreferenceManager
import com.code.id.pokemoncodeid.domain.model.UserEntity
import com.code.id.pokemoncodeid.domain.repository.IUserRepository
import com.code.id.pokemoncodeid.presentation.ui.auth.login.LoginUiState
import com.code.id.pokemoncodeid.presentation.ui.profile.ProfileUiState
import com.code.id.pokemoncodeid.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val iUserRepository: IUserRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {
    private val _registerResult = MutableSharedFlow<Boolean?>(replay = 0)
    val registerResult get() = _registerResult.asSharedFlow()

    private val _loginState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val loginState = _loginState.asStateFlow()

    private val _profileUiState =
        MutableStateFlow(ProfileUiState(username = preferenceManager.getUsername()))
    val profileUiState = _profileUiState.asStateFlow()

    private val _isLogin = MutableStateFlow(preferenceManager.isLoggedIn())
    val isLogin = _isLogin.asStateFlow()

    fun registerUser(userEntity: UserEntity) {
        viewModelScope.launch {
            val result = iUserRepository.registerUser(userEntity)
            _registerResult.emit(result)
        }
    }

    fun loginUser(username: String, password: String) {
        viewModelScope.launch {

            _loginState.value = LoginUiState.Loading

            val result = iUserRepository.loginUser(username, password)

            val newState = when (result) {

                is Resource.Success -> {
                    val user = result.data

                    if (user != null) {
                        preferenceManager.saveUserLogin(
                            userId = user.id,
                            username = user.userName
                        )
                        LoginUiState.Success
                    } else {
                        LoginUiState.Error("User data invalid")
                    }
                }

                is Resource.Error -> {
                    LoginUiState.Error(result.message)
                }

                else -> {
                    LoginUiState.Error("Unknown error")
                }
            }

            _loginState.value = newState
        }
    }

    fun resetState() {
        _loginState.value = LoginUiState.Idle
    }

    fun logout() {
        preferenceManager.logout()
    }
}