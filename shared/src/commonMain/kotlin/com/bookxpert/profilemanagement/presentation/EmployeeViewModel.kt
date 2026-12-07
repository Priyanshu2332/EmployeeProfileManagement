package com.bookxpert.profilemanagement.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookxpert.profilemanagement.currentTimeMillis
import com.bookxpert.profilemanagement.domain.*
import com.bookxpert.profilemanagement.domain.algorithm.DuplicateDetector
import com.bookxpert.profilemanagement.domain.algorithm.EmployeeTrie
import com.bookxpert.profilemanagement.domain.algorithm.SalaryRanker
import com.bookxpert.profilemanagement.domain.algorithm.UndoDeleteManager
import com.bookxpert.profilemanagement.util.EmployeeValidator
import com.bookxpert.profilemanagement.util.PdfExporter
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardStats(
    val totalEmployees: Int = 0,
    val activeEmployees: Int = 0,
    val inactiveEmployees: Int = 0,
    val departmentCounts: Map<String, Int> = emptyMap()
)

data class FilterState(
    val query: String = "",
    val departments: Set<Department> = emptySet(),
    val employmentTypes: Set<EmploymentType> = emptySet(),
    val statuses: Set<Boolean> = emptySet(),
    val sortOrder: SortOrder = SortOrder.NAME_ASC
)

