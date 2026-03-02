package com.wingspan.kidsapp.data.models.networks

import com.wingspan.kidsapp.data.models.AddHabitRequest
import com.wingspan.kidsapp.data.models.ApiResponse
import com.wingspan.kidsapp.data.models.HabitIdRequest
import com.wingspan.kidsapp.data.models.HabitResponse
import com.wingspan.kidsapp.data.models.HabitTrackingRequest
import com.wingspan.kidsapp.data.models.HabitTrackingResponse
import com.wingspan.kidsapp.data.models.KidRequest
import com.wingspan.kidsapp.data.models.KidResponse
import com.wingspan.kidsapp.data.models.LoginRequest
import com.wingspan.kidsapp.data.models.LoginResponse
import com.wingspan.kidsapp.data.models.RegisterRequest
import com.wingspan.kidsapp.data.models.ResponseData
import com.wingspan.kidsapp.data.models.UserResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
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
    @GET("/api/habits/parent/{parentid}")
    suspend fun getHabits(@Path("parentid")parentid:String): Response<HabitResponse>

    //addHabit to kid
    @POST("/habit-tracking/save-multiple")
    suspend fun addHabitToKid(@Body request:HabitTrackingRequest): Response<HabitTrackingResponse>

    //delete habit
    @Headers("Content-Type: application/json")
    @POST("/api/habits/bulk")
    suspend fun deleteHabit(@Body request:HabitIdRequest): Response<ResponseData>

}