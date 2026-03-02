package com.wingspan.kidsapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wingspan.kidsapp.data.models.HomeUiState
import com.wingspan.kidsapp.data.models.KidRequest
import com.wingspan.kidsapp.data.models.repository.CalenderRepository
import com.wingspan.kidsapp.data.models.repository.HomeRepository
import com.wingspan.kidsapp.utils.HomeUiEvent
import com.wingspan.kidsapp.utils.Prefs
import com.wingspan.kidsapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: HomeRepository,private val calenderRepo: CalenderRepository
                                           ,private val prefs: Prefs): ViewModel(){
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    //Show Toast
    //Navigate
    //Show Snackbar
    //Close Dialog
    private val _event = MutableSharedFlow<HomeUiEvent>()
    val event = _event.asSharedFlow()



    init {
        getKids()
        getAllHabits()
    }
    fun getKids() {
        viewModelScope.launch {


            Log.d("GetKids", "Loading state set")

            val userId = prefs.getUserID().toString()
            val response = repository.getAllKids(userId)
            when (response) {
                is Resource.Success -> {
                    val kids = response.data?.data?.kids ?: emptyList()

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            kids = kids
                        )
                    }
                }

                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _event.emit(
                        HomeUiEvent.ShowToast(response.message ?: "Error")
                    )
                }

                is Resource.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }



    fun deleteKid(id:String) {
        Log.d("delete kid", "--${id}")
        viewModelScope.launch {

            val response = repository.deleteKid(id)

            when (response) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isDeleteKid = false) }
                    _event.emit(HomeUiEvent.ShowToast("Kid deleted"))
                    getKids()
                }

                is Resource.Error -> {
                    _uiState.update { it.copy(isDeleteKid = false) }
                    _event.emit(
                        HomeUiEvent.ShowToast(response.message ?: "Error")
                    )
                }

                is Resource.Loading -> {
                    _uiState.update { it.copy(isDeleteKid = true) }
                }
            }
        }
    }
    fun addKid(name: String) {

        viewModelScope.launch {

            val request = KidRequest(
                name = name,
                parentId = prefs.getUserID().toString()
            )
            Log.d("addkid request", "Kid saved: ${request}")
            val response = repository.postKid(request)
            when (response) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isAddingKid = false) }
                    _event.emit(HomeUiEvent.ShowToast("Kid Added"))
                    getKids()
                }

                is Resource.Error -> {
                    _uiState.update { it.copy(isAddingKid = false) }
                    _event.emit(
                        HomeUiEvent.ShowToast(response.message ?: "Error")
                    )
                }

                is Resource.Loading -> {
                    _uiState.update { it.copy(isAddingKid = true) }
                }
            }
        }
    }

    fun addHabit(habitName:String){
        viewModelScope.launch {

            val response= repository.addHabit(habitName,prefs.getUserID().toString())


            when(response){
                is Resource.Success ->{

                    _uiState.update { it.copy(isLoading = false) }
                    _event.emit(HomeUiEvent.ShowToast("Habit Added"))
                    Log.d("habit response","-->${response.data?.message}")
                    getAllHabits()
                }
                is Resource.Error ->{
                    _uiState.update { it.copy(isLoading = false) }
                    _event.emit(
                        HomeUiEvent.ShowToast(response.message ?: "Error")
                    )
                    Log.e("habit response error","-->${response.data?.message}")

                }

                is Resource.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }

        }
    }


    fun getAllHabits() {
        viewModelScope.launch {
            calenderRepo.getallHabits(prefs.getUserID().toString()).collect { resource ->

                when (resource) {
                    is Resource.Success -> {
                        val dataList = resource.data?.data ?: emptyList()
                        Log.d("HabitsViewModel", "Success: $dataList")
                        _uiState.update { it.copy(isLoading = false, habits =dataList ) }
                    }

                    is Resource.Error -> {
                        val errorMsg = resource.message ?: "Error"
                        Log.d("HabitsViewModel", "Error: $errorMsg")
                        _uiState.update { it.copy(isLoading = false) }
                        _event.emit(
                            HomeUiEvent.ShowToast(resource.message ?: "Error")
                        )
                    }

                    is Resource.Loading -> {
                        Log.d("HabitsViewModel", "Loading...")
                        _uiState.update { it.copy(isLoading = true) }
                    }
                }
            }
        }
    }


}