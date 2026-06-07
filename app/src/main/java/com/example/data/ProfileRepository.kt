package com.example.data

import kotlinx.coroutines.flow.Flow

class ProfileRepository(private val birthProfileDao: BirthProfileDao) {
    val allProfiles: Flow<List<BirthProfile>> = birthProfileDao.getAllProfiles()

    suspend fun getProfileById(id: Int): BirthProfile? = birthProfileDao.getProfileById(id)

    suspend fun insert(profile: BirthProfile): Long = birthProfileDao.insertProfile(profile)

    suspend fun delete(profile: BirthProfile) = birthProfileDao.deleteProfile(profile)

    suspend fun selectAsPrimary(id: Int) {
        birthProfileDao.clearPrimaryProfiles()
        birthProfileDao.setPrimaryProfile(id)
    }
}
