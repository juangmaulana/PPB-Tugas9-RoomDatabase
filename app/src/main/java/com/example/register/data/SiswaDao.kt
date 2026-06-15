package com.example.register.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SiswaDao {
    @Insert
    suspend fun insertSiswa(siswa: Siswa)

    @Update
    suspend fun updateSiswa(siswa: Siswa)

    @Delete
    suspend fun deleteSiswa(siswa: Siswa)

    @Query("SELECT * FROM siswa ORDER BY tanggalDibuat DESC")
    fun getAllSiswa(): Flow<List<Siswa>>

    @Query("SELECT * FROM siswa WHERE id = :id LIMIT 1")
    suspend fun getSiswaById(id: Int): Siswa?

    @Query("SELECT * FROM siswa WHERE email = :email LIMIT 1")
    suspend fun getSiswaByEmail(email: String): Siswa?

    @Query("SELECT * FROM siswa WHERE nomorHp = :nomorHp LIMIT 1")
    suspend fun getSiswaByNomorHp(nomorHp: String): Siswa?

    @Query("SELECT * FROM siswa WHERE nama LIKE '%' || :query || '%' OR email LIKE '%' || :query || '%' OR nomorHp LIKE '%' || :query || '%' ORDER BY tanggalDibuat DESC")
    fun cariSiswa(query: String): Flow<List<Siswa>>

    @Query("SELECT * FROM siswa WHERE nama LIKE '%' || :query || '%' ORDER BY tanggalDibuat DESC")
    fun cariSiswaByNama(query: String): Flow<List<Siswa>>

    @Query("SELECT * FROM siswa WHERE email LIKE '%' || :query || '%' ORDER BY tanggalDibuat DESC")
    fun cariSiswaByEmail(query: String): Flow<List<Siswa>>

    @Query("SELECT * FROM siswa WHERE nomorHp LIKE '%' || :query || '%' ORDER BY tanggalDibuat DESC")
    fun cariSiswaByNomorHp(query: String): Flow<List<Siswa>>
}
