package com.example.prog7314_mobile_app_v2.RoomDB

import androidx.room.TypeConverter
import com.example.prog7314_mobile_app_v2.RoomDB.Projects.MemberEntity
import com.example.prog7314_mobile_app_v2.RoomDB.Projects.TaskEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date

class Converters {

    private val gson = Gson()

    // --- Date converters ---
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

    // --- List<String> converters for amenities ---
    @TypeConverter
    fun fromStringList(value: String?): List<String>? {
        if (value.isNullOrEmpty()) return emptyList()
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun toStringList(list: List<String>?): String {
        return gson.toJson(list)
    }

    @TypeConverter
    fun fromMemberEntityList(value: String?): List<MemberEntity> {
        if (value.isNullOrEmpty()) return emptyList()
        val listType = object : TypeToken<List<MemberEntity>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun toMemberEntityList(list: List<MemberEntity>?): String {
        return gson.toJson(list)
    }

    @TypeConverter
    fun fromTaskEntityList(value: String?): List<TaskEntity> {
        if (value.isNullOrEmpty()) return emptyList()
        val listType = object : TypeToken<List<TaskEntity>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun toTaskEntityList(list: List<TaskEntity>?): String {
        return gson.toJson(list)
    }

}