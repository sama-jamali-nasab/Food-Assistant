package com.example.sofrehyar.core.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {

    // ثبت‌نام: /auth/register
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    // ورود: /auth/login
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    // دریافت اطلاعات کاربر لاگین‌شده: /auth/me
    @GET("auth/me")
    suspend fun getMe(): Response<UserProfileResponse>

    // فراموشی رمز عبور: /auth/forgot-password
    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<ForgotPasswordResponse>

    // بازنشانی رمز عبور: /auth/reset-password
    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<MessageResponse>
}
