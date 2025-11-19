package com.example.prog7314_mobile_app_v2.models

import java.util.Date

data class TaskModel(
    val id: String? = null,
    val name: String,
    val description: String? = null,
    var dueDate: Date? = null,
    val assignedTo: String?,
    val colorStatus: String,
    val status: String?
) {
    companion object {
        fun fromTask(task: Task): TaskModel {
            return TaskModel(
                id = task.taskID,
                name = task.name,
                description = task.description,
                dueDate = task.dueDate,
                assignedTo = task.assignedTo,
                colorStatus = task.colorStatus,
                status = task.status
            )
        }
    }
}
