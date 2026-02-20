package com.wingspan.kidsapp.models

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

// ✅ Subject data
data class Habits(
    val id: String,
    val name: String?,
    val createdAt :String?
)

data class AddHabitRequest(val name:String)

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

