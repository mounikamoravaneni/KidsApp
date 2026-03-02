package com.wingspan.kidsapp.data.models.repository

import android.util.Log
import com.wingspan.kidsapp.data.models.HabitIdRequest
import com.wingspan.kidsapp.data.models.HabitResponse
import com.wingspan.kidsapp.data.models.HabitTrackingRequest
import com.wingspan.kidsapp.data.models.HabitTrackingResponse
import com.wingspan.kidsapp.data.models.ResponseData
import com.wingspan.kidsapp.data.models.networks.ApiServices
import com.wingspan.kidsapp.utils.Prefs
import com.wingspan.kidsapp.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

class CalenderRepository @Inject constructor(var api: ApiServices,var prefs: Prefs) {


    //  get all habits
    fun getallHabits(parentId:String): Flow<Resource<HabitResponse>> =
        safeApiCall(
            apiCall = { api.getHabits(parentid = parentId) },
            errorKey = "message"
        )

    fun addHabitsToKid(request:HabitTrackingRequest): Flow<Resource<HabitTrackingResponse>> =
        safeApiCall(
            apiCall = { api.addHabitToKid(request) },
            errorKey = "message"
        )
    fun getKidHabit(Kid:String,month:String,year:String): Flow<Resource<List<HabitTrackingResponse>>> =
        safeApiCall(
            apiCall = { api.getMonthlyHabit(Kid,year,month) },
            errorKey = "message"
        )

    fun deleteHabit(ids:List<String>): Flow<Resource<ResponseData>> =
        safeApiCall(
            apiCall = { api.deleteHabit(HabitIdRequest(ids)) },
            errorKey = "message"
        )


    /**
     * Common API call handler
     */

    private inline fun <reified T : Any> safeApiCall(
        crossinline apiCall: suspend () -> Response<T>,
        errorKey: String = "message"
    ): Flow<Resource<T>> = flow {

        emit(Resource.Loading())

        val response = apiCall()

        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                emit(Resource.Success(body))
            } else {
                emit(Resource.Error("Empty response body"))
            }
        } else {
            val errorMsg = response.errorBody()?.let {
                val errorStr = it.charStream().readText()
                Log.e("API_ERROR", errorStr)

                try {
                    val json = JSONObject(errorStr)

                    // Priority-based error resolution
                    when {
                        json.has("telegramError") -> json.optString("telegramError")
                        json.has("error") -> json.optString("error")
                        json.has(errorKey) -> json.optString(errorKey)
                        else -> "Something went wrong"
                    }
                } catch (e: Exception) {
                    "Something went wrong"
                }
            } ?: "Something went wrong"
            emit(Resource.Error(errorMsg))
        }

    }.catch { e ->
        val errorMsg = when (e) {
            is SocketTimeoutException ->
                "Request timed out. Please try again."
            is UnknownHostException ->
                "No internet connection. Please check your network."
            is IOException ->
                "Network error. Please check your connection."
            else ->
                e.message ?: "Unexpected error occurred"
        }

        Log.e("API_CATCH", errorMsg)
        emit(Resource.Error(errorMsg))

    }.flowOn(Dispatchers.IO)
}