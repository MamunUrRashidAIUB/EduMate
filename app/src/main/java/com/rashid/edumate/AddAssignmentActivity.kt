package com.rashid.edumate

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import com.rashid.edumate.models.Assignment
import com.rashid.edumate.repository.AssignmentRepository
import java.util.*

class AddAssignmentActivity : BaseActivity() {
    
    private lateinit var assignmentRepository: AssignmentRepository
    
    // UI Elements
    private lateinit var greetingTextView: TextView
    private lateinit var assignmentTitleInput: EditText
    private lateinit var subjectSpinner: Spinner
    private lateinit var descriptionInput: EditText
    private lateinit var dueDateContainer: LinearLayout
    private lateinit var selectedDateText: TextView
    private lateinit var priorityRadioGroup: RadioGroup
    private lateinit var saveButton: Button
    private lateinit var backButton: LinearLayout
    
    private var selectedDueDate: Long = 0
    private var selectedPriority: String = "Medium"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.addassignment)
        
        // Initialize components
        assignmentRepository = AssignmentRepository()
        
        // Initialize UI
        initializeViews()
        setupClickListeners()
        setupSubjectSpinner()
        updateGreeting()
    }
    
    private fun initializeViews() {
        greetingTextView = findViewById(R.id.greetingText)
        assignmentTitleInput = findViewById(R.id.assignmentTitleInput)
        subjectSpinner = findViewById(R.id.subjectSpinner)
        descriptionInput = findViewById(R.id.descriptionInput)
        dueDateContainer = findViewById(R.id.dueDateContainer)
        selectedDateText = findViewById(R.id.selectedDateText)
        priorityRadioGroup = findViewById(R.id.priorityRadioGroup)
        saveButton = findViewById(R.id.saveButton)
        backButton = findViewById(R.id.backButton)
    }
    
    private fun setupClickListeners() {
        // Back button
        backButton.setOnClickListener {
            finish()
        }
        
        // Due date selection
        dueDateContainer.setOnClickListener {
            showDatePicker()
        }
        
        // Priority selection
        priorityRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            selectedPriority = when (checkedId) {
                R.id.lowPriorityRadio -> "Low"
                R.id.mediumPriorityRadio -> "Medium"
                R.id.highPriorityRadio -> "High"
                else -> "Medium"
            }
        }
        
        // Save button
        saveButton.setOnClickListener {
            saveAssignment()
        }
    }
    
    private fun setupSubjectSpinner() {
        // Create sample subjects - in a real app, you'd load these from user's classes
        val subjects = arrayOf("Select Subject", "Mathematics", "Science", "English", "History", "Computer Science", "Physics", "Chemistry", "Biology")
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, subjects)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        subjectSpinner.adapter = adapter
    }
    
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        
        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                selectedDueDate = selectedCalendar.timeInMillis
                
                val dateString = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                selectedDateText.text = "Due: $dateString"
            },
            year, month, day
        )
        
        // Don't allow dates in the past
        datePickerDialog.datePicker.minDate = System.currentTimeMillis()
        datePickerDialog.show()
    }
    
    private fun saveAssignment() {
        val title = assignmentTitleInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val selectedSubjectPosition = subjectSpinner.selectedItemPosition
        val subject = if (selectedSubjectPosition > 0) {
            subjectSpinner.selectedItem.toString()
        } else {
            ""
        }
        
        // Check authentication first
        if (!authManager.isUserLoggedIn()) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_LONG).show()
            return
        }
        
        // Validation
        if (title.isEmpty()) {
            assignmentTitleInput.error = "Assignment title is required"
            assignmentTitleInput.requestFocus()
            return
        }
        
        if (selectedSubjectPosition == 0) {
            Toast.makeText(this, "Please select a subject", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (description.isEmpty()) {
            descriptionInput.error = "Assignment description is required"
            descriptionInput.requestFocus()
            return
        }
        
        if (selectedDueDate == 0L) {
            Toast.makeText(this, "Please select a due date", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Debug info
        Toast.makeText(this, "Saving assignment for user: ${authManager.getUserName()}", Toast.LENGTH_SHORT).show()
        
        // Create assignment model
        val newAssignment = Assignment(
            title = title,
            description = description,
            classId = subject, // Using subject as classId for now
            dueDate = selectedDueDate,
            maxPoints = 100 // Default points
        )
        
        // Debug: Show what we're trying to save
        Toast.makeText(this, "Attempting to save assignment: $title", Toast.LENGTH_SHORT).show()
        
        // Save to Firebase
        assignmentRepository.addAssignment(newAssignment) { success, error ->
            runOnUiThread {
                if (success) {
                    Toast.makeText(this, "✅ Assignment '$title' saved successfully!", Toast.LENGTH_LONG).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(this, "❌ SAVE FAILED: ${error ?: "Unknown error"}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    
    private fun updateGreeting() {
        val userName = authManager.getUserName()
        if (userName.isNotEmpty()) {
            greetingTextView.text = "Hi, $userName"
        } else {
            // If name is not available, try to fetch it again
            val currentUser = authManager.getCurrentUser()
            if (currentUser != null) {
                authManager.checkAuthState { isLoggedIn ->
                    if (isLoggedIn) {
                        runOnUiThread {
                            val updatedName = authManager.getUserName()
                            greetingTextView.text = if (updatedName.isNotEmpty()) {
                                "Hi, $updatedName"
                            } else {
                                "Hi, User"
                            }
                        }
                    }
                }
            } else {
                greetingTextView.text = "Hi, User"
            }
        }
    }
}
