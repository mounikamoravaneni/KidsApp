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

    private val _deleteKidState = MutableStateFlow<Resource<ResponseData>?>(null)
    val deleteKidState: StateFlow<Resource<ResponseData>?> = _deleteKidState


    //subject
    private val _addSubjectState = MutableStateFlow<Resource<ResponseData>?>(null)
    val addSubjectState: StateFlow<Resource<ResponseData>?> = _addSubjectState

    private val _kidsSubjectsState = MutableStateFlow<Resource<ApiResponse1>?>(null)
    val kidsSubjectsState: StateFlow<Resource<ApiResponse1>?> = _kidsSubjectsState

    private val _kidsSubjectsDeleteState = MutableStateFlow<Resource<ResponseData>?>(null)
    val kidsSubjectsDeleteState: StateFlow<Resource<ResponseData>?> = _kidsSubjectsDeleteState

    init {
        getKidSubjects(prefs.getSelectedKidId().toString())
    }
    fun getKids() {
        viewModelScope.launch {
            _getKidState.value = Resource.Loading()
            val response = repository.getAllKids(prefs.getUserID().toString())
            _getKidState.value = response
        }
    }
    fun deleteKid(id:String) {
        viewModelScope.launch {
            _deleteKidState.value = Resource.Loading()
            val response = repository.deleteKid(id)
            _deleteKidState.value = response
            Log.d("state delete view", "--${response.message}")
            if(response is Resource.Success){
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

    fun addSubject(subjextName:String){
        viewModelScope.launch {
            _addSubjectState.value= Resource.Loading()
            val response= repository.addSubjectsBYKids(prefs.getSelectedKidId().toString(),subjextName)
            _addSubjectState.value=response
            if (response is Resource.Success) {
                getKidSubjects(prefs.getSelectedKidId().toString())
            }
        }
    }

    fun getKidSubjects(kidIs:String){
        viewModelScope.launch {
            val responce= repository.getSubjectsBYKids(kidIs)
            _kidsSubjectsState.value=responce
        }
    }

    fun deletekidSubject(kidId:String,subjectId:String){
        viewModelScope.launch {
            val responce= repository.deleteKidSubject(kidId,subjectId)
            _kidsSubjectsDeleteState.value=responce
            if(responce is Resource.Success){
                getKidSubjects(kidId)
            }
        }
    }
}