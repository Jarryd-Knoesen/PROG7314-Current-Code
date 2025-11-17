package com.example.prog7314_mobile_app_v2.RoomDB.UserSession

import android.content.Context
import com.example.prog7314_mobile_app_v2.RoomDB.AppDatabase

class UserSessionRepository(context: Context) {
    private val dao = AppDatabase.getDatabase(context).userSessionDao()

    suspend fun getSession(): UserSessionEntity? = dao.getSession()

    suspend fun saveSession(session: UserSessionEntity) = dao.saveSession(session)

    suspend fun clearSession() = dao.clearSession()

    suspend fun markSynced(session: UserSessionEntity) {
        dao.update(session.copy(isSynced = true))
    }

}