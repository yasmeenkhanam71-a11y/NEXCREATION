package com.example.data.repository

import com.example.data.local.dao.AdminDao
import com.example.data.local.dao.UserDao
import com.example.data.local.entity.SystemLogEntity
import com.example.data.local.entity.UsageStatEntity
import com.example.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

class AdminRepository(
    private val adminDao: AdminDao,
    private val userDao: UserDao
) {
    fun getAllUsers(): Flow<List<UserEntity>> = userDao.getAllUsers()

    suspend fun setUserStatus(userId: Long, isActive: Boolean) {
        userDao.updateUserStatus(userId, isActive)
        adminDao.insertLog(
            SystemLogEntity(
                level = "SECURITY",
                tag = "USER_MGMT",
                message = "Admin changed user $userId status to active=$isActive"
            )
        )
    }

    suspend fun setUserRole(userId: Long, role: String) {
        userDao.updateUserRole(userId, role)
        adminDao.insertLog(
            SystemLogEntity(
                level = "SECURITY",
                tag = "USER_MGMT",
                message = "Admin changed user $userId role to $role"
            )
        )
    }

    fun getAllLogs(): Flow<List<SystemLogEntity>> = adminDao.getAllLogs()

    suspend fun clearLogs() {
        adminDao.clearAllLogs()
    }

    fun getAllUsageStats(): Flow<List<UsageStatEntity>> = adminDao.getAllUsageStats()

    fun getTotalRequests(): Flow<Int> = adminDao.getTotalRequestCount()
    fun getSuccessfulRequests(): Flow<Int> = adminDao.getSuccessfulRequestCount()
    fun getFailedRequests(): Flow<Int> = adminDao.getFailedRequestCount()
    fun getTotalUsersCount(): Flow<Int> = userDao.getUserCount()
}
