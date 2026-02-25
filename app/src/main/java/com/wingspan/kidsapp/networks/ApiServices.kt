package com.wingspan.kidsapp.networks

import com.wingspan.kidsapp.models.AddHabitRequest
import com.wingspan.kidsapp.models.ApiResponse
import com.wingspan.kidsapp.models.ApiResponse1
import com.wingspan.kidsapp.models.HabitIdRequest
import com.wingspan.kidsapp.models.HabitResponse
import com.wingspan.kidsapp.models.HabitTrackingRequest
import com.wingspan.kidsapp.models.HabitTrackingResponse
import com.wingspan.kidsapp.models.KidRequest
import com.wingspan.kidsapp.models.KidResponse
import com.wingspan.kidsapp.models.LoginRequest
import com.wingspan.kidsapp.models.LoginResponse
import com.wingspan.kidsapp.models.RegisterRequest
import com.wingspan.kidsapp.models.ResponseData
import com.wingspan.kidsapp.models.UserResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query


interface ApiServices {

    //users
    //login
    @POST("api/users/login")
    suspend fun login(@Body request:LoginRequest): Response<LoginResponse>

    //registration
    @POST("api/users")
    suspend fun registration(@Body request:RegisterRequest): Response<ResponseData>

    //kids
    @POST("/api/kids")
    suspend fun postKids(@Body request: KidRequest): Response<ApiResponse>

    // ✅ READ: Get kids by parentId
    @GET("/api/users/{id}")
    suspend fun getKidsByParent(
        @Path("id") id: String
    ): Response<UserResponse>

    // ✅ READ: Get kid by id
    @GET("/api/kids/{id}")
    suspend fun getKidById(
        @Path("id") id: Long
    ): Response<KidResponse>

    // ✅ DELETE: Delete kid
    @DELETE("/api/kids/{id}")
    suspend fun deleteKid(
        @Path("id") id: String
    ): Response<ResponseData>

//--------------------habits-----------------------------
    //get kid habits
    @GET("/habit-tracking/monthly")
    suspend fun getMonthlyHabit(
    @Query("kidId") kidId: String,
    @Query("year") year: String,
    @Query("month") month: String
    ): Response<List<HabitTrackingResponse>>

    //post habit
    @POST("/api/habits")
    suspend fun addHabit(
        @Body request:AddHabitRequest
    ): Response<ResponseData>

    //subject remove from kids
    @DELETE("/api/kids/{kidId}/subjects/{subjectId}")
    suspend fun deleteKidSubject(
        @Path("kidId") kidId: String,
        @Path("subjectId")subjectId:String
    ): Response<ResponseData>

    //getHabits
    @GET("/api/habits")
    suspend fun getHabits(): Response<HabitResponse>

    //addHabit to kid
    @POST("/habit-tracking/save-multiple")
    suspend fun addHabitToKid(@Body request:HabitTrackingRequest): Response<HabitTrackingResponse>

    //delete habit
    @DELETE("/api/habits/bulk")
    suspend fun deleteHabit(@Body request:HabitIdRequest): Response<ResponseData>

}