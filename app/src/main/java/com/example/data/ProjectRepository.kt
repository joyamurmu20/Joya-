package com.example.data

import kotlinx.coroutines.flow.Flow

class ProjectRepository(private val dao: CreatorProjectDao) {
    val allProjects: Flow<List<CreatorProject>> = dao.getAllProjects()

    suspend fun getById(id: Long): CreatorProject? = dao.getProjectById(id)

    suspend fun save(project: CreatorProject): Long = dao.insertProject(project)

    suspend fun deleteById(id: Long) = dao.deleteProjectById(id)

    suspend fun toggleFavorite(id: Long, currentFavorite: Boolean) {
        dao.updateFavorite(id, !currentFavorite)
    }
}
