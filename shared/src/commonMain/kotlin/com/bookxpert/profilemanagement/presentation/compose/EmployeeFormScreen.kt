package com.bookxpert.profilemanagement.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bookxpert.profilemanagement.currentTimeMillis
import com.bookxpert.profilemanagement.domain.*
import com.bookxpert.profilemanagement.util.EmployeeValidator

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
    var selectedSkills by remember { mutableStateOf(employee?.skills?.toSet() ?: setOf(Skill.KOTLIN.displayName)) }
    var employmentType by remember { mutableStateOf(employee?.employmentType ?: EmploymentType.FULL_TIME.displayName) }
    var isActive by remember { mutableStateOf(employee?.isActive ?: true) }
    var salary by remember { mutableStateOf(employee?.salary?.let { if (it == 0.0) "" else it.toString() } ?: "75000") }
    var joiningDateMs by remember { mutableStateOf(if (employee != null && employee.joiningDate > 0) employee.joiningDate else currentTimeMillis()) }

    var profileImagePath by remember { mutableStateOf(employee?.profileImagePath) }
    var resumePath by remember { mutableStateOf(employee?.resumePath) }
    var resumeName by remember { mutableStateOf(employee?.resumeName ?: "Sample_Resume.pdf") }
    var resumeSize by remember { mutableStateOf(employee?.resumeSize ?: 1024L * 250) } // ~250 KB default demo
    var resumeMimeType by remember { mutableStateOf(employee?.resumeMimeType ?: "application/pdf") }

    // Focus / Touch state for validation on blur
    var nameTouched by remember { mutableStateOf(false) }
    var emailTouched by remember { mutableStateOf(false) }
    var phoneTouched by remember { mutableStateOf(false) }
    var addressTouched by remember { mutableStateOf(false) }
    var salaryTouched by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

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

    var showPhotoOptions by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (employee == null) "Add New Employee" else "Edit Employee Profile") },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Cancel")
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

            // Profile Photo Avatar
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { showPhotoOptions = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileImagePath != null) {
                            Text("📷", style = MaterialTheme.typography.headlineLarge)
                        } else {
                            Text(
                                text = name.take(1).uppercase().ifEmpty { "?" },
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(onClick = { showPhotoOptions = true }) {
                        Text(if (profileImagePath == null) "Add Photo" else "Change Photo")
                    }
                }
            }

            // Full Name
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

            // Email
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address *") },
                isError = emailTouched && !emailVal.isValid,
                supportingText = { if (emailTouched && !emailVal.isValid) Text(emailVal.errorMessage ?: "") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (!it.isFocused) emailTouched = true }
            )

            // Phone
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number (10 digits) *") },
                isError = phoneTouched && !phoneVal.isValid,
                supportingText = { if (phoneTouched && !phoneVal.isValid) Text(phoneVal.errorMessage ?: "") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (!it.isFocused) phoneTouched = true }
            )

            // Address
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Address *") },
                isError = addressTouched && !addressVal.isValid,
                supportingText = { if (addressTouched && !addressVal.isValid) Text(addressVal.errorMessage ?: "") },
                minLines = 3,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (!it.isFocused) addressTouched = true }
            )

            // Gender Selection
            Text("Gender *", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Gender.entries.forEach { g ->
                    FilterChip(
                        selected = (gender == g.displayName),
                        onClick = { gender = g.displayName },
                        label = { Text(g.displayName) }
                    )
                }
            }

            // Department Selection
            Text("Department *", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Department.entries.forEach { dept ->
                    FilterChip(
                        selected = (department == dept.displayName),
                        onClick = { department = dept.displayName },
                        label = { Text(dept.displayName) }
                    )
                }
            }

            // Skills Multi-Select Chips
            Text("Skills (Select at least one) *", style = MaterialTheme.typography.labelLarge)
            if (!skillsVal.isValid) {
                Text(skillsVal.errorMessage ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Skill.entries.forEach { skill ->
                    val isSelected = selectedSkills.contains(skill.displayName)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            val updated = selectedSkills.toMutableSet()
                            if (isSelected) updated.remove(skill.displayName) else updated.add(skill.displayName)
                            selectedSkills = updated
                        },
                        label = { Text(skill.displayName) }
                    )
                }
            }

            // Employment Type
            Text("Employment Type *", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EmploymentType.entries.forEach { empType ->
                    FilterChip(
                        selected = (employmentType == empType.displayName),
                        onClick = { employmentType = empType.displayName },
                        label = { Text(empType.displayName) }
                    )
                }
            }

            // Active Status Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Active Status", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = isActive, onCheckedChange = { isActive = it })
            }

            // Salary
            OutlinedTextField(
                value = salary,
                onValueChange = { salary = it },
                label = { Text("Annual Salary ($) *") },
                prefix = { Text("$ ") },
                isError = salaryTouched && !salaryVal.isValid,
                supportingText = { if (salaryTouched && !salaryVal.isValid) Text(salaryVal.errorMessage ?: "") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (!it.isFocused) salaryTouched = true }
            )

            // Resume Attachment Component
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Resume / Curriculum Vitae", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    if (resumePath != null || resumeName.isNotEmpty()) {
                        Text("📄 $resumeName (${resumeSize / 1024} KB)", style = MaterialTheme.typography.bodyMedium)
                        Text("Type: $resumeMimeType", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                resumePath = null
                                resumeName = ""
                            }
                        ) {
                            Text("Remove Resume")
                        }
                    } else {
                        Text("No resume attached (Max 5MB PDF/DOCX).", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                resumePath = "/storage/emulated/0/Download/$name-Resume.pdf"
                                resumeName = "$name-Resume.pdf"
                                resumeSize = 1024L * 350
                                resumeMimeType = "application/pdf"
                            }
                        ) {
                            Text("Attach Resume (PDF/DOC)")
                        }
                    }
                }
            }

            // Submit Button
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

        if (showPhotoOptions) {
            AlertDialog(
                onDismissRequest = { showPhotoOptions = false },
                title = { Text("Profile Photo Options") },
                text = { Text("Select photo source for avatar:") },
                confirmButton = {
                    TextButton(onClick = {
                        profileImagePath = "/storage/emulated/0/DCIM/Camera/Avatar_${currentTimeMillis()}.jpg"
                        showPhotoOptions = false
                    }) {
                        Text("Take Photo / Select Gallery")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        profileImagePath = null
                        showPhotoOptions = false
                    }) {
                        Text("Remove Photo")
                    }
                }
            )
        }
    }
}
