package com.wingspan.kidsapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wingspan.kidsapp.data.models.HabitTrackingResponse
import com.wingspan.kidsapp.data.models.repository.CalenderRepository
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






    private val _getKidHabitStatus = MutableStateFlow<Resource<List<HabitTrackingResponse>>>(Resource.Loading())
    val getKidHabitStatus: StateFlow<Resource<List<HabitTrackingResponse>>> = _getKidHabitStatus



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





}