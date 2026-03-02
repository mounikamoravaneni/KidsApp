package com.wingspan.kidsapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wingspan.kidsapp.data.models.CreateHabitUiState
import com.wingspan.kidsapp.data.models.HabitTrackingRequest
import com.wingspan.kidsapp.data.models.repository.CalenderRepository
import com.wingspan.kidsapp.utils.Prefs
import com.wingspan.kidsapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateHabitViewmodel @Inject constructor(
    private val repository: CalenderRepository,private val prefs: Prefs
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateHabitUiState())
    val uiState: StateFlow<CreateHabitUiState> = _uiState

    init {
        loadHabits(prefs.getUserID().toString())
    }

    fun loadHabits(parentId:String) {
        viewModelScope.launch {
            repository.getallHabits(parentId).collect { result ->

                when (result) {

                    is Resource.Loading -> {
                        _uiState.update {
                            it.copy(
                                isLoadingHabits = true,
                                errorMessage = null
                            )
                        }
                    }

                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoadingHabits = false,
                                habits = result.data?.data?: emptyList()
                            )
                        }
                    }

                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoadingHabits = false,
                                errorMessage = result.message
                            )
                        }
                    }
                }
            }
        }
    }

    fun saveHabits(request: HabitTrackingRequest) {
        viewModelScope.launch {
            repository.addHabitsToKid(request).collect { result ->

                when (result) {

                    is Resource.Loading -> {
                        _uiState.update { it.copy(isSaving = true) }
                    }

                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                 saveSuccess = true
                            )
                        }
                    }

                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                errorMessage = result.message
                            )
                        }
                    }
                }
            }
        }
    }

    fun deleteHabits(ids: List<String>) {
        viewModelScope.launch {
            repository.deleteHabit(ids).collect { result ->

                when (result) {

                    is Resource.Loading -> {
                        _uiState.update { it.copy(isDeleting = true) }
                    }

                    is Resource.Success -> {
                        _uiState.update { currentState ->
                            currentState.copy(
                                isDeleting = false,
                                habits = currentState.habits.filterNot { it.id in ids },
                              deleteMessage = "Habit deleted successfully"
                            )
                        }
                    }

                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isDeleting = false,
                                errorMessage = result.message
                            )
                        }
                    }
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearSaveSuccess() {
        _uiState.update {
            it.copy(saveSuccess = false)
        }
    }

    fun clearDeleteMessage() {
        _uiState.update {
            it.copy(deleteMessage = null)
        }
    }
}