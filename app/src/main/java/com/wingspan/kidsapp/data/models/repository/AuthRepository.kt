package com.wingspan.kidsapp.data.models.repository

import android.util.Log

import com.wingspan.kidsapp.data.models.LoginRequest
import com.wingspan.kidsapp.data.models.LoginResponse
import com.wingspan.kidsapp.data.models.RegisterRequest
import com.wingspan.kidsapp.data.models.ResponseData
import com.wingspan.kidsapp.data.models.networks.ApiServices
import com.wingspan.kidsapp.utils.Resource
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import retrofit2.Response

class AuthRepository @Inject constructor(
    private val apiService: ApiServices
) {

    /**
     * Common API call handler
     */
    private suspend inline fun <reified T : Any> safeApiCall(
        crossinline apiCall: suspend () -> Response<T>,
        errorKey: String = "message"
    ): Resource<T> {
        return try {
            val response = apiCall()

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Resource.Success(body)
                } else {
                    Resource.Error("Empty response body")
                }
            } else {
                val errorMsg = response.errorBody()?.let {
                    val errorStr = it.charStream().readText()
                    Log.e("API_ERROR", errorStr)
                    try {
                        JSONObject(errorStr).optString(errorKey, "Something went wrong")
                    } catch (e: Exception) {
                        "Something went wrong"
                    }
                } ?: "Something went wrong"

                Resource.Error(errorMsg)
            }
        } catch (e: Exception) {
            val errorMsg = when (e) {
                is SocketTimeoutException -> "Request timed out. Please try again."
                is UnknownHostException -> "No internet connection. Please check your network."
                is IOException -> "Network error. Please check your connection."
                else -> e.message ?: "Unexpected error occurred"
            }
            Log.e("API_CATCH", errorMsg)
            Resource.Error(errorMsg)
        }
    }

    // 🔹 LOGIN
    suspend fun login(request: LoginRequest): Resource<LoginResponse> =
        safeApiCall(
            apiCall = { apiService.login(request) },
            errorKey = "message"
        )

    // 🔹 REGISTRATION
    suspend fun registration(request: RegisterRequest): Resource<ResponseData> =
        safeApiCall(
            apiCall = { apiService.registration(request) },
            errorKey = "message"
        )
}
