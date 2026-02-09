package com.wingspan.kidsapp.networks

import com.wingspan.kidsapp.models.AddSubjectRequest
import com.wingspan.kidsapp.models.ApiResponse
import com.wingspan.kidsapp.models.ApiResponse1
import com.wingspan.kidsapp.models.KidRequest
import com.wingspan.kidsapp.models.KidResponse
import com.wingspan.kidsapp.models.KidSubjectResponse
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


    //get kid subjects
    @GET("/api/kids/{kidId}/subjects")
    suspend fun getSubjectsByKids(
        @Path("kidId") kidId: String
    ): Response<ApiResponse1>

    //get kid subjects
    @POST("/api/kids/{kidId}/subjects")
    suspend fun addSubjectsByKids(
        @Path("kidId") kidId: String,
        @Body request:AddSubjectRequest
    ): Response<ResponseData>

    //subject remove from kids
    @DELETE("/api/kids/{kidId}/subjects/{subjectId}")
    suspend fun deleteKidSubject(
        @Path("kidId") kidId: String,
        @Path("subjectId")subjectId:String
    ): Response<ResponseData>

}