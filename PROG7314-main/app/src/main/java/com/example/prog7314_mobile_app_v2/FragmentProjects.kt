package com.example.prog7314_mobile_app_v2

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.prog7314_mobile_app_v2.Retrofit.ApiClient
import com.example.prog7314_mobile_app_v2.Retrofit.ProjectsApi
import com.example.prog7314_mobile_app_v2.RoomDB.Projects.ProjectRepository
import com.example.prog7314_mobile_app_v2.RoomDB.UserSession.UserSessionRepository
import com.example.prog7314_mobile_app_v2.adapters.ProjectAdapter
import com.example.prog7314_mobile_app_v2.models.ProjectModel
import com.example.prog7314_mobile_app_v2.services.NotificationHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FragmentProjects : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProjectAdapter
    private var projectsList: MutableList<ProjectModel> = mutableListOf()
    // variable to listen for changes to notify user
    private var projectListenerRegistration: ListenerRegistration? = null

    // listener method
    private fun startProjectListener() {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid

        projectListenerRegistration = FirebaseFirestore.getInstance()
            .collection("projects")
            .whereArrayContains("memberUids", uid)
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener

                for (dc in snapshots.documentChanges) {
                    val projectName = dc.document.getString("name") ?: "Project"

                    when (dc.type) {
                        DocumentChange.Type.ADDED -> {
                            NotificationHelper.sendNotification(
                                requireContext(),
                                "New Project Added",
                                "You were added to $projectName"
                            )
                        }
                        DocumentChange.Type.MODIFIED -> {
                            NotificationHelper.sendNotification(
                                requireContext(),
                                "Project Updated",
                                "$projectName has new updates"
                            )
                        }
                        DocumentChange.Type.REMOVED -> {
                            NotificationHelper.sendNotification(
                                requireContext(),
                                "Removed From Project",
                                "You were removed from $projectName"
                            )
                        }
                    }
                }
            }
    }

    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // starting listener for changes to notify user
        startProjectListener()
        val view = inflater.inflate(R.layout.fragment_projects_view, container, false)

        recyclerView = view.findViewById(R.id.taskProjectCardRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val btnCreateProject = view.findViewById<Button>(R.id.btnCreateProject)
        btnCreateProject.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, FragmentCreateProject())
                .addToBackStack(null)
                .commit()

            (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        }

        adapter = ProjectAdapter(
            projectsList,
            { project -> openProjectTasks(project) },
            { project -> showDeleteConfirmation(project) }
        )

        recyclerView.adapter = adapter

        // 🔹 Fetch from API
        fetchProjectsFromApi()

        return view
    }

    private fun fetchProjectsFromApi() {
        Log.d("Projects", "Fragment - Fetching projects from API")
        val repo = UserSessionRepository(requireContext())
        val projectRepo = ProjectRepository(requireContext())

        lifecycleScope.launch {
            val session = repo.getSession()
            if (session == null) {
                Log.e("Projects", "Fragment - No user session found")
                loadProjectsFromRoom(projectRepo)
                return@launch
            }

            Log.d("Projects", "Fragment - User session found")
            val uid = session.uid

            Log.d("Projects", "Fragment - Fetching projects for user: $uid")
            val api = ApiClient.instance.create(ProjectsApi::class.java)

            api.getAllProjectsByUserUid(uid).enqueue(object : Callback<List<ProjectModel>> {
                override fun onResponse(
                    call: Call<List<ProjectModel>>,
                    response: Response<List<ProjectModel>>
                ) {
                    if (response.isSuccessful) {
                        val projects = response.body()
                        if (projects != null) {
                            projectsList.clear()
                            projectsList.addAll(projects.sortedBy { it.name })
                            adapter.updateProjects(projectsList)
                            Log.d("Projects", "Loaded ${projectsList.size} projects from API")
                        }
                    } else {
                        Log.e("Projects", "API returned ${response.code()}")
                        Log.e("Projects", "Fragment - Loading projects from Room")
                        loadProjectsFromRoom(projectRepo)
                    }
                }

                override fun onFailure(call: Call<List<ProjectModel>>, t: Throwable) {
                    Log.e("Projects", "Failed: ${t.message}")
                    loadProjectsFromRoom(projectRepo)
                }
            })
        }
    }

    private fun loadProjectsFromRoom(projectRepo: ProjectRepository) {
        lifecycleScope.launch {
            val localProjects = projectRepo.getAll()

            if (localProjects.isNotEmpty()) {
                Log.d("ROOM_FALLBACK", "Loaded ${localProjects.size} projects from Room")

                projectsList.clear()
                projectsList.addAll(
                    localProjects.map {
                        ProjectModel(
                            projectID = it.projectID,
                            name = it.name,
                            description = "",
                            memberUids = it.memberUids,
                            createdAt = null
                        )
                    }.sortedBy { it.name }
                )

                adapter.updateProjects(projectsList)
            } else {
                Log.e("ROOM_FALLBACK", "No offline projects found to display")
            }
        }
    }

    private fun openProjectTasks(project: ProjectModel) {
        val fragmentTasks = FragmentTasks()
        val bundle = Bundle().apply {
            putString("projectID", project.projectID)
            putString("projectName", project.name)
        }
        fragmentTasks.arguments = bundle

        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragmentTasks)
            .addToBackStack(null)
            .commit()
    }

    private fun showDeleteConfirmation(project: ProjectModel) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.delete_project_title))
            .setMessage(
                getString(R.string.delete_project_message_part_1, project.name) +
                        getString(R.string.delete_project_message_part_2)
            )
            .setPositiveButton(getString(R.string.delete_project_button_yes)) { _, _ ->
                deleteProjectFromApi(project)
            }
            .setNegativeButton(getString(R.string.delete_project_button_no)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun deleteProjectFromApi(project: ProjectModel) {
        val api = ApiClient.instance.create(ProjectsApi::class.java)

        api.deleteProject(project.projectID).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    // Remove project from local list
                    projectsList.removeIf { it.projectID == project.projectID }
                    adapter.updateProjects(projectsList)
                    Log.d("API_SUCCESS", "Deleted project ${project.projectID}")
                } else {
                    Log.e("API_ERROR", "Failed to delete project: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Log.e("API_FAILURE", "Error deleting project: ${t.message}")
            }
        })
    }
    override fun onDestroyView() {
        projectListenerRegistration?.remove()
        super.onDestroyView()
    }

}
