package com.example.prog7314_mobile_app_v2

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.prog7314_mobile_app_v2.RoomDB.AppDatabase
import com.example.prog7314_mobile_app_v2.RoomDB.Projects.ProjectEntity
import com.example.prog7314_mobile_app_v2.adapters.ProjectAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FragmentProjects : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProjectAdapter
    private var projectsList: MutableList<ProjectEntity> = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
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
            { project -> deleteProject(project) } // simple delete from Room
        )

        recyclerView.adapter = adapter

        // 🔹 Fetch from RoomDB
        fetchProjectsFromRoom()

        return view
    }

    private fun fetchProjectsFromRoom() {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(requireContext())
            val projects = db.projectDao().getAllProjects()

            projectsList.clear()
            projectsList.addAll(projects.sortedBy { it.name })

            CoroutineScope(Dispatchers.Main).launch {
                adapter.updateProjects(projectsList)
                Log.d("ROOM_SUCCESS", "Loaded ${projectsList.size} projects from RoomDB")
            }
        }
    }

    private fun openProjectTasks(project: ProjectEntity) {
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

    private fun deleteProject(project: ProjectEntity) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(requireContext())
            db.projectDao().update(project.copy(isSynced = false)) // mark as unsynced or delete if needed
            projectsList.remove(project)

            CoroutineScope(Dispatchers.Main).launch {
                adapter.updateProjects(projectsList)
            }
        }
    }
}
