package com.wingspan.kidsapp.data.models.repository

import com.wingspan.kidsapp.data.models.AddHabitRequest
import com.wingspan.kidsapp.data.models.ApiResponse
import com.wingspan.kidsapp.data.models.KidRequest
import com.wingspan.kidsapp.data.models.ResponseData
import com.wingspan.kidsapp.data.models.UserResponse
import com.wingspan.kidsapp.data.models.networks.ApiServices
import com.wingspan.kidsapp.utils.Resource
import retrofit2.Response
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
    suspend fun addHabit(habitName: String, parentId: String): Resource<ResponseData> =
        safeApiCall(
            apiCall = { apiService.addHabit(AddHabitRequest(habitName,parentId)) },
            errorKey = "message"
        )
    suspend fun deleteKidSubject(kidId: String,SubjectId:String): Resource<ResponseData> =
        safeApiCall(
            apiCall = { apiService.deleteKidSubject(kidId,SubjectId) },
            errorKey = "message"
        )


}
