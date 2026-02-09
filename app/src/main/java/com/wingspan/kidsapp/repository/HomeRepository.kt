package com.wingspan.kidsapp.repository

import android.util.Log
import com.wingspan.kidsapp.models.AddSubjectRequest
import com.wingspan.kidsapp.models.ApiResponse
import com.wingspan.kidsapp.models.ApiResponse1
import com.wingspan.kidsapp.models.KidRequest
import com.wingspan.kidsapp.models.KidResponse
import com.wingspan.kidsapp.models.LoginRequest
import com.wingspan.kidsapp.models.LoginResponse
import com.wingspan.kidsapp.models.RegisterRequest
import com.wingspan.kidsapp.models.ResponseData
import com.wingspan.kidsapp.models.UserResponse
import com.wingspan.kidsapp.networks.ApiServices
import com.wingspan.kidsapp.utils.Resource
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

class HomeRepository@Inject constructor(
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


    suspend fun postKid(request: KidRequest): Resource<ApiResponse> =
        safeApiCall(
            apiCall = { apiService.postKids(request) },
            errorKey = "message"
        )

    // 🔹 getkid
    suspend fun getAllKids(parentId: String): Resource<UserResponse> =
        safeApiCall(
            apiCall = { apiService.getKidsByParent(parentId) },
            errorKey = "message"
        )

    // 🔹 delete
    suspend fun deleteKid(kidId: String): Resource<ResponseData> =
        safeApiCall(
            apiCall = { apiService.deleteKid(kidId) },
            errorKey = "message"
        )

    //get subjects from kids
    suspend fun getSubjectsBYKids(kidId: String): Resource<ApiResponse1> =
        safeApiCall(
            apiCall = { apiService.getSubjectsByKids(kidId) },
            errorKey = "message"
        )
    //add subjectbyKid
    //get subjects from kids
    suspend fun addSubjectsBYKids(kidId: String,subjectName:String): Resource<ResponseData> =
        safeApiCall(
            apiCall = { apiService.addSubjectsByKids(kidId,AddSubjectRequest(subjectName)) },
            errorKey = "message"
        )
    suspend fun deleteKidSubject(kidId: String,SubjectId:String): Resource<ResponseData> =
        safeApiCall(
            apiCall = { apiService.deleteKidSubject(kidId,SubjectId) },
            errorKey = "message"
        )
}
