package com.bookxpert.profilemanagement.domain.algorithm

import com.bookxpert.profilemanagement.domain.Employee

/**
 * Algorithm A: Duplicate Detection
 *
 * Checks for duplicate email or normalised phone before persist.
 * Time complexity: O(1) average — HashSet contains()
 * Space complexity: O(n) where n = number of employees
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
     * Normalizes phone by removing spaces, dashes, parentheses, plus signs,
     * removing applicable '91' and leading '0' prefixes.
     */
    fun normalizePhone(raw: String): String {
        return raw.replace(Regex("[\\s()\\-+]"), "")
            .removePrefix("91").removePrefix("0")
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
