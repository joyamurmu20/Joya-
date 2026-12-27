package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CreatorProjectDao {
    @Query("SELECT * FROM creator_projects ORDER BY isFavorite DESC, createdAt DESC")
    fun getAllProjects(): Flow<List<CreatorProject>>

    @Query("SELECT * FROM creator_projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: Long): CreatorProject?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: CreatorProject): Long

    @Query("DELETE FROM creator_projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)

    @Query("UPDATE creator_projects SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)
}
