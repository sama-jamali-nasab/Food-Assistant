package com.example.sofrehyar.core.network

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("username")
    val username: String = email
)

data class RegisterRequest(
    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("username")
    val username: String = email
)

data class AuthResponse(
    @SerializedName("access_token")
    val accessToken: String? = null,

    @SerializedName("token")
    val token: String? = null,

    @SerializedName("token_type")
    val tokenType: String? = "bearer",

    @SerializedName("message")
    val message: String? = null
) {
    fun getEffectiveToken(): String? = accessToken ?: token
}

data class UserProfileResponse(
    @SerializedName("id")
    val id: Any? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("email")
    val email: String? = null
)

data class ForgotPasswordRequest(
    @SerializedName("email")
    val email: String
)

data class ForgotPasswordResponse(
    @SerializedName("message")
    val message: String,

    @SerializedName("reset_token")
    val resetToken: String? = null
)

data class ResetPasswordRequest(
    @SerializedName("token")
    val token: String,

    @SerializedName("new_password")
    val newPassword: String
)

data class MessageResponse(
    @SerializedName("message")
    val message: String
)
