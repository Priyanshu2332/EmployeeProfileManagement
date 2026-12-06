package com.bookxpert.profilemanagement.domain

data class Employee(
    val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String,
    val normalizedPhone: String,
    val address: String,
    val gender: String,
    val department: String,
    val skills: List<String>,
    val employmentType: String,
    val isActive: Boolean = true,
    val joiningDate: Long,
    val salary: Double,
    val profileImagePath: String? = null,
    val resumePath: String? = null,
    val resumeName: String? = null,
    val resumeSize: Long? = null,
    val resumeMimeType: String? = null,
    val createdAt: Long = 0,
    val updatedAt: Long = 0
)