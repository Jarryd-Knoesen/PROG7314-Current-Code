package com.example.prog7314_mobile_app_v2.models

data class CreateProjectModel(
    val name: String,
    val description: String?,
    val uid: String   // required by API
)
