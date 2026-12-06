package com.bookxpert.profilemanagement.domain.algorithm

import com.bookxpert.profilemanagement.domain.Employee

/**
 * Algorithm B: Top-N Highest Salaries using a Min-Heap (PriorityQueue)
 *
 * Implements a true binary Min-Heap of fixed capacity N.
 *
 * Time Complexity:
 * - O(m log n) where m = total employees, n = top count.
 * Space Complexity:
 * - O(n) heap holds at most n entries.
 *
 * Why not sort? Full sort = O(m log m). When n << m (e.g. n=5, m=500)
 * the heap approach is significantly faster and uses constant extra space.
 */
class MinHeap(private val capacity: Int) {
    private val heap = ArrayList<Employee>(capacity + 1)

    fun insert(employee: Employee) {
        if (heap.size < capacity) {
            heap.add(employee)
            upHeap(heap.size - 1)
        } else if (employee.salary > heap[0].salary) {
            heap[0] = employee
            downHeap(0)
        }
    }

    private fun upHeap(i: Int) {
        var curr = i
        while (curr > 0) {
            val parent = (curr - 1) / 2
            if (heap[curr].salary < heap[parent].salary) {
                val temp = heap[curr]
                heap[curr] = heap[parent]
                heap[parent] = temp
                curr = parent
            } else {
                break
            }
        }
    }

    private fun downHeap(i: Int) {
        var curr = i
        val size = heap.size
        while (2 * curr + 1 < size) {
            var left = 2 * curr + 1
            val right = left + 1
            if (right < size && heap[right].salary < heap[left].salary) {
                left = right
            }
            if (heap[curr].salary > heap[left].salary) {
                val temp = heap[curr]
                heap[curr] = heap[left]
                heap[left] = temp
                curr = left
            } else {
                break
            }
        }
    }

    fun toSortedList(): List<Employee> {
        return heap.sortedByDescending { it.salary }
    }
}

object SalaryRanker {
    /**
     * Returns the top [n] employees by salary using a min-heap of size n.
     * Time complexity: O(m log n) where m = total employees, n = top count
     * Space complexity: O(n) heap holds at most n entries
     */
    fun getTopHighestPaid(employees: List<Employee>, topCount: Int = 5): List<Employee> {
        if (employees.isEmpty() || topCount <= 0) return emptyList()
        val minHeap = MinHeap(topCount)
        for (emp in employees) {
            minHeap.insert(emp)
        }
        return minHeap.toSortedList()
    }
}
