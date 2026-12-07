package com.bookxpert.profilemanagement.util

import com.bookxpert.profilemanagement.domain.Department
import com.bookxpert.profilemanagement.domain.EmploymentType
import com.bookxpert.profilemanagement.domain.Gender

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

object EmployeeValidator {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[Za-z]{2,}$")

    fun validateName(name: String): ValidationResult {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> ValidationResult(false, "Full name is required")
            trimmed.length < 3 -> ValidationResult(false, "Name must be at least 3 characters")
            else -> ValidationResult(true)
        }
    }

    fun validateEmail(email: String): ValidationResult {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> ValidationResult(false, "Email address is required")
            !EMAIL_REGEX.matches(trimmed) -> ValidationResult(false, "Enter a valid email address (e.g. user@domain.com)")
            else -> ValidationResult(true)
        }
    }

    fun validatePhone(phone: String): ValidationResult {
        val digits = phone.filter { it.isDigit() }
        val normalized = if (digits.length >= 10) digits.takeLast(10) else digits
        return when {
            phone.isBlank() -> ValidationResult(false, "Phone number is required")
            normalized.length != 10 -> ValidationResult(false, "Phone number must contain exactly 10 digits")
            else -> ValidationResult(true)
        }
    }

    fun validateAddress(address: String): ValidationResult {
        val trimmed = address.trim()
        return when {
            trimmed.isEmpty() -> ValidationResult(false, "Address is required")
            trimmed.length < 6 -> ValidationResult(false, "Address must be at least 6 characters")
            else -> ValidationResult(true)
        }
    }

    fun validateGender(gender: String): ValidationResult {
        return if (gender.isBlank()) ValidationResult(false, "Please select a gender") else ValidationResult(true)
    }

    fun validateDepartment(department: String): ValidationResult {
        return if (department.isBlank()) ValidationResult(false, "Please select a department") else ValidationResult(true)
    }

    fun validateSkills(skills: List<String>): ValidationResult {
        return if (skills.isEmpty()) ValidationResult(false, "Select at least one skill") else ValidationResult(true)
    }

    fun validateEmploymentType(type: String): ValidationResult {
        return if (type.isBlank()) ValidationResult(false, "Please select employment type") else ValidationResult(true)
    }

    fun validateJoiningDate(dateMs: Long, currentTimeMs: Long): ValidationResult {
        if (dateMs <= 0) return ValidationResult(false, "Joining date is required")
        val todayStartOfDay = (currentTimeMs / 86400000L) * 86400000L
        val dateStartOfDay = (dateMs / 86400000L) * 86400000L
        return when {
            dateStartOfDay > todayStartOfDay -> ValidationResult(false, "Joining date cannot be in the future")
            else -> ValidationResult(true)
        }
    }

    fun validateSalary(salaryStr: String): ValidationResult {
        val parsed = salaryStr.toDoubleOrNull()
        return when {
            salaryStr.isBlank() -> ValidationResult(false, "Salary is required")
            parsed == null || parsed <= 0.0 -> ValidationResult(false, "Salary must be a positive number")
            else -> ValidationResult(true)
        }
    }
}
