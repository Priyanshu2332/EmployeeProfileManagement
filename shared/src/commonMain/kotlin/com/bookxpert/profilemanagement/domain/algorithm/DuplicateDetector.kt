package com.bookxpert.profilemanagement.domain.algorithm

import com.bookxpert.profilemanagement.domain.Employee

/**
 * Algorithm A: Duplicate Detection
 *
 * Checks for duplicate name, email or normalised phone before persist with self-exclusion.
 * Time complexity: O(1) average — HashSet contains()
 * Space complexity: O(n) where n = number of employees
 */
class DuplicateDetector {

    private val nameMap = mutableMapOf<String, Long>()
    private val emailMap = mutableMapOf<String, Long>()
    private val phoneMap = mutableMapOf<String, Long>()

    fun normalizeName(name: String): String {
        return name.trim().lowercase()
    }

    fun normalizeEmail(email: String): String {
        return email.trim().lowercase()
    }

    fun normalizePhone(raw: String): String {
        return raw.replace(Regex("[\\s()\\-+]"), "")
            .removePrefix("91").removePrefix("0")
    }

    fun rebuildIndex(employees: List<Employee>) {
        nameMap.clear()
        emailMap.clear()
        phoneMap.clear()
        for (emp in employees) {
            val normName = normalizeName(emp.name)
            if (normName.isNotEmpty()) {
                nameMap[normName] = emp.id
            }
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

    fun isNameDuplicate(name: String, excludeEmployeeId: Long = 0L): Boolean {
        val normName = normalizeName(name)
        if (normName.isEmpty()) return false
        val existingId = nameMap[normName] ?: return false
        return existingId != excludeEmployeeId
    }

    fun isEmailDuplicate(email: String, excludeEmployeeId: Long = 0L): Boolean {
        val normEmail = normalizeEmail(email)
        if (normEmail.isEmpty()) return false
        val existingId = emailMap[normEmail] ?: return false
        return existingId != excludeEmployeeId
    }

    fun isPhoneDuplicate(phone: String, excludeEmployeeId: Long = 0L): Boolean {
        val normPhone = normalizePhone(phone)
        if (normPhone.isEmpty()) return false
        val existingId = phoneMap[normPhone] ?: return false
        return existingId != excludeEmployeeId
    }
}
