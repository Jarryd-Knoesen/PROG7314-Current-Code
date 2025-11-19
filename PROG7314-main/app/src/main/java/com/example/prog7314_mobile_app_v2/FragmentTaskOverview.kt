package com.example.prog7314_mobile_app_v2

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.prog7314_mobile_app_v2.Retrofit.ApiClient
import com.example.prog7314_mobile_app_v2.Retrofit.TasksApi
import com.example.prog7314_mobile_app_v2.adapters.TaskOverviewAdapter
import com.example.prog7314_mobile_app_v2.models.Task
import com.example.prog7314_mobile_app_v2.models.TaskModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Date

class FragmentTaskOverview : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TaskOverviewAdapter
    private var taskList: List<Task> = emptyList()
    private lateinit var searchText: EditText

    private lateinit var tasksApi: TasksApi

    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_task_overview, container, false)

        searchText = view.findViewById(R.id.etFilterSearch)
        recyclerView = view.findViewById(R.id.taskOverviewRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = TaskOverviewAdapter(taskList)
        recyclerView.adapter = adapter

        tasksApi = ApiClient.instance.create(TasksApi::class.java)

        val projectID = arguments?.getString("projectID")
        val projectName = arguments?.getString("projectName")

        getString(R.string.project_task_overview, projectName)
            .also { view.findViewById<TextView>(R.id.txtProjectName).text = it }

        projectID?.let { fetchTasks(it) }

        setupSortHeader(view.findViewById(R.id.header_Task)) { it.name }
        setupSortHeader(view.findViewById(R.id.header_status)) { it.status ?: "" }
        setupSortHeader(view.findViewById(R.id.header_due_date)) { it.dueDate?.time ?: 0L }
        setupSortHeader(view.findViewById(R.id.header_assigned_to)) { it.assignedTo ?: "" }
        setupSortHeader(view.findViewById(R.id.header_description)) { it.description }

        searchText.addTextChangedListener { query ->
            val filteredList = taskList.filter { task ->
                task.name.contains(query.toString(), ignoreCase = true) ||
                        (task.status ?: "").contains(query.toString(), ignoreCase = true) ||
                        (task.dueDate?.toString() ?: "").contains(query.toString(), ignoreCase = true) ||
                        (task.assignedTo ?: "").contains(query.toString(), ignoreCase = true) ||
                        task.description.contains(query.toString(), ignoreCase = true)
            }
            adapter.updateSearchList(filteredList)
        }

        return view
    }

    private fun fetchTasks(projectID: String) {
        tasksApi.getTasksByProject(projectID).enqueue(object : Callback<List<TaskModel>> {
            override fun onResponse(
                call: Call<List<TaskModel>>,
                response: Response<List<TaskModel>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    taskList = response.body()!!.map { model ->
                        Task(
                            taskID = model.id ?: "",
                            name = model.name,
                            description = model.description ?: "",
                            dueDate = model.dueDate ?: Date(),
                            assignedTo = model.assignedTo,
                            colorStatus = model.colorStatus,
                            status = model.status,
                            projectID = projectID
                        )
                    }
                    adapter.updateList(taskList)
                } else {
                    Toast.makeText(requireContext(), "Failed to fetch tasks", Toast.LENGTH_SHORT).show()
                    Log.e("TaskOverview", "API response unsuccessful: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<List<TaskModel>>, t: Throwable) {
                Toast.makeText(requireContext(), "Error fetching tasks", Toast.LENGTH_SHORT).show()
                Log.e("TaskOverview", "API call failed", t)
            }
        })
    }

    private fun <T : Comparable<T>> setupSortHeader(headerView: TextView, selector: (Task) -> T) {
        var ascending = true
        headerView.setOnClickListener {
            val sorted = if (ascending) {
                taskList.sortedBy(selector)
            } else {
                taskList.sortedByDescending(selector)
            }
            ascending = !ascending
            adapter.updateList(sorted)
        }
    }
}