class EmployeeViewModel(
    private val repository: EmployeeRepository
) : ViewModel() {

    private val duplicateDetector = DuplicateDetector()
    private val employeeTrie = EmployeeTrie()
    private val undoDeleteManager = UndoDeleteManager()
    private val pdfExporter = PdfExporter()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedDepartments = MutableStateFlow<Set<Department>>(emptySet())
    val selectedDepartments: StateFlow<Set<Department>> = _selectedDepartments.asStateFlow()

    private val _selectedEmploymentTypes = MutableStateFlow<Set<EmploymentType>>(emptySet())
    val selectedEmploymentTypes: StateFlow<Set<EmploymentType>> = _selectedEmploymentTypes.asStateFlow()

    private val _selectedStatuses = MutableStateFlow<Set<Boolean>>(emptySet())
    val selectedStatuses: StateFlow<Set<Boolean>> = _selectedStatuses.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.NAME_ASC)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private val _undoAvailable = MutableStateFlow(false)
    val undoAvailable: StateFlow<Boolean> = _undoAvailable.asStateFlow()

    // Pagination state (Page size = 20)
    private val _pageSize = 20
    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val allEmployeesFlow = repository.getAllEmployees().onEach { list ->
        duplicateDetector.rebuildIndex(list)
        employeeTrie.rebuild(list)
    }

    private val filterStateFlow: Flow<FilterState> = combine(
        _searchQuery,
        _selectedDepartments,
        _selectedEmploymentTypes,
        _selectedStatuses,
        _sortOrder
    ) { query, depts, types, statuses, sort ->
        FilterState(query, depts, types, statuses, sort)
    }

    private val rawFilteredEmployees: StateFlow<List<Employee>> = combine(
        allEmployeesFlow,
        filterStateFlow
    ) { employees, filter ->

        var result = employees

        // 1. Search Query filtering (using Trie prefix search if matched, else fallback)
        if (filter.query.isNotBlank()) {
            val trieMatches = employeeTrie.searchPrefix(filter.query)
            result = if (trieMatches.isNotEmpty()) {
                result.filter { emp -> trieMatches.contains(emp.id) }
            } else {
                val q = filter.query.lowercase()
                result.filter { emp ->
                    emp.name.lowercase().contains(q) ||
                            emp.email.lowercase().contains(q) ||
                            emp.department.lowercase().contains(q)
                }
            }
        }

        // 2. Department multi-select filtering (OR within category)
        if (filter.departments.isNotEmpty()) {
            val deptNames = filter.departments.map { it.displayName }.toSet()
            result = result.filter { deptNames.contains(it.department) }
        }

        // 3. Employment Type multi-select filtering (OR within category)
        if (filter.employmentTypes.isNotEmpty()) {
            val typeNames = filter.employmentTypes.map { it.displayName }.toSet()
            result = result.filter { typeNames.contains(it.employmentType) }
        }

        // 4. Status multi-select filtering (Active / Inactive) combined with AND across categories
        if (filter.statuses.isNotEmpty()) {
            result = result.filter { filter.statuses.contains(it.isActive) }
        }

        // 5. Sorting
        result = when (filter.sortOrder) {
            SortOrder.NAME_ASC -> result.sortedBy { it.name.lowercase() }
            SortOrder.NAME_DESC -> result.sortedByDescending { it.name.lowercase() }
            SortOrder.JOINING_DATE_NEWEST -> result.sortedByDescending { it.joiningDate }
            SortOrder.JOINING_DATE_OLDEST -> result.sortedBy { it.joiningDate }
            SortOrder.SALARY_HIGHEST -> result.sortedByDescending { it.salary }
            SortOrder.SALARY_LOWEST -> result.sortedBy { it.salary }
        }

        result
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Paginated filtered employees list (Page size = 20)
    val filteredEmployees: StateFlow<List<Employee>> = combine(
        rawFilteredEmployees,
        _currentPage
    ) { list, page ->
        list.take(page * _pageSize)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val hasMoreEmployees: StateFlow<Boolean> = combine(
        rawFilteredEmployees,
        _currentPage
    ) { list, page ->
        page * _pageSize < list.size
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    fun loadMore() {
        if (hasMoreEmployees.value) {
            _currentPage.value += 1
        }
    }

    private val _topNCount = MutableStateFlow(5)
    val topNCount: StateFlow<Int> = _topNCount.asStateFlow()

    val top5HighestPaid: StateFlow<List<Employee>> = combine(
        rawFilteredEmployees,
        _topNCount
    ) { list, n ->
        SalaryRanker.getTopHighestPaid(list, n)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun incrementTopN() {
        if (_topNCount.value < 10) {
            _topNCount.value += 1
        }
    }

    fun decrementTopN() {
        if (_topNCount.value > 1) {
            _topNCount.value -= 1
        }
    }

    val dashboardStats: StateFlow<DashboardStats> = rawFilteredEmployees.map { list ->
        val total = list.size
        val active = list.count { it.isActive }
        val inactive = total - active
        val deptCounts = list.groupBy { it.department }
            .mapValues { it.value.size }
        DashboardStats(
            totalEmployees = total,
            activeEmployees = active,
            inactiveEmployees = inactive,
            departmentCounts = deptCounts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardStats()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        _currentPage.value = 1
    }

    fun toggleDepartmentFilter(dept: Department) {
        val current = _selectedDepartments.value.toMutableSet()
        if (current.contains(dept)) current.remove(dept) else current.add(dept)
        _selectedDepartments.value = current
        _currentPage.value = 1
    }

    fun toggleEmploymentTypeFilter(type: EmploymentType) {
        val current = _selectedEmploymentTypes.value.toMutableSet()
        if (current.contains(type)) current.remove(type) else current.add(type)
        _selectedEmploymentTypes.value = current
        _currentPage.value = 1
    }

    fun toggleStatusFilter(status: Boolean) {
        val current = _selectedStatuses.value.toMutableSet()
        if (current.contains(status)) current.remove(status) else current.add(status)
        _selectedStatuses.value = current
        _currentPage.value = 1
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
        _currentPage.value = 1
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedDepartments.value = emptySet()
        _selectedEmploymentTypes.value = emptySet()
        _selectedStatuses.value = emptySet()
        _sortOrder.value = SortOrder.NAME_ASC
        _currentPage.value = 1
    }

    fun addEmployee(employee: Employee, onResult: (Boolean, String?) -> Unit) {
        if (duplicateDetector.isNameDuplicate(employee.name)) {
            onResult(false, "An employee with this name already exists.")
            return
        }
        if (duplicateDetector.isEmailDuplicate(employee.email)) {
            onResult(false, "An employee with this email address already exists.")
            return
        }
        if (duplicateDetector.isPhoneDuplicate(employee.phone)) {
            onResult(false, "An employee with this phone number already exists.")
            return
        }
        viewModelScope.launch {
            val now = currentTimeMillis()
            val toSave = employee.copy(
                name = employee.name.trim(),
                email = EmployeeValidator.validateEmail(employee.email).let { employee.email.trim().lowercase() },
                normalizedPhone = duplicateDetector.normalizePhone(employee.phone),
                createdAt = if (employee.createdAt <= 0) now else employee.createdAt,
                updatedAt = now
            )
            repository.addEmployee(toSave)
            onResult(true, null)
        }
    }

    fun updateEmployee(employee: Employee, onResult: (Boolean, String?) -> Unit) {
        if (duplicateDetector.isNameDuplicate(employee.name, excludeEmployeeId = employee.id)) {
            onResult(false, "An employee with this name already exists.")
            return
        }
        if (duplicateDetector.isEmailDuplicate(employee.email, excludeEmployeeId = employee.id)) {
            onResult(false, "An employee with this email address already exists.")
            return
        }
        if (duplicateDetector.isPhoneDuplicate(employee.phone, excludeEmployeeId = employee.id)) {
            onResult(false, "An employee with this phone number already exists.")
            return
        }
        viewModelScope.launch {
            val now = currentTimeMillis()
            val toSave = employee.copy(
                name = employee.name.trim(),
                email = employee.email.trim().lowercase(),
                normalizedPhone = duplicateDetector.normalizePhone(employee.phone),
                updatedAt = now
            )
            repository.updateEmployee(toSave)
            onResult(true, null)
        }
    }

    fun deleteEmployee(employee: Employee) {
        val now = currentTimeMillis()
        undoDeleteManager.pushDeleted(employee, now)
        _undoAvailable.value = true

        viewModelScope.launch {
            repository.deleteEmployee(employee)
        }
    }

    fun undoDelete() {
        val now = currentTimeMillis()
        val toRestore = undoDeleteManager.popUndo(now)
        _undoAvailable.value = undoDeleteManager.isUndoAvailable(now)
        if (toRestore != null) {
            viewModelScope.launch {
                repository.addEmployee(toRestore)
            }
        }
    }

    suspend fun getPdfReportBytes(): ByteArray {
        val employees = rawFilteredEmployees.value
        val stats = dashboardStats.value
        return pdfExporter.generatePdfBytes(employees, stats.departmentCounts)
    }
}
