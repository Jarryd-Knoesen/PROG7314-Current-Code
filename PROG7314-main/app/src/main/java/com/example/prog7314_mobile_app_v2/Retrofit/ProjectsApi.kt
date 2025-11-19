package com.example.prog7314_mobile_app_v2.Retrofit

import com.example.prog7314_mobile_app_v2.models.AssignUserModel
import com.example.prog7314_mobile_app_v2.models.CreateProjectModel
import com.example.prog7314_mobile_app_v2.models.ProjectModel
import com.example.prog7314_mobile_app_v2.models.ProjectsModel
import retrofit2.Call
import retrofit2.http.*

interface ProjectsApi {
    @GET("projects")
    fun getAllProjects(): Call<List<ProjectModel>>

    @GET("projects/{id}")
    fun getProjectById(@Path("id") id: String): Call<ProjectModel>

    @POST("projects")
    fun createProject(@Body project: CreateProjectModel): Call<Void>

    @PUT("projects/{id}")
    fun updateProject(@Path("id") id: String, @Body project: ProjectModel): Call<Void>

    @DELETE("projects/{id}")
    fun deleteProject(@Path("id") id: String): Call<Void>

    @POST("projects/{id}/{email}/assign-user")
    fun assignUserToProject(
        @Path("id") id: String,
        @Path("email") email: String
    ): Call<Void>


    @GET("projects/user/projects/tasks/{uid}")
    fun getProjectsAndTasksAndUsersByUserId(@Path("uid") uid: String): Call<List<ProjectsModel>>

    @GET("projects/all/projects/user/{uid}")
    fun getAllProjectsByUserUid(@Path("uid") uid: String): Call<List<ProjectModel>>



//    @GET("project/user/projects/tasks/{uid}")
//    fun getProjectsAndTasksAndUsersByUserId(
//        @Path("uid") uid: String
//    ): Call<List<ProjectModel>>
//
//    @GET("project/{id}")
//    fun getProjectById(
//        @Path("id") projectId: String
//    ): Call<ProjectModel>
//
//    @POST("project/{projectId}/assign-user")
//    fun assignUserToProject(
//        @Path("projectId") projectId: String,
//        @Body model: AssignUserModel
//    ): Call<Void>
//
//    @DELETE("project/{id}")
//    fun deleteProject(
//        @Path("id") projectId: String
//    ): Call<Void>
}
