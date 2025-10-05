package com.rashid.edumate.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.rashid.edumate.R
import com.rashid.edumate.models.Assignment
import java.text.SimpleDateFormat
import java.util.*

class AssignmentAdapter(
    private var assignments: MutableList<Assignment> = mutableListOf(),
    private val onAssignmentClick: (Assignment) -> Unit = {},
    private val onOptionsClick: (Assignment) -> Unit = {}
) : RecyclerView.Adapter<AssignmentAdapter.AssignmentViewHolder>() {

    inner class AssignmentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleText: TextView = itemView.findViewById(R.id.assignmentTitleText)
        private val descriptionText: TextView = itemView.findViewById(R.id.assignmentDescriptionText)
        private val dueDateText: TextView = itemView.findViewById(R.id.assignmentDueDateText)
        private val classIdText: TextView = itemView.findViewById(R.id.assignmentClassText)
        private val optionsMenu: ImageView = itemView.findViewById(R.id.assignmentOptionsMenu)

        fun bind(assignment: Assignment) {
            titleText.text = assignment.title
            descriptionText.text = if (assignment.description.length > 100) {
                "${assignment.description.substring(0, 100)}..."
            } else {
                assignment.description
            }
            
            // Format due date
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            dueDateText.text = "Due: ${dateFormat.format(Date(assignment.dueDate))}"
            
            // Display class/subject
            classIdText.text = assignment.classId
            
            // Set click listeners
            itemView.setOnClickListener {
                onAssignmentClick(assignment)
            }
            
            optionsMenu.setOnClickListener {
                onOptionsClick(assignment)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AssignmentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_assignment, parent, false)
        return AssignmentViewHolder(view)
    }

    override fun onBindViewHolder(holder: AssignmentViewHolder, position: Int) {
        holder.bind(assignments[position])
    }

    override fun getItemCount(): Int = assignments.size

    fun updateAssignments(newAssignments: List<Assignment>) {
        assignments.clear()
        assignments.addAll(newAssignments)
        notifyDataSetChanged()
    }

    fun addAssignment(assignment: Assignment) {
        assignments.add(assignment)
        notifyItemInserted(assignments.size - 1)
    }

    fun removeAssignment(position: Int) {
        if (position >= 0 && position < assignments.size) {
            assignments.removeAt(position)
            notifyItemRemoved(position)
        }
    }
}