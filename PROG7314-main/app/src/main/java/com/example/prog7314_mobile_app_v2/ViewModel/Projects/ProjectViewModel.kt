package com.example.prog7314_mobile_app_v2.ViewModel.Projects

import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.prog7314_mobile_app_v2.RoomDB.Projects.ProjectEntity
import com.example.prog7314_mobile_app_v2.RoomDB.Projects.ProjectRepository
import com.example.prog7314_mobile_app_v2.RoomDB.UserSession.UserSessionEntity
import com.example.prog7314_mobile_app_v2.RoomDB.UserSession.UserSessionRepository
import com.example.prog7314_mobile_app_v2.ViewModel.BaseViewModel
import kotlinx.coroutines.launch

class ProjectViewModel (application: Application) :
    BaseViewModel<ProjectEntity>(application) {
    override val repository = ProjectRepository(application)

    fun fetchProjects(uid: String) {
        viewModelScope.launch {
            try {
                repository.fetchAndSaveProjects(uid)
                loadAll() // Refresh LiveData after fetching new data
            } catch (e: Exception) {
                Log.e("Projects", "ViewModel - Error fetching escalations: ${e.message}", e)
            }
        }
    }

    fun testFetchProjects(uid: String) {
        viewModelScope.launch {
            try {
                // Fetch projects from API and save to Room
                repository.fetchAndSaveProjects(uid)

                // Load from Room to check
                val savedProjects = repository.getAll()
                Log.d("TestProjects", "ViewModel - Saved projects count: ${savedProjects.size}")
                savedProjects.forEach { project ->
                    Log.d(
                        "TestProjects",
                        "ViewModel - Project: ${project.name}, Members: ${project.members.map { it.fullName }}, Tasks: ${project.tasks.map { it.name }}"
                    )
                }

            } catch (e: Exception) {
                Log.e("TestProjects", "ViewModel - Error fetching projects: ${e.message}", e)
            }
        }
    }

    // This was used to test the fetchAndSaveProjects function
    // It saves the projects and also loads them from Room

    // this was on the MainActivity with a pre-loaded uid
//    val viewModel = ViewModelProvider(
//        this,
//        ProjectViewModelFactory(application)
//    ).get(ProjectViewModel::class.java)
//    // Replace "USER_UID" with a real user UID from your app
//    Log.d("Projects", "Login - Fetching projects for user")
//    viewModel.fetchProjects("KgGeJwtaLPULVP2nrsrjZZ1WoU52")

    // I added this code on login to save the users details to a userSession entity
    // So first get the uid from this entity then send it to the API to get the projects, tasks, and members
//    lifecycleScope.launch {
//        val repo = UserSessionRepository(this@MainActivity)
//        repo.clearSession()
//        repo.saveSession(
//            UserSessionEntity(
//                uid = uid,
//                email = email,
//                firstName = firstName,
//                surname = surname,
//                phone = phone,
//                theme = theme,
//                language = language
//            )
//        )
//    }


}