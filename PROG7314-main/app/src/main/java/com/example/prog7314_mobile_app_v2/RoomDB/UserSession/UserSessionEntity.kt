package com.example.prog7314_mobile_app_v2.RoomDB.UserSession

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_session")
data class UserSessionEntity (
    @PrimaryKey val uid: String,
    val email: String,
    val firstName: String,
    val surname: String,
    val phone: String,
    val theme: String,
    val language: String,
    val password: String,

    //Syncing File
    val isSynced: Boolean= false
)