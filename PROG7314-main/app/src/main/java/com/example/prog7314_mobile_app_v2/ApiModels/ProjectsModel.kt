package com.example.prog7314_mobile_app_v2.models

data class ProjectsModel(
    val id: String,
    val name: String,
    val description: String?,
    val createdAt: Any?, // you can switch this to Date if your deserializer handles it
    val memberUids: List<String>,
    val tasks: List<TasksModel>,
    val members: List<MemberModel>
)

data class TasksModel(
    val id: String,
    val projectId: String,
    val name: String,
    val description: String?,
    val assignedTo: String?,
    val status: String?,
    val colorStatus: String?,
    val createdAt: Any?,
    val dueDate: Any?
)

data class MemberModel(
    val uid: String,
    val firstName: String,
    val surname: String,
    val fullName: String,
    val email: String
)
