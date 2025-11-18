package com.example.prog7314_mobile_app_v2

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.appcompat.app.AppCompatActivity
import com.example.prog7314_mobile_app_v2.RoomDB.AppDatabase
import com.example.prog7314_mobile_app_v2.RoomDB.Projects.ProjectEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

class FragmentCreateProject : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_project, container, false)

        val btnCreateProject = view.findViewById<Button>(R.id.btnCreateProject)
        val etProjectName = view.findViewById<EditText>(R.id.etProjectName)

        btnCreateProject.setOnClickListener {
            val projectName = etProjectName.text.toString().trim()

            if (projectName.isNotEmpty()) {
                createProject(projectName)
            }
        }

        return view
    }

    private fun createProject(name: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(requireContext())

            val project = ProjectEntity(
                projectID = "P${System.currentTimeMillis()}", // simple unique ID
                name = name,
                description = "",
                memberUids = emptyList(),
                members = emptyList(),
                tasks = emptyList(),
                isSynced = false
            )

            db.projectDao().insertAll(listOf(project))

            CoroutineScope(Dispatchers.Main).launch {
                println("✅ Project saved in RoomDB successfully")

                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, FragmentProjects())
                    .addToBackStack(null)
                    .commit()

                (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
            }
        }
    }
}
