package com.example.post4

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface WargaDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(warga: Warga)

    @Query("SELECT * from warga ORDER BY id ASC")
    fun getAllWarga(): LiveData<List<Warga>>

    @Query("DELETE FROM warga")
    fun deleteAll()

    // Fungsi update dan delete(satuan) dari praktikum  tidak diperlukan di post-test ini
}