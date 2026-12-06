package com.bookxpert.profilemanagement.data.local

import com.bookxpert.profilemanagement.domain.Employee

fun EmployeeEntity.toDomain(): Employee {
    return Employee(
        id = id,
        name = name,
        email = email,
        phone = phone,
        normalizedPhone = normalizedPhone,
        address = address,
        gender = gender,
        department = department,
        skills = skills,
        employmentType = employmentType,
        isActive = isActive,
        joiningDate = joiningDate,
        salary = salary,
        profileImagePath = profileImagePath,
        resumePath = resumePath,
        resumeName = resumeName,
        resumeSize = resumeSize,
        resumeMimeType = resumeMimeType,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Employee.toEntity(): EmployeeEntity {
    return EmployeeEntity(
        id = id,
        name = name,
        email = email,
        phone = phone,
        normalizedPhone = normalizedPhone,
        address = address,
        gender = gender,
        department = department,
        skills = skills,
        employmentType = employmentType,
        isActive = isActive,
        joiningDate = joiningDate,
        salary = salary,
        profileImagePath = profileImagePath,
        resumePath = resumePath,
        resumeName = resumeName,
        resumeSize = resumeSize,
        resumeMimeType = resumeMimeType,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}