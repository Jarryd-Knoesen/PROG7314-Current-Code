package com.example.prog7314_mobile_app_v2.RoomDB.Projects

import androidx.room.*

@Dao
interface ProjectDao {

    //Pulling all of the unsynced data
    @Query("SELECT * FROM projectList WHERE isSynced = 0")
    suspend fun getUnsynced(): List<ProjectEntity>

    @Update
    suspend fun update(project: ProjectEntity)

    @Query("SELECT * FROM projectList")
    suspend fun getAllProjects(): List<ProjectEntity>

    @Query("DELETE FROM projectList")
    suspend fun clearTable()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(projects: List<ProjectEntity>)

}