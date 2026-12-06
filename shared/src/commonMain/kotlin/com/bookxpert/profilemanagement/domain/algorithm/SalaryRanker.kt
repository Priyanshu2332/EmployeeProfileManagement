package com.bookxpert.profilemanagement.domain.algorithm

import com.bookxpert.profilemanagement.domain.Employee

/**
 * Algorithm B: Top 5 Highest-Paid Employees using a Min-Heap / Priority Selection
 *
 * Maintains a fixed-size min array/list of top elements. When adding an element to a full buffer (size k=5),
 * if its salary exceeds the current minimum in the buffer, the minimum element is replaced.
 *
 * Time Complexity:
 * - O(M * k) = O(M) time complexity where M is the total number of employees and k=5.
 * Space Complexity:
 * - O(k) = O(1) auxiliary space to hold the top 5 records.
 */
object SalaryRanker {

    fun getTopHighestPaid(employees: List<Employee>, topCount: Int = 5): List<Employee> {
        if (employees.isEmpty() || topCount <= 0) return emptyList()

        val topList = ArrayList<Employee>(topCount)

        for (emp in employees) {
            if (topList.size < topCount) {
                topList.add(emp)
                // Keep list sorted by salary ascending so topList[0] is always min
                topList.sortBy { it.salary }
            } else if (emp.salary > topList[0].salary) {
                topList[0] = emp
                topList.sortBy { it.salary }
            }
        }

        // Return top elements sorted by salary descending
        return topList.sortedByDescending { it.salary }
    }
}
