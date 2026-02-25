package com.wingspan.kidsapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wingspan.kidsapp.models.ApiResponse1
import com.wingspan.kidsapp.models.HabitTrackingRequest
import com.wingspan.kidsapp.models.HabitTrackingResponse
import com.wingspan.kidsapp.models.Habits1
import com.wingspan.kidsapp.models.ResponseData
import com.wingspan.kidsapp.repository.CalenderRepository
import com.wingspan.kidsapp.repository.HomeRepository
import com.wingspan.kidsapp.utils.Prefs
import com.wingspan.kidsapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalenderViewModel @Inject constructor(private val repository: CalenderRepository,
                                           private val prefs: Prefs): ViewModel() {


    private val _getHabitStatus =
        MutableStateFlow<Resource<List<Habits1>>>(Resource.Loading())

    val getHabitStatus: StateFlow<Resource<List<Habits1>>> = _getHabitStatus

    private val _postHabitStatus =
        MutableStateFlow<Resource<HabitTrackingResponse>?>(null)

    val postHabitStatus: StateFlow<Resource<HabitTrackingResponse>?> =
        _postHabitStatus

    val _deleteStatus = MutableStateFlow<Resource<ResponseData>?>(null)
    val deleteStatus: StateFlow<Resource<ResponseData>?> = _deleteStatus

    private val _getKidHabitStatus = MutableStateFlow<Resource<List<HabitTrackingResponse>>>(Resource.Loading())
    val getKidHabitStatus: StateFlow<Resource<List<HabitTrackingResponse>>> = _getKidHabitStatus


    init {
        Log.d("viewmodel", "${prefs.getUserID()}}")
    }

    fun getKidHabit(Kid:String,month:String,year:String) {
        viewModelScope.launch {
            Log.d("HabitsViewModel", "${Kid}... $month...${year}")
            repository.getKidHabit(Kid,month,year).collect { resource ->

                when (resource) {
                    is Resource.Success -> {
                        val dataList = resource.data ?: emptyList()
                        Log.d("HabitsViewModel", "Success123: $dataList")
                        _getKidHabitStatus.value = Resource.Success(dataList)
                    }

                    is Resource.Error -> {
                        val errorMsg = resource.message ?: "Error"
                        Log.d("HabitsViewModel", "Error: $errorMsg")
                        _getKidHabitStatus.value = Resource.Error(errorMsg)
                    }

                    is Resource.Loading -> {
                        Log.d("HabitsViewModel", "Loading...")
                        _getKidHabitStatus.value = Resource.Loading()
                    }
                }
            }
        }
    }
    //facebook api

    fun getAllHabits() {
        viewModelScope.launch {
            repository.getallHabits().collect { resource ->

                when (resource) {
                    is Resource.Success -> {
                        val dataList = resource.data?.data ?: emptyList()
                        Log.d("HabitsViewModel", "Success: $dataList")
                        _getHabitStatus.value = Resource.Success(dataList)
                    }

                    is Resource.Error -> {
                        val errorMsg = resource.message ?: "Error"
                        Log.d("HabitsViewModel", "Error: $errorMsg")
                        _getHabitStatus.value = Resource.Error(errorMsg)
                    }

                    is Resource.Loading -> {
                        Log.d("HabitsViewModel", "Loading...")
                        _getHabitStatus.value = Resource.Loading()
                    }
                }
            }
        }
    }

    fun deleteHabits(ids: List<String>) {
        viewModelScope.launch {
            repository.deleteHabit(ids).collect { resource ->
                // Log the current resource state
                when (resource) {
                    is Resource.Loading -> Log.d("deleteHabit", "deleteHabit: Loading...${ids}")
                    is Resource.Success -> Log.d(
                        "deleteHabit",
                        "addHabitToKid: Success -> ${resource.data}"
                    )
                    is Resource.Error -> Log.d(
                        "deleteHabit",
                        "addHabitToKid: Error -> ${resource.message}"
                    )
                }

                _deleteStatus.value = resource
            }
        }
    }

    fun addHabitToKid(request: HabitTrackingRequest) {
        viewModelScope.launch {
            repository.addHabitsToKid(request).collect { resource ->
                // Log the current resource state
                when (resource) {
                    is Resource.Loading -> Log.d("CalenderViewModel", "addHabitToKid: Loading...${request}")
                    is Resource.Success -> Log.d(
                        "CalenderViewModel",
                        "addHabitToKid: Success -> ${resource.data}"
                    )
                    is Resource.Error -> Log.d(
                        "CalenderViewModel",
                        "addHabitToKid: Error -> ${resource.message}"
                    )
                }

                // Update state for Compose
                _postHabitStatus.value = resource
            }
        }
    }



}