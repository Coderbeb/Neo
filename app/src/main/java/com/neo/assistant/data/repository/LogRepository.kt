package com.neo.assistant.data.repository

import androidx.lifecycle.LiveData
import com.neo.assistant.data.dao.LogDao
import com.neo.assistant.data.entities.LogEntry
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LogRepository @Inject constructor(
    private val logDao: LogDao
) {
    fun getAllLive(): LiveData<List<LogEntry>> = logDao.getAllLive()

    suspend fun clearAll() = logDao.clearAll()

    suspend fun getCount(): Int = logDao.getCount()
}
