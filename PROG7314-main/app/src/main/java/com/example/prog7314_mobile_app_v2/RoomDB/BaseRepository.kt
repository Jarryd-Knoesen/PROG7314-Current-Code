package com.example.prog7314_mobile_app_v2.RoomDB

interface BaseRepository<T> {
    suspend fun getAll(): List<T>
    suspend fun refreshData(newData: List<T>)
}