package com.rashid.edumate

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.rashid.edumate.adapter.AssignmentAdapter
import com.rashid.edumate.models.Assignment
import com.rashid.edumate.repository.AssignmentRepository

class HomeAssignmentActivity : BaseActivity() {
    
    private lateinit var assignmentAdapter: AssignmentAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateText: TextView
    private lateinit var assignmentRepository: AssignmentRepository
    private lateinit var greetingTextView: TextView
    
    companion object {
        const val ADD_ASSIGNMENT_REQUEST_CODE = 1001
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.homeassignment)
        
        // Initialize components
        initializeComponents()
        setupRecyclerView()
        setupClickListeners()
        updateGreeting()
        loadAssignments()
    }
    
    private fun initializeComponents() {
        assignmentRepository = AssignmentRepository()
        
        // Find views
        recyclerView = findViewById(R.id.assignmentsRecyclerView)
        emptyStateText = findViewById(R.id.emptyStateText)
        greetingTextView = findViewById(R.id.greetingText)
    }
    
    private fun setupRecyclerView() {
        assignmentAdapter = AssignmentAdapter(
            onAssignmentClick = { assignment ->
                // Handle assignment item click - could open assignment details
                showAssignmentDetails(assignment)
            },
            onOptionsClick = { assignment ->
                // Handle options menu click - edit/delete assignment
                showAssignmentOptions(assignment)
            }
        )
        
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@HomeAssignmentActivity)
            adapter = assignmentAdapter
        }
    }
    
    private fun setupClickListeners() {
        // Initialize floating action button
        val fabAddAssignment = findViewById<FloatingActionButton>(R.id.fabAddAssignment)
        
        // Set click listener for FAB
        fabAddAssignment.setOnClickListener {
            val intent = Intent(this, AddAssignmentActivity::class.java)
            startActivityForResult(intent, ADD_ASSIGNMENT_REQUEST_CODE)
        }
    }
    
    private fun loadAssignments() {
        // Debug: Check if user is authenticated
        if (!authManager.isUserLoggedIn()) {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_LONG).show()
            showEmptyState()
            return
        }
        
        Toast.makeText(this, "Loading assignments...", Toast.LENGTH_SHORT).show()
        
        assignmentRepository.getUserAssignments { assignments ->
            runOnUiThread {
                if (assignments.isEmpty()) {
                    showEmptyState()
                } else {
                    hideEmptyState()
                    assignmentAdapter.updateAssignments(assignments)
                    Toast.makeText(this, "✅ Loaded ${assignments.size} assignments", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun showEmptyState() {
        recyclerView.visibility = View.GONE
        emptyStateText.visibility = View.VISIBLE
        emptyStateText.text = "No assignments yet.\nTap + to add your first assignment!\n\n👆 Tap here to refresh & debug"
        
        // Add click to refresh with debug info
        emptyStateText.setOnClickListener {
            val user = authManager.getCurrentUser()
            Toast.makeText(this, "🔄 Refreshing for user: ${user?.uid}", Toast.LENGTH_LONG).show()
            loadAssignments()
        }
    }
    
    private fun hideEmptyState() {
        recyclerView.visibility = View.VISIBLE
        emptyStateText.visibility = View.GONE
    }
    
    private fun showAssignmentDetails(assignment: Assignment) {
        AlertDialog.Builder(this)
            .setTitle(assignment.title)
            .setMessage("Class: ${assignment.classId}\n\nDescription: ${assignment.description}")
            .setPositiveButton("OK", null)
            .show()
    }
    
    private fun showAssignmentOptions(assignment: Assignment) {
        val options = arrayOf("View Details", "Edit", "Delete")
        AlertDialog.Builder(this)
            .setTitle("Assignment Options")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showAssignmentDetails(assignment)
                    1 -> {
                        // TODO: Implement edit functionality
                        Toast.makeText(this, "Edit functionality coming soon", Toast.LENGTH_SHORT).show()
                    }
                    2 -> {
                        // TODO: Implement delete functionality
                        Toast.makeText(this, "Delete functionality coming soon", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ADD_ASSIGNMENT_REQUEST_CODE && resultCode == RESULT_OK) {
            // Refresh the assignments list
            loadAssignments()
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
