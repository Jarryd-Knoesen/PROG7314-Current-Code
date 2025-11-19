package com.example.prog7314_mobile_app_v2

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import com.example.prog7314_mobile_app_v2.Retrofit.ApiClient
import com.example.prog7314_mobile_app_v2.Retrofit.TasksApi
import com.example.prog7314_mobile_app_v2.models.ProjectsRepository
import com.example.prog7314_mobile_app_v2.models.Task
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class FragmentTaskEdit : Fragment() {

    private lateinit var tasksApi: TasksApi
    private val TAG = "FragmentTaskEdit"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_task_edit, container, false)
        Log.d(TAG, "onCreateView - FragmentTaskEdit created")

        tasksApi = ApiClient.instance.create(TasksApi::class.java)

        val task = arguments?.getSerializable("task") as? Task
        if (task == null) {
            Log.e(TAG, "No task passed in arguments")
            Toast.makeText(requireContext(), "No task data provided", Toast.LENGTH_SHORT).show()
            return view
        }

        Log.d(TAG, "Editing task: ${task.name}, ID: ${task.taskID}, ProjectID: ${task.projectID}")

        // Populate fields
        task.let {
            val projectName = ProjectsRepository.projects
                .firstOrNull { project -> project.projectID == it.projectID }
                ?.name ?: "Unknown Project"
            Log.d(TAG, "Project name: $projectName")

            view.findViewById<TextView>(R.id.txtProjectName).text =
                getString(R.string.task_project_name, projectName)
            view.findViewById<TextView>(R.id.txtTaskName).text = it.name
            view.findViewById<TextView>(R.id.txtDescription).text = it.description
            view.findViewById<TextView>(R.id.txtAssignedTo).text =
                getString(R.string.task_assigned_to, it.assignedTo)

            val calendar = Calendar.getInstance()
            calendar.time = it.dueDate
            view.findViewById<EditText>(R.id.editTextDay).setText(calendar.get(Calendar.DAY_OF_MONTH).toString())
            view.findViewById<EditText>(R.id.editTextMonth).setText((calendar.get(Calendar.MONTH) + 1).toString())
            view.findViewById<EditText>(R.id.editTextYear).setText(calendar.get(Calendar.YEAR).toString())

            val spinner = view.findViewById<Spinner>(R.id.spinnerStatus)
            val statuses = listOf(
                getString(R.string.status_in_que_to_do),
                getString(R.string.status_doing),
                getString(R.string.status_completed),
                getString(R.string.status_issue_stuck)
            )
            val adapterSpinner = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, statuses)
            adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapterSpinner

            spinner.setSelection(statuses.indexOf(it.status))
            Log.d(TAG, "Current status: ${it.status}")
        }

        // Save changes
        view.findViewById<Button>(R.id.btnSaveChanges).setOnClickListener {
            Log.d(TAG, "Save button clicked")
            task?.let { t ->
                try {
                    val day = view.findViewById<EditText>(R.id.editTextDay).text.toString().toInt()
                    val month = view.findViewById<EditText>(R.id.editTextMonth).text.toString().toInt() - 1
                    val year = view.findViewById<EditText>(R.id.editTextYear).text.toString().toInt()
                    Log.d(TAG, "User input date: $day/${month + 1}/$year")

                    val calendar = Calendar.getInstance()
                    calendar.set(year, month, day)
                    t.dueDate = calendar.time
                    Log.d(TAG, "Task dueDate updated to: ${t.dueDate}")

                    val spinner = view.findViewById<Spinner>(R.id.spinnerStatus)
                    t.status = spinner.selectedItem.toString()
                    t.colorStatus = when (t.status) {
                        getString(R.string.status_completed) -> "#28A745"
                        getString(R.string.status_doing) -> "#007BFF"
                        getString(R.string.status_issue_stuck) -> "#DC3545"
                        else -> "#B0B0B0"
                    }
                    Log.d(TAG, "Task status updated to: ${t.status}, color: ${t.colorStatus}")


                    val taskMap = mapOf(
                        "id" to t.taskID,
                        "name" to t.name,
                        "description" to t.description,
                        "dueDate" to t.dueDate?.toIsoString(),  // <-- ISO 8601 string
                        "assignedTo" to t.assignedTo,
                        "colorStatus" to t.colorStatus,
                        "status" to t.status
                    )

                    Log.d(TAG, "TaskModel to send to API: $taskMap")

                    tasksApi.updateTask(t.projectID, t.taskID, taskMap)
                        .enqueue(object : retrofit2.Callback<Void> {
                            override fun onResponse(call: retrofit2.Call<Void>, response: retrofit2.Response<Void>) {
                                Log.d(TAG, "API Response code: ${response.code()}")
                                if (response.isSuccessful) {
                                    Log.d(TAG, "Task updated successfully via API")
                                    Toast.makeText(requireContext(), "Task updated successfully", Toast.LENGTH_SHORT).show()
                                    parentFragmentManager.popBackStack()
                                } else {
                                    Log.e(TAG, "Failed to update task: ${response.errorBody()?.string()}")
                                    Toast.makeText(requireContext(), "Failed to update task", Toast.LENGTH_SHORT).show()
                                }
                            }

                            override fun onFailure(call: retrofit2.Call<Void>, t: Throwable) {
                                Log.e(TAG, "API call failed", t)
                                Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                            }
                        })
                } catch (e: Exception) {
                    Log.e(TAG, "Exception parsing date or updating task", e)
                    Toast.makeText(requireContext(), "Invalid date entered", Toast.LENGTH_SHORT).show()
                }
            }
        }

        return view
    }
    fun Date.toIsoString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(this)
    }

}
