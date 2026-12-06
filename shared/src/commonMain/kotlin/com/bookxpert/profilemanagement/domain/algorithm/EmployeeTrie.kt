package com.bookxpert.profilemanagement.domain.algorithm

import com.bookxpert.profilemanagement.domain.Employee

/**
 * Algorithm D: Prefix Search Trie for Employee Name Lookups
 *
 * Stores employee name tokens in a prefix trie to allow instant prefix-based name searches.
 *
 * Time Complexity:
 * - Insert: O(L) where L is the token length.
 * - Search Prefix: O(P + K) where P is the prefix length and K is the size of matching IDs.
 * Space Complexity:
 * - O(N * L) auxiliary space where N is the total number of names and L is average length.
 */
class EmployeeTrie {

    private class TrieNode {
        val children = mutableMapOf<Char, TrieNode>()
        val employeeIds = mutableSetOf<Long>()
    }

    private val root = TrieNode()

    /**
     * Clears and rebuilds the Trie from the employee list.
     */
    fun rebuild(employees: List<Employee>) {
        root.children.clear()
        root.employeeIds.clear()

        for (emp in employees) {
            insertEmployee(emp)
        }
    }

    private fun insertEmployee(employee: Employee) {
        // Split name into word tokens for flexible prefix search (e.g. "John Doe" -> "john", "doe")
        val tokens = employee.name.lowercase().split("\\s+".toRegex()).filter { it.isNotEmpty() }
        for (token in tokens) {
            var curr = root
            curr.employeeIds.add(employee.id)
            for (char in token) {
                curr = curr.children.getOrPut(char) { TrieNode() }
                curr.employeeIds.add(employee.id)
            }
        }
    }

    /**
     * Returns matching employee IDs for a given prefix.
     */
    fun searchPrefix(prefix: String): Set<Long> {
        val cleanPrefix = prefix.trim().lowercase()
        if (cleanPrefix.isEmpty()) return emptySet()

        var curr = root
        for (char in cleanPrefix) {
            curr = curr.children[char] ?: return emptySet()
        }
        return curr.employeeIds.toSet()
    }
}
