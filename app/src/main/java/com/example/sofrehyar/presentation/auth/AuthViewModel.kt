package com.example.sofrehyar.presentation.auth

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sofrehyar.core.datastore.TokenManager
import com.example.sofrehyar.core.network.AuthApiService
import com.example.sofrehyar.core.network.ForgotPasswordRequest
import com.example.sofrehyar.core.network.LoginRequest
import com.example.sofrehyar.core.network.RegisterRequest
import com.example.sofrehyar.core.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.io.IOException

sealed class AuthUiState {
    object Idle : AuthUiState()
    object CheckingSession : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val message: String) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val authApiService: AuthApiService = RetrofitClient.createService(application, AuthApiService::class.java)
    private val tokenManager: TokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _forgotPasswordState = MutableStateFlow<ForgotPasswordState>(ForgotPasswordState.Idle)
    val forgotPasswordState: StateFlow<ForgotPasswordState> = _forgotPasswordState.asStateFlow()

    fun checkSavedSession() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.CheckingSession
            try {
                val token = tokenManager.tokenFlow.firstOrNull()
                if (token.isNullOrBlank()) {
                    _uiState.value = AuthUiState.Idle
                    return@launch
                }

                val response = authApiService.getMe()
                if (response.isSuccessful && response.body() != null) {
                    _uiState.value = AuthUiState.Success("نشست کاربر معتبر است.")
                } else if (response.code() == 401 || response.code() == 403) {
                    tokenManager.clearToken()
                    _uiState.value = AuthUiState.Idle
                } else {
                    _uiState.value = AuthUiState.Success("نشست حفظ شد.")
                }
            } catch (_: IOException) {
                val token = tokenManager.tokenFlow.firstOrNull()
                if (!token.isNullOrBlank()) {
                    _uiState.value = AuthUiState.Success("نشست آفلاین")
                } else {
                    _uiState.value = AuthUiState.Idle
                }
            } catch (_: Exception) {
                _uiState.value = AuthUiState.Idle
            }
        }
    }

    fun login(email: String, pass: String) {
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()

        if (trimmedEmail.isBlank() || trimmedPass.isBlank()) {
            _uiState.value = AuthUiState.Error("لطفاً ایمیل و رمز عبور را وارد کنید.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val response = authApiService.login(LoginRequest(email = trimmedEmail, password = trimmedPass))

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()
                    val token = body?.getEffectiveToken()
                    Log.d("AUTH_DEBUG", "Login success, token present=${!token.isNullOrBlank()}")
                    if (!token.isNullOrBlank()) {
                        tokenManager.saveToken(token)
                        _uiState.value = AuthUiState.Success("ورود موفقیت‌آمیز بود.")
                    } else {
                        _uiState.value = AuthUiState.Error("توکن احراز هویت از سرور دریافت نشد.")
                    }
                } else {
                    val errorMsg = when (response.code()) {
                        400, 422 -> "اطلاعات ارسالی نامعتبر است."
                        401 -> "ایمیل یا رمز عبور اشتباه است."
                        404 -> "کاربری با این مشخصات یافت نشد."
                        429 -> "تعداد تلاش‌ها بیش از حد مجاز است. لطفاً کمی بعد دوباره تلاش کنید."
                        500 -> "خطای داخلی سرور رخ داده است."
                        else -> "خطا در ورود: کد ${response.code()}"
                    }
                    _uiState.value = AuthUiState.Error(errorMsg)
                }
            } catch (_: IOException) {
                _uiState.value = AuthUiState.Error("خطا در برقراری ارتباط با سرور. اتصال اینترنت یا آدرس IP را بررسی کنید.")
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.localizedMessage ?: "خطای ناشناخته رخ داد.")
            }
        }
    }

    fun register(name: String, email: String, pass: String) {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()

        if (trimmedName.isBlank() || trimmedEmail.isBlank() || trimmedPass.isBlank()) {
            _uiState.value = AuthUiState.Error("لطفاً تمام فیلدها را وارد کنید.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val response = authApiService.register(
                    RegisterRequest(name = trimmedName, email = trimmedEmail, password = trimmedPass)
                )

                if (response.isSuccessful && response.body() != null) {
                    val directToken = response.body()?.getEffectiveToken()
                    if (!directToken.isNullOrBlank()) {
                        tokenManager.saveToken(directToken)
                        _uiState.value = AuthUiState.Success("ثبت‌نام با موفقیت انجام شد.")
                        return@launch
                    }

                    // بک‌اند در POST /auth/register فقط پروفایل برمی‌گرداند؛ برای دریافت توکن بلافاصله لاگین می‌کنیم
                    val loginResponse = authApiService.login(
                        LoginRequest(email = trimmedEmail, password = trimmedPass)
                    )
                    val loginToken = loginResponse.body()?.getEffectiveToken()
                    if (loginResponse.isSuccessful && !loginToken.isNullOrBlank()) {
                        tokenManager.saveToken(loginToken)
                        _uiState.value = AuthUiState.Success("ثبت‌نام با موفقیت انجام شد.")
                    } else {
                        _uiState.value = AuthUiState.Error("ثبت‌نام انجام شد، لطفاً با ایمیل و رمز عبور وارد شوید.")
                    }
                } else {
                    val errorMsg = when (response.code()) {
                        400, 422 -> "اطلاعات ارسالی نامعتبر است."
                        409 -> "این ایمیل قبلاً در سیستم ثبت شده است."
                        429 -> "تعداد تلاش‌ها بیش از حد مجاز است. لطفاً کمی بعد دوباره تلاش کنید."
                        500 -> "خطای داخلی سرور در ثبت‌نام."
                        else -> "خطا در ثبت‌نام: کد ${response.code()}"
                    }
                    _uiState.value = AuthUiState.Error(errorMsg)
                }
            } catch (_: IOException) {
                _uiState.value = AuthUiState.Error("عدم دسترسی به سرور. اتصال به شبکه را بررسی کنید.")
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.localizedMessage ?: "خطای ناشناخته رخ داد.")
            }
        }
    }

    fun forgotPassword(email: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank()) {
            _forgotPasswordState.value = ForgotPasswordState.Error("ایمیل را وارد کن")
            return
        }

        viewModelScope.launch {
            _forgotPasswordState.value = ForgotPasswordState.Loading
            try {
                val response = authApiService.forgotPassword(ForgotPasswordRequest(email = trimmedEmail))
                if (response.isSuccessful) {
                    _forgotPasswordState.value = ForgotPasswordState.Sent
                } else {
                    val msg = when (response.code()) {
                        422 -> "فرمت ایمیل نامعتبر است."
                        429 -> "تعداد درخواست بیش از حد مجاز است. چند دقیقه صبر کنید."
                        else -> "خطا در ارسال درخواست (کد ${response.code()})"
                    }
                    _forgotPasswordState.value = ForgotPasswordState.Error(msg)
                }
            } catch (_: IOException) {
                _forgotPasswordState.value = ForgotPasswordState.Error("عدم دسترسی به سرور. اتصال شبکه را بررسی کنید.")
            } catch (e: Exception) {
                _forgotPasswordState.value = ForgotPasswordState.Error(e.localizedMessage ?: "خطای ناشناخته رخ داد.")
            }
        }
    }

    fun resetForgotPasswordState() {
        _forgotPasswordState.value = ForgotPasswordState.Idle
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
