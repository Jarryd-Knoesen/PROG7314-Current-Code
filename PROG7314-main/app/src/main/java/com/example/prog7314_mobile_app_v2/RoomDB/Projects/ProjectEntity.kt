package com.example.prog7314_mobile_app_v2.RoomDB.Projects

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.prog7314_mobile_app_v2.RoomDB.Converters

@Entity(tableName = "projectList")
@TypeConverters(Converters::class)
data class ProjectEntity(
    @PrimaryKey val projectID: String,
    val name: String,
    val description: String?,
    val memberUids: List<String>,
    val members: List<MemberEntity>,
    val tasks: List<TaskEntity>,

    //Syncing File
    val isSynced: Boolean= false
)

data class MemberEntity(
    val uid: String,
    val fullName: String,
    val email: String,

    //Syncing File
    val isSynced: Boolean= false
)

data class TaskEntity(
    val id: String,
    val projectId: String,
    val name: String,
    val description: String?,
    val assignedTo: String?,
    val status: String?,
    val colorStatus: String?,

    //Syncing File
    val isSynced: Boolean= false
)
