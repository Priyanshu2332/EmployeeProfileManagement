package com.bookxpert.profilemanagement.domain.algorithm

import com.bookxpert.profilemanagement.domain.Employee

/**
 * Algorithm A: Duplicate Detection
 *
 * Uses HashSets to maintain lookup indices for normalized emails and phone numbers.
 *
 * Time Complexity:
 * - Lookup: Average O(1) time complexity.
 * - Insertion/Update/Removal: Average O(1) time complexity per record.
 * Space Complexity:
 * - O(N) auxiliary space where N is the total number of employees.
 */
class DuplicateDetector {

    private val emailMap = mutableMapOf<String, Long>()
    private val phoneMap = mutableMapOf<String, Long>()

    /**
     * Normalizes email address by trimming whitespace and converting to lowercase.
     */
    fun normalizeEmail(email: String): String {
        return email.trim().lowercase()
    }

    /**
     * Normalizes phone number by removing non-digits and taking the last 10 digits.
     */
    fun normalizePhone(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return if (digits.length >= 10) digits.takeLast(10) else digits
    }

    /**
     * Rebuilds index from the given list of employees.
     */
    fun rebuildIndex(employees: List<Employee>) {
        emailMap.clear()
        phoneMap.clear()
        for (emp in employees) {
            val normEmail = normalizeEmail(emp.email)
            if (normEmail.isNotEmpty()) {
                emailMap[normEmail] = emp.id
            }
            val normPhone = normalizePhone(emp.phone)
            if (normPhone.isNotEmpty()) {
                phoneMap[normPhone] = emp.id
            }
        }
    }

    /**
     * Checks if normalized email exists for an employee other than [excludeEmployeeId].
     */
    fun isEmailDuplicate(email: String, excludeEmployeeId: Long = 0L): Boolean {
        val normEmail = normalizeEmail(email)
        if (normEmail.isEmpty()) return false
        val existingId = emailMap[normEmail] ?: return false
        return existingId != excludeEmployeeId
    }

    /**
     * Checks if normalized phone exists for an employee other than [excludeEmployeeId].
     */
    fun isPhoneDuplicate(phone: String, excludeEmployeeId: Long = 0L): Boolean {
        val normPhone = normalizePhone(phone)
        if (normPhone.isEmpty()) return false
        val existingId = phoneMap[normPhone] ?: return false
        return existingId != excludeEmployeeId
    }
}
