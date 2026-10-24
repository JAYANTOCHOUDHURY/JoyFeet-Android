package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Remote authentication client. Email delivery and OTP verification happen on the server;
 * this Android client never generates, stores, or displays a real OTP.
 */
class AuthApi(
    private val baseUrl: String = BuildConfig.AUTH_API_BASE_URL,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .build()
) {
    suspend fun requestSignupOtp(email: String) {
        post("api/v1/auth/signup/request-otp/", JSONObject().put("email", cleanEmail(email)))
    }

    /** Returns a short-lived server verification token, or null for an invalid/expired OTP. */
    suspend fun verifySignupOtp(email: String, code: String): String? =
        verifyCode("api/v1/auth/signup/verify-otp/", email, code, "verification_token")

    suspend fun completeSignup(email: String, password: String, verificationToken: String) {
        post(
            "api/v1/auth/signup/complete/",
            JSONObject()
                .put("email", cleanEmail(email))
                .put("password", password)
                .put("verification_token", verificationToken)
        )
    }

    /** Returns false only for invalid credentials; network/server failures are surfaced as exceptions. */
    suspend fun login(email: String, password: String): Boolean {
        return try {
            post(
                "api/v1/auth/login/",
                JSONObject().put("email", cleanEmail(email)).put("password", password)
            )
            true
        } catch (error: AuthApiException) {
            if (error.statusCode == 401) false else throw error
        }
    }

    suspend fun requestPasswordReset(email: String) {
        post("api/v1/auth/password-reset/request/", JSONObject().put("email", cleanEmail(email)))
    }

    suspend fun verifyPasswordResetOtp(email: String, code: String): String? =
        verifyCode("api/v1/auth/password-reset/verify/", email, code, "reset_token")

    suspend fun completePasswordReset(email: String, newPassword: String, resetToken: String) {
        post(
            "api/v1/auth/password-reset/complete/",
            JSONObject()
                .put("email", cleanEmail(email))
                .put("new_password", newPassword)
                .put("reset_token", resetToken)
        )
    }

    private suspend fun verifyCode(path: String, email: String, code: String, tokenField: String): String? {
        return try {
            post(path, JSONObject().put("email", cleanEmail(email)).put("code", code.trim()))
                .optString(tokenField)
                .takeIf { it.isNotBlank() }
        } catch (error: AuthApiException) {
            if (error.statusCode == 400) null else throw error
        }
    }

    private suspend fun post(path: String, payload: JSONObject): JSONObject = withContext(Dispatchers.IO) {
        val root = baseUrl.trim().trimEnd('/')
        if (root.isBlank() || root.contains("YOUR_API") || root.contains("REPLACE_ME")) {
            throw AuthApiException("The authentication server URL is not configured. Set AUTH_API_BASE_URL and rebuild the app.")
        }
        val url = "$root/${path.trimStart('/')}"
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        val response = try {
            client.newCall(request).execute()
        } catch (error: IOException) {
            throw AuthApiException(
                "Can't reach JoyFeet's authentication server. Check your internet connection and confirm the backend is running.",
                cause = error
            )
        }

        response.use { result ->
            val bodyText = result.body?.string().orEmpty()
            val json = try {
                if (bodyText.isBlank()) JSONObject() else JSONObject(bodyText)
            } catch (_: Exception) {
                JSONObject()
            }
            if (!result.isSuccessful) {
                val detail = json.optString("detail").takeIf { it.isNotBlank() }
                    ?: "Authentication request failed (HTTP ${result.code})."
                throw AuthApiException(detail, result.code)
            }
            json
        }
    }

    private fun cleanEmail(email: String): String = email.trim().lowercase()
}

class AuthApiException(
    override val message: String,
    val statusCode: Int? = null,
    cause: Throwable? = null
) : Exception(message, cause)
