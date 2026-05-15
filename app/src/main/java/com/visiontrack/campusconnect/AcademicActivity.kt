package com.visiontrack.campusconnect

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.visiontrack.campusconnect.adapters.AssignmentAdapter
import com.visiontrack.campusconnect.databinding.ActivityAcademicBinding
import com.visiontrack.campusconnect.models.Assignment
import com.visiontrack.campusconnect.utils.FirebaseHelper
import java.util.Calendar
import java.util.UUID

class AcademicActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAcademicBinding
    private val firebaseHelper = FirebaseHelper()
    private val assignmentsList = mutableListOf<Assignment>()
    private lateinit var adapter: AssignmentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAcademicBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        adapter = AssignmentAdapter(assignmentsList) { assignment ->
            deleteAssignment(assignment)
        }
        
        binding.rvAssignments.layoutManager = LinearLayoutManager(this)
        binding.rvAssignments.adapter = adapter

        binding.btnAddAssignment.setOnClickListener {
            showAddAssignmentDialog()
        }
        
        binding.btnViewClassTimetable.setOnClickListener {
            val intent = Intent(this, TimetableActivity::class.java)
            intent.putExtra("TYPE", "Class")
            startActivity(intent)
        }
        
        binding.btnViewExamTimetable.setOnClickListener {
            val intent = Intent(this, TimetableActivity::class.java)
            intent.putExtra("TYPE", "Exam")
            startActivity(intent)
        }

        loadAssignments()
    }

    private fun loadAssignments() {
        binding.progressBar.visibility = View.VISIBLE
        val uid = firebaseHelper.getCurrentUserUid() ?: return
        
        firebaseHelper.db.collection("assignments")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->
                binding.progressBar.visibility = View.GONE
                assignmentsList.clear()
                for (document in result) {
                    val assignment = document.toObject(Assignment::class.java)
                    assignment.id = document.id
                    assignmentsList.add(assignment)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Error loading assignments: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun showAddAssignmentDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Add Assignment")

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val subjectBox = EditText(this)
        subjectBox.hint = "Subject Name"
        layout.addView(subjectBox)

        val titleBox = EditText(this)
        titleBox.hint = "Assignment Title"
        layout.addView(titleBox)

        val dateBox = EditText(this)
        dateBox.hint = "Due Date"
        dateBox.isFocusable = false
        dateBox.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            val dpd = DatePickerDialog(this, { _, y, m, d ->
                val selectedDate = String.format("%04d-%02d-%02d", y, m + 1, d)
                dateBox.setText(selectedDate)
            }, year, month, day)
            dpd.show()
        }
        layout.addView(dateBox)

        builder.setView(layout)

        builder.setPositiveButton("Save") { dialog, _ ->
            val subject = subjectBox.text.toString()
            val title = titleBox.text.toString()
            val date = dateBox.text.toString()

            if (subject.isNotEmpty() && title.isNotEmpty() && date.isNotEmpty()) {
                saveAssignment(subject, title, date)
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun saveAssignment(subject: String, title: String, date: String) {
        val uid = firebaseHelper.getCurrentUserUid() ?: return
        val id = UUID.randomUUID().toString()
        val assignment = Assignment(id, subject, title, date, uid)

        binding.progressBar.visibility = View.VISIBLE
        firebaseHelper.db.collection("assignments").document(id)
            .set(assignment)
            .addOnSuccessListener {
                loadAssignments()
                Toast.makeText(this, "Assignment saved successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to save: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun deleteAssignment(assignment: Assignment) {
        firebaseHelper.db.collection("assignments").document(assignment.id)
            .delete()
            .addOnSuccessListener {
                loadAssignments()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to delete: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
