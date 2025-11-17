package com.example.prog7314_mobile_app_v2.RoomDB.UserSession

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface UserSessionDao {

    //checking the is synced column
    @Query("SELECT * FROM user_session WHERE isSynced = 0")
    suspend fun getUnsynced(): List<UserSessionEntity>

    @Update
    suspend fun update(project: UserSessionEntity)


    @Query("SELECT * FROM user_session LIMIT 1")
    suspend fun getSession(): UserSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: UserSessionEntity)

    @Query("DELETE FROM user_session")
    suspend fun clearSession()
}