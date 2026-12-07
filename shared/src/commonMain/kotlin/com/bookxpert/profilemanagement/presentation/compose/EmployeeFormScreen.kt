package com.bookxpert.profilemanagement.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bookxpert.profilemanagement.currentTimeMillis
import com.bookxpert.profilemanagement.domain.*
import com.bookxpert.profilemanagement.util.EmployeeValidator
import com.bookxpert.profilemanagement.util.formatDate
import com.bookxpert.profilemanagement.util.rememberLocalImageBitmap
import com.bookxpert.profilemanagement.util.rememberMediaPicker

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EmployeeFormScreen(
    employee: Employee? = null,
    onNavigateBack: () -> Unit,
    onSave: (Employee, (Boolean, String?) -> Unit) -> Unit
) {
    var name by remember { mutableStateOf(employee?.name ?: "") }
    var email by remember { mutableStateOf(employee?.email ?: "") }
    var phone by remember { mutableStateOf(employee?.phone ?: "") }
    var address by remember { mutableStateOf(employee?.address ?: "") }
    var gender by remember { mutableStateOf(employee?.gender ?: Gender.MALE.displayName) }
    var department by remember { mutableStateOf(employee?.department ?: Department.ENGINEERING.displayName) }

    val selectedDeptEnum = Department.fromDisplayName(department)
    val availableSkills = selectedDeptEnum.getSkills()

    var selectedSkills by remember {
        mutableStateOf(
            employee?.skills?.toSet() ?: setOf(availableSkills.firstOrNull() ?: "Kotlin")
        )
    }

    // Filter selectedSkills whenever department changes so skills from previous department are removed
    LaunchedEffect(selectedDeptEnum) {
        val validForNewDept = selectedSkills.filter { availableSkills.contains(it) }.toSet()
        if (validForNewDept != selectedSkills) {
            selectedSkills = validForNewDept
        }
    }

    var employmentType by remember { mutableStateOf(employee?.employmentType ?: EmploymentType.FULL_TIME.displayName) }
    var isActive by remember { mutableStateOf(employee?.isActive ?: true) }
    var salary by remember { mutableStateOf(employee?.salary?.let { if (it == 0.0) "" else it.toString() } ?: "") }
    var joiningDateMs by remember { mutableStateOf(if (employee != null && employee.joiningDate > 0) employee.joiningDate else currentTimeMillis()) }

    var profileImagePath by remember { mutableStateOf(employee?.profileImagePath) }
    var resumePath by remember { mutableStateOf(employee?.resumePath) }
    var resumeName by remember { mutableStateOf(employee?.resumeName ?: "") }
    var resumeSize by remember { mutableStateOf(employee?.resumeSize ?: 0L) }
    var resumeMimeType by remember { mutableStateOf(employee?.resumeMimeType ?: "") }

    // Focus / Touch state for validation on blur
    var nameTouched by remember { mutableStateOf(false) }
    var emailTouched by remember { mutableStateOf(false) }
    var phoneTouched by remember { mutableStateOf(false) }
    var addressTouched by remember { mutableStateOf(false) }
    var salaryTouched by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    // Dropdown & Sheet States
    var deptExpanded by remember { mutableStateOf(false) }
    var empTypeExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showPhotoOptions by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val mediaPicker = rememberMediaPicker(
        onPhotoSelected = { path ->
            profileImagePath = path
            snackbarMessage = "Profile photo updated successfully."
        },
        onDocumentSelected = { path, name, size, mimeType ->
            resumePath = path
            resumeName = name
            resumeSize = size
            resumeMimeType = mimeType
            snackbarMessage = "Resume attached: $name"
        },
        onError = { err ->
            snackbarMessage = err
        }
    )

    val profileImageBitmap = rememberLocalImageBitmap(profileImagePath)

    // Validation results
    val nameVal = EmployeeValidator.validateName(name)
    val emailVal = EmployeeValidator.validateEmail(email)
    val phoneVal = EmployeeValidator.validatePhone(phone)
    val addressVal = EmployeeValidator.validateAddress(address)
    val salaryVal = EmployeeValidator.validateSalary(salary)
    val skillsVal = EmployeeValidator.validateSkills(selectedSkills.toList())
    val dateVal = EmployeeValidator.validateJoiningDate(joiningDateMs, currentTimeMillis())

    val isFormValid = nameVal.isValid && emailVal.isValid && phoneVal.isValid &&
            addressVal.isValid && salaryVal.isValid && skillsVal.isValid && dateVal.isValid

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (employee == null) "Add New Employee" else "Edit Employee Profile") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (errorMessage != null) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (snackbarMessage != null) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = snackbarMessage ?: "",
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { snackbarMessage = null }) {
                            Text("Dismiss")
                        }
                    }
                }
            }

            // Profile Photo Avatar (80dp Circular with Icons.Default.CameraAlt overlay badge)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clickable { showPhotoOptions = true }
                    ) {
                        // 1. Circular Avatar (clipped to CircleShape)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profileImageBitmap != null) {
                                Image(
                                    bitmap = profileImageBitmap,
                                    contentDescription = "Profile Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = name.take(1).uppercase().ifEmpty { "?" },
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        // 2. Camera icon overlay badge (placed outside avatar clip, aligned to BottomEnd)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .border(
                                    width = 1.5.dp,
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Change profile photo",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(onClick = { showPhotoOptions = true }) {
                        Text(if (profileImagePath == null) "Add Photo" else "Change Photo")
                    }
                }
            }

            // Full Name (single-line)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name *") },
                isError = nameTouched && !nameVal.isValid,
                supportingText = { if (nameTouched && !nameVal.isValid) Text(nameVal.errorMessage ?: "") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (!it.isFocused) nameTouched = true }
            )

            // Email (email keyboard)
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address *") },
                isError = emailTouched && !emailVal.isValid,
                supportingText = { if (emailTouched && !emailVal.isValid) Text(emailVal.errorMessage ?: "") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (!it.isFocused) emailTouched = true }
            )

            // Phone Number (numeric keyboard, max 10 digits only)
            OutlinedTextField(
                value = phone,
                onValueChange = { if (it.length <= 10 && it.all { char -> char.isDigit() }) phone = it },
                label = { Text("Phone Number (10 digits) *") },
                isError = phoneTouched && !phoneVal.isValid,
                supportingText = { if (phoneTouched && !phoneVal.isValid) Text(phoneVal.errorMessage ?: "") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (!it.isFocused) phoneTouched = true }
            )

            // Address (multiline, 4 visible lines)
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Address *") },
                isError = addressTouched && !addressVal.isValid,
                supportingText = { if (addressTouched && !addressVal.isValid) Text(addressVal.errorMessage ?: "") },
                minLines = 4,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (!it.isFocused) addressTouched = true }
            )

            // Gender (Radio Button Group)
            Text("Gender *", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Gender.entries.forEach { g ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { gender = g.displayName }
                    ) {
                        RadioButton(
                            selected = (gender == g.displayName),
                            onClick = { gender = g.displayName }
                        )
                        Text(g.displayName, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Department (ExposedDropdownMenu)
            Text("Department *", style = MaterialTheme.typography.labelLarge)
            ExposedDropdownMenuBox(
                expanded = deptExpanded,
                onExpandedChange = { deptExpanded = !deptExpanded }
            ) {
                OutlinedTextField(
                    value = department,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Department") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = deptExpanded,
                    onDismissRequest = { deptExpanded = false }
                ) {
                    Department.entries.forEach { dept ->
                        DropdownMenuItem(
                            text = { Text(dept.displayName) },
                            onClick = {
                                department = dept.displayName
                                deptExpanded = false
                            }
                        )
                    }
                }
            }

            // Department-Dependent Skills (Scrollable Multi-select Chips)
            Text("Skills for $department (Select at least one) *", style = MaterialTheme.typography.labelLarge)
            if (!skillsVal.isValid) {
                Text(skillsVal.errorMessage ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(availableSkills) { skillName ->
                    val isSelected = selectedSkills.contains(skillName)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            val updated = selectedSkills.toMutableSet()
                            if (isSelected) updated.remove(skillName) else updated.add(skillName)
                            selectedSkills = updated
                        },
                        label = { Text(skillName) }
                    )
                }
            }

            // Employment Type (ExposedDropdownMenu)
            Text("Employment Type *", style = MaterialTheme.typography.labelLarge)
            ExposedDropdownMenuBox(
                expanded = empTypeExpanded,
                onExpandedChange = { empTypeExpanded = !empTypeExpanded }
            ) {
                OutlinedTextField(
                    value = employmentType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Employment Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empTypeExpanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = empTypeExpanded,
                    onDismissRequest = { empTypeExpanded = false }
                ) {
                    EmploymentType.entries.forEach { empType ->
                        DropdownMenuItem(
                            text = { Text(empType.displayName) },
                            onClick = {
                                employmentType = empType.displayName
                                empTypeExpanded = false
                            }
                        )
                    }
                }
            }

            // Active Status Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Is Active", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = isActive, onCheckedChange = { isActive = it })
            }

            // Joining Date (DatePickerDialog, DD MMM YYYY, no future dates - wrapped in transparent click overlay Box)
            Text("Joining Date *", style = MaterialTheme.typography.labelLarge)
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = formatDate(joiningDateMs),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Joining Date (DD MMM YYYY)") },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Text("📅")
                        }
                    },
                    isError = !dateVal.isValid,
                    supportingText = { if (!dateVal.isValid) Text(dateVal.errorMessage ?: "") },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showDatePicker = true }
                )
            }

            // Salary (numeric with currency prefix, empty by default)
            OutlinedTextField(
                value = salary,
                onValueChange = { salary = it },
                label = { Text("Annual Salary (₹) *") },
                placeholder = { Text("Enter annual salary") },
                prefix = { Text("₹ ") },
                isError = salaryTouched && !salaryVal.isValid,
                supportingText = { if (salaryTouched && !salaryVal.isValid) Text(salaryVal.errorMessage ?: "") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (!it.isFocused) salaryTouched = true }
            )

            // Resume Attachment Component (PDF/DOC/DOCX, Max 5MB)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Resume(PDF, DOC, DOCX · Max 5MB)", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    if (resumePath != null && resumeName.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("📄 $resumeName", style = MaterialTheme.typography.bodyLarge)
                                Text("Size: ${resumeSize / 1024} KB | Type: $resumeMimeType", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            IconButton(onClick = {
                                resumePath = null
                                resumeName = ""
                                resumeSize = 0L
                                resumeMimeType = ""
                            }) {
                                Text("✕", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    } else {
                        Text("No resume attached. Accepted: PDF, DOC, DOCX up to 5 MB.", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                mediaPicker.pickDocument()
                            }
                        ) {
                            Text("Upload Resume Document")
                        }
                    }
                }
            }

            // Submit Button (Disabled until whole form is valid)
            Button(
                onClick = {
                    nameTouched = true
                    emailTouched = true
                    phoneTouched = true
                    addressTouched = true
                    salaryTouched = true

                    if (isFormValid) {
                        isSaving = true
                        val newEmp = Employee(
                            id = employee?.id ?: 0L,
                            name = name.trim(),
                            email = email.trim().lowercase(),
                            phone = phone.trim(),
                            normalizedPhone = phone.filter { it.isDigit() },
                            address = address.trim(),
                            gender = gender,
                            department = department,
                            skills = selectedSkills.toList(),
                            employmentType = employmentType,
                            isActive = isActive,
                            joiningDate = joiningDateMs,
                            salary = salary.toDoubleOrNull() ?: 0.0,
                            profileImagePath = profileImagePath,
                            resumePath = resumePath,
                            resumeName = if (resumePath != null) resumeName else null,
                            resumeSize = if (resumePath != null) resumeSize else null,
                            resumeMimeType = if (resumePath != null) resumeMimeType else null,
                            createdAt = employee?.createdAt ?: 0L,
                            updatedAt = currentTimeMillis()
                        )
                        onSave(newEmp) { success, err ->
                            isSaving = false
                            if (success) {
                                onNavigateBack()
                            } else {
                                errorMessage = err
                            }
                        }
                    }
                },
                enabled = isFormValid && !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(if (employee == null) "Create Employee" else "Save Changes")
                }
            }
        }

        // Photo Options Dialog (Take Photo vs Choose from Gallery)
        if (showPhotoOptions) {
            ModalBottomSheet(
                onDismissRequest = { showPhotoOptions = false },
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Profile Photo Options", style = MaterialTheme.typography.titleLarge)
                    Button(
                        onClick = {
                            mediaPicker.takePhoto()
                            showPhotoOptions = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Take Photo (Camera)")
                    }
                    OutlinedButton(
                        onClick = {
                            mediaPicker.pickGallery()
                            showPhotoOptions = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Choose from Gallery")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        // Material 3 Date Picker Dialog
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = if (joiningDateMs > 0) joiningDateMs else currentTimeMillis(),
                selectableDates = object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                        val todayUtcMidnight = (currentTimeMillis() / 86400000L) * 86400000L
                        return utcTimeMillis <= todayUtcMidnight
                    }
                }
            )

            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let {
                                joiningDateMs = it
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}
