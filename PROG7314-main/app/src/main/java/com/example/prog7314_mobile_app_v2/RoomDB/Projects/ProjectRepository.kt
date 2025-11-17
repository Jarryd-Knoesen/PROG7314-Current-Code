package com.example.prog7314_mobile_app_v2.RoomDB.Projects

import android.content.Context
import android.util.Log
import com.example.prog7314_mobile_app_v2.Retrofit.ApiClient
import com.example.prog7314_mobile_app_v2.RoomDB.BaseRepository
import com.example.prog7314_mobile_app_v2.Retrofit.ProjectsApi
import com.example.prog7314_mobile_app_v2.RoomDB.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProjectRepository(context: Context) : BaseRepository<ProjectEntity> {
    private val api = ApiClient.instance.create(ProjectsApi::class.java)
    private val dao = AppDatabase.getDatabase(context).projectDao()

    override suspend fun refreshData(newData: List<ProjectEntity>) {
        dao.clearTable()
        dao.insertAll(newData)
        Log.d("Projects", "Repo - refreshData - Inserted ${newData.size} projects into Room")
    }

    override suspend fun getAll(): List<ProjectEntity> {
        val projects = dao.getAllProjects()
        Log.d("Projects", "Repo - getAll - Retrieved ${projects.size} projects from Room")
        projects.forEach { project ->
            Log.d(
                "Projects",
                """
                ProjectID: ${project.projectID}
                Name: ${project.name}
                Description: ${project.description}
                Member UIDs: ${project.memberUids}
                Members: ${project.members.joinToString { it.fullName + " (" + it.email + ")" }}
                Tasks: ${project.tasks.joinToString { it.name + " [" + it.status + "]" }}
                """.trimIndent()
            )
        }
        return projects
    }


    //Adding the function to check all of the synced data for the projects
    suspend fun markSynced(project: ProjectEntity) {
        dao.update(project.copy(isSynced = true))
    }

    suspend fun fetchAndSaveProjects(uid: String) {
        withContext(Dispatchers.IO) {
            try {
                Log.d("Projects", "Repo - fetchAndSaveProjects - Fetching projects for user $uid")
                val response = api.getProjectsAndTasksAndUsersByUserId(uid).execute()

                if (response.isSuccessful) {
                    response.body()?.let { apiList ->
                        Log.d("Projects", "Repo - fetchAndSaveProjects - API returned ${apiList.size} projects")
                        val entities = apiList.map { apiModel ->
                            ProjectEntity(
                                projectID = apiModel.id,
                                name = apiModel.name,
                                description = apiModel.description,
                                memberUids = apiModel.memberUids,
                                members = apiModel.members.map { member ->
                                    MemberEntity(
                                        uid = member.uid,
                                        fullName = member.fullName,
                                        email = member.email
                                    )
                                },
                                tasks = apiModel.tasks.map { task ->
                                    TaskEntity(
                                        id = task.id,
                                        projectId = task.projectId,
                                        name = task.name,
                                        description = task.description,
                                        assignedTo = task.assignedTo,
                                        status = task.status,
                                        colorStatus = task.colorStatus
                                    )
                                }
                            )
                        }

                        dao.clearTable()
                        dao.insertAll(entities)
                        Log.d("Projects", "Repo - fetchAndSaveProjects - Saved ${entities.size} projects to Room")

                        // Optional: log everything immediately after insert
                        getAll()
                    }
                } else {
                    Log.e("Projects", "Repo - fetchAndSaveProjects - API error: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                Log.e("Projects", "Repo - fetchAndSaveProjects - Exception: ${e.message}", e)
            }
        }
    }
}
