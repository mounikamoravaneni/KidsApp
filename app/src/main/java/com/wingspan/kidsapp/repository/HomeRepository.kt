package com.wingspan.kidsapp.repository

import android.util.Log
import com.wingspan.kidsapp.models.AddHabitRequest
import com.wingspan.kidsapp.models.ApiResponse
import com.wingspan.kidsapp.models.ApiResponse1
import com.wingspan.kidsapp.models.HabitResponse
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
    suspend fun <T> safeApiCall(
        apiCall: suspend () -> Response<T>,
        errorKey: String
    ): Resource<T> {

        return try {
            val response = apiCall()

            if (response.isSuccessful) {
                response.body()?.let {
                    Resource.Success(it)
                } ?: Resource.Error("Empty body")
            } else {
                Resource.Error(response.errorBody()?.string() ?: "Unknown error")
            }

        } catch (e: Exception) {
            Resource.Error(e.message ?: "Something went wrong")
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
    suspend fun addHabit(habitName:String): Resource<ResponseData> =
        safeApiCall(
            apiCall = { apiService.addHabit(AddHabitRequest(habitName)) },
            errorKey = "message"
        )
    suspend fun deleteKidSubject(kidId: String,SubjectId:String): Resource<ResponseData> =
        safeApiCall(
            apiCall = { apiService.deleteKidSubject(kidId,SubjectId) },
            errorKey = "message"
        )


}
