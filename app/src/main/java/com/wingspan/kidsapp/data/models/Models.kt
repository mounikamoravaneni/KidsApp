package com.wingspan.kidsapp.data.models

import java.time.LocalDate

data class LoginRequest(var email:String?,var password:String?)
data class ResponseData(var message:String?,var error:String?, var success:Boolean)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: UserData,
    val timestamp: String
)

data class UserData(
    val email: String?,
    val id: Int,
    val kidIds: List<Long>?, // or null if no kids
    val name: String?,
    val password: String?
)
data class KidResponse(
    val id: Long,
    val name: String,
    val dateOfBirth: LocalDate,
    val parentId: Long
)
data class KidRequest(val name:String,val parentId:String)
data class ApiResponse(
    val success: Boolean,
    val message: String,
    val data:Kid,
    val timestamp: String
)
data class Kid(
    val id: Int,
    val name: String,
    val parentId: Int,
    val dateOfBirth: String? // nullable
)
data class UserResponse(
    val success: Boolean,
    val message: String,
    val data: UserData1?,
    val timestamp: String
)

data class UserData1(
    val id: Int,
    val name: String,
    val email: String,
    val kids: List<Kid> = emptyList()
)



data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class ApiResponse1(
    val success: Boolean,
    val message: String,
    val data: KidHabitResponse,
    val timestamp: String // or LocalDateTime if you want parsing
)

// ✅ Kid subject response data
data class KidHabitResponse(
    val kidId: Long,
    )



data class AddHabitRequest(val name:String,val parentId:String)

data class Chapter(
    val id: Long,
    val title: String,
    val description: String
)
data class Habits1(
    val id: String,
    val name: String
)

data class HabitResponse(
    val success: Boolean,
    val message: String,
    val data: List<Habits1>,
    val timestamp: String
)
data class HabitTrackingRequest(
    val kidId: String,
    val habitIds: List<String>,
    val trackingDate:String?
)
data class HabitTrackingResponse(
    val id: Long,
    val habitName: String?,
    val habitId: Long,
    val kidId: Long,
    val trackingDate: String,
    val status: Boolean,
    val createdAt: String
)
data class HabitIdRequest(val ids : List<String>)
data class CreateHabitUiState(
    val isLoadingHabits: Boolean = false,
    val habits: List<Habits1> = emptyList(),
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val isDeleting: Boolean = false,
    val deleteMessage: String? = null,
    val errorMessage: String? = null
)

data class HomeUiState(
    val isLoading : Boolean=false,
    val kids: List<Kid> = emptyList(),
    val habits: List<Habits1> = emptyList(),
    val isAddingKid: Boolean=false,
    val isDeleteKid: Boolean =false,
    val isAddingHabit : Boolean = false
)

