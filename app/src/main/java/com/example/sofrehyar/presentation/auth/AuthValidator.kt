package com.example.sofrehyar.presentation.auth

object AuthValidator {
    const val MIN_PASSWORD = 8

    fun email(v: String): String? = when {
        v.isBlank() -> "ایمیل را وارد کن"
        !android.util.Patterns.EMAIL_ADDRESS.matcher(v.trim()).matches() -> "فرمت ایمیل درست نیست"
        else -> null
    }

    fun loginPassword(v: String): String? = if (v.isEmpty()) "رمز عبور را وارد کن" else null

    fun newPassword(v: String): String? = when {
        v.isEmpty() -> "رمز عبور را وارد کن"
        v.length < MIN_PASSWORD -> "رمز عبور باید حداقل ۸ کاراکتر باشد"
        else -> null
    }

    fun confirmPassword(password: String, confirm: String): String? = when {
        confirm.isEmpty() -> "تکرار رمز عبور را وارد کن"
        confirm != password -> "رمز عبور و تکرار آن یکسان نیست"
        else -> null
    }

    fun name(v: String): String? = if (v.isBlank()) "نام را وارد کن" else null
}