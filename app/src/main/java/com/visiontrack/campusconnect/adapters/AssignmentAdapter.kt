package com.visiontrack.campusconnect.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.visiontrack.campusconnect.databinding.ItemAssignmentBinding
import com.visiontrack.campusconnect.models.Assignment

class AssignmentAdapter(
    private val assignments: List<Assignment>,
    private val onDeleteClick: (Assignment) -> Unit
) : RecyclerView.Adapter<AssignmentAdapter.AssignmentViewHolder>() {

    inner class AssignmentViewHolder(val binding: ItemAssignmentBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AssignmentViewHolder {
        val binding = ItemAssignmentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AssignmentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AssignmentViewHolder, position: Int) {
        val assignment = assignments[position]
        with(holder.binding) {
            tvSubject.text = assignment.subject
            tvTitle.text = assignment.title
            tvDueDate.text = "Due: ${assignment.dueDate}"
            
            btnDelete.setOnClickListener {
                onDeleteClick(assignment)
            }
        }
    }

    override fun getItemCount(): Int = assignments.size
}
