package com.example.prog7314_mobile_app_v2

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.prog7314_mobile_app_v2.Retrofit.ApiClient
import com.example.prog7314_mobile_app_v2.Retrofit.ProjectsApi
import com.example.prog7314_mobile_app_v2.RoomDB.UserSession.UserSessionRepository
import com.example.prog7314_mobile_app_v2.models.CreateProjectModel
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FragmentCreateProject : Fragment() {

    private val TAG = "CreateProjectDebug"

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

            Log.d(TAG, "Create button clicked. Entered name: $projectName")

            if (projectName.isNotEmpty()) {
                createProject(projectName)
            } else {
                Log.d(TAG, "Project name is empty. Ignoring.")
            }
        }

        return view
    }

    private fun createProject(name: String) {
        val api = ApiClient.instance.create(ProjectsApi::class.java)
        val repo = UserSessionRepository(requireContext())

        Log.d(TAG, "Starting project creation: $name")

        viewLifecycleOwner.lifecycleScope.launch {
            val session = repo.getSession()

            Log.d(TAG, "Loaded session: $session")

            if (session == null) {
                Log.e(TAG, "No user session found. Cannot create project.")
                return@launch
            }

            val request = CreateProjectModel(
                name = name,
                description = null,
                uid = session.uid
            )


            Log.d(TAG, "Sending request: $request")

            val call = api.createProject(request)

            Log.d(TAG, "Full request URL: ${call.request().url}")

            call.enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    Log.d(TAG, "Response code: ${response.code()}")

                    if (response.isSuccessful) {
                        Log.i(TAG, "Project created successfully")

                        parentFragmentManager.beginTransaction()
                            .replace(R.id.fragment_container, FragmentProjects())
                            .addToBackStack(null)
                            .commit()

                        (requireActivity() as AppCompatActivity)
                            .supportActionBar?.setDisplayHomeAsUpEnabled(true)

                    } else {
                        Log.e(
                            TAG,
                            "Server error: ${response.code()} | ${response.message()} | Body: ${response.errorBody()?.string()}"
                        )
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Log.e(TAG, "Network failure: ${t.message}", t)
                }
            })
        }
    }
}
