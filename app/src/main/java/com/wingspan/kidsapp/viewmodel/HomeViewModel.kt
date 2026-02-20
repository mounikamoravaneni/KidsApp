package com.wingspan.kidsapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wingspan.kidsapp.models.ApiResponse
import com.wingspan.kidsapp.models.ApiResponse1
import com.wingspan.kidsapp.models.KidRequest
import com.wingspan.kidsapp.models.KidResponse
import com.wingspan.kidsapp.models.RegisterRequest
import com.wingspan.kidsapp.models.ResponseData
import com.wingspan.kidsapp.models.UserResponse
import com.wingspan.kidsapp.repository.AuthRepository
import com.wingspan.kidsapp.repository.HomeRepository
import com.wingspan.kidsapp.utils.Prefs
import com.wingspan.kidsapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: HomeRepository,
                                           private val prefs: Prefs): ViewModel(){

    private val _addKidState = MutableStateFlow<Resource<ApiResponse>?>(null)
    val addKidState: StateFlow<Resource<ApiResponse>?> = _addKidState

    private val _getKidState = MutableStateFlow<Resource<UserResponse>?>(null)
    val getKidState: StateFlow<Resource<UserResponse>?> = _getKidState

    private val _deleteKidState = MutableStateFlow<Resource<ResponseData>>(Resource.Loading())
    val deleteKidState: StateFlow<Resource<ResponseData>> = _deleteKidState


    //subject
    private val _addSubjectState = MutableStateFlow<Resource<ResponseData>?>(null)
    val addSubjectState: StateFlow<Resource<ResponseData>?> = _addSubjectState

    private val _kidsState = MutableStateFlow<Resource<ApiResponse1>>(Resource.Loading())
    val kidsState: StateFlow<Resource<ApiResponse1>> = _kidsState

    private val _kidsSubjectsDeleteState = MutableStateFlow<Resource<ResponseData>?>(null)
    val kidsSubjectsDeleteState: StateFlow<Resource<ResponseData>?> = _kidsSubjectsDeleteState



    init {
        getKids()
    }
    fun getKids() {
        viewModelScope.launch {

            Log.d("GetKids", "getKids() called")

            _getKidState.value = Resource.Loading()
            Log.d("GetKids", "Loading state set")

            val userId = prefs.getUserID().toString()
            Log.d("GetKids", "UserId: $userId")

            val response = repository.getAllKids(userId)

            Log.d("GetKids", "Response: $response")

            _getKidState.value = response

            if(response is Resource.Success){
                Log.d("GetKids", "--${response.data?.data}")

            }else{
                Log.e("GetKids", "--${response.message}")
            }
        }
    }



    fun deleteKid(id:String) {
        Log.d("delete kid", "--${id}")
        viewModelScope.launch {
            _deleteKidState.value = Resource.Loading()

            val response = repository.deleteKid(id)
            _deleteKidState.value = response
            Log.d("state delete view", "--${response.message}")
            if(response is Resource.Success){
                Log.d("state delete view123", "--${response.message}")
                getKids()
            }
        }
    }
    fun addKid(name: String) {

        viewModelScope.launch {

            // common loading state
            _addKidState.value = Resource.Loading()

            val request = KidRequest(
                name = name,
                parentId = prefs.getUserID().toString()
            )
            Log.d("addkid request", "Kid saved: ${request}")
            val response = repository.postKid(request)

            // ✅ common state update (ONE line)
            _addKidState.value = response

            // 🔹 handle only side effects
            if (response is Resource.Success) {
                Log.d("addkid", "Kid saved: ${response.data}")
                getKids()
            } else if (response is Resource.Error) {
                Log.d("addkid", "Error: ${response.message}")
            }
        }
    }

    fun addHabit(habitName:String){
        viewModelScope.launch {
            _addSubjectState.value= Resource.Loading()
            val response= repository.addHabit(habitName)
            _addSubjectState.value=response

            when(response){
                is Resource.Success ->{
                    Log.d("habit response","-->${response.data?.message}")
                }
                is Resource.Error ->{
                    Log.e("habit response error","-->${response.data?.message}")
                }

                is Resource.Loading -> {}
            }

        }
    }



    private val TAG = "DeleteKidSubjectVM"

    fun deletekidSubject(kidId: String, subjectId: String) {
        viewModelScope.launch {

            Log.d(TAG, "Delete request started -> kidId: $kidId , subjectId: $subjectId")

            val response = repository.deleteKidSubject(kidId, subjectId)

            Log.d(TAG, "Delete API response -> $response")

            _kidsSubjectsDeleteState.value = response

            if (response is Resource.Success) {
                Log.d(TAG, "Delete success. Refreshing subjects list for kidId: $kidId")

            } else if (response is Resource.Error) {
                Log.d(TAG, "Delete failed -> ${response.message}")
            }
        }
    }



}