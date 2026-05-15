package com.visiontrack.campusconnect

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.visiontrack.campusconnect.adapters.TimetableAdapter
import com.visiontrack.campusconnect.databinding.ActivityTimetableBinding
import com.visiontrack.campusconnect.models.Timetable
import com.visiontrack.campusconnect.utils.FirebaseHelper
import java.util.Calendar
import java.util.UUID

class TimetableActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTimetableBinding
    private val firebaseHelper = FirebaseHelper()
    private val timetableList = mutableListOf<Timetable>()
    private lateinit var adapter: TimetableAdapter
    private var timetableType: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTimetableBinding.inflate(layoutInflater)
        setContentView(binding.root)

        timetableType = intent.getStringExtra("TYPE") ?: "Class"
        
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "$timetableType Timetable"

        adapter = TimetableAdapter(timetableList, 
            onEditClick = { timetable -> showEditDialog(timetable) },
            onDeleteClick = { timetable -> deleteTimetableEntry(timetable) }
        )
        
        binding.rvTimetable.layoutManager = LinearLayoutManager(this)
        binding.rvTimetable.adapter = adapter

        binding.fabAdd.setOnClickListener {
            showAddDialog()
        }

        loadTimetable()
    }

    private fun loadTimetable() {
        binding.progressBar.visibility = View.VISIBLE
        val uid = firebaseHelper.getCurrentUserUid() ?: return
        
        firebaseHelper.db.collection("timetables")
            .whereEqualTo("userId", uid)
            .whereEqualTo("type", timetableType)
            .get()
            .addOnSuccessListener { result ->
                binding.progressBar.visibility = View.GONE
                timetableList.clear()
                for (document in result) {
                    val entry = document.toObject(Timetable::class.java)
                    entry.id = document.id
                    timetableList.add(entry)
                }
                adapter.notifyDataSetChanged()
                binding.tvEmpty.visibility = if (timetableList.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Error loading timetable", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showAddDialog() {
        showTimetableDialog(null)
    }

    private fun showEditDialog(timetable: Timetable) {
        showTimetableDialog(timetable)
    }

    private fun showTimetableDialog(timetable: Timetable?) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(if (timetable == null) "Add Entry" else "Edit Entry")

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val titleBox = EditText(this)
        titleBox.hint = "Subject/Title"
        titleBox.setText(timetable?.title ?: "")
        layout.addView(titleBox)

        val dayBox = EditText(this)
        dayBox.hint = if (timetableType == "Class") "Day (e.g. Monday)" else "Date"
        dayBox.setText(timetable?.dayOrDate ?: "")
        if (timetableType == "Exam") {
            dayBox.isFocusable = false
            dayBox.setOnClickListener {
                val c = Calendar.getInstance()
                val year = c.get(Calendar.YEAR)
                val month = c.get(Calendar.MONTH)
                val day = c.get(Calendar.DAY_OF_MONTH)

                val dpd = DatePickerDialog(this, { _, year, monthOfYear, dayOfMonth ->
                    val selectedDate = "$year-${monthOfYear + 1}-$dayOfMonth"
                    dayBox.setText(selectedDate)
                }, year, month, day)
                dpd.show()
            }
        }
        layout.addView(dayBox)

        val timeBox = EditText(this)
        timeBox.hint = "Time (e.g. 10:00 AM)"
        timeBox.setText(timetable?.time ?: "")
        layout.addView(timeBox)

        builder.setView(layout)

        builder.setPositiveButton("Save") { _, _ ->
            val title = titleBox.text.toString()
            val day = dayBox.text.toString()
            val time = timeBox.text.toString()

            if (title.isNotEmpty() && day.isNotEmpty() && time.isNotEmpty()) {
                if (timetable == null) {
                    saveTimetableEntry(title, day, time)
                } else {
                    updateTimetableEntry(timetable.id, title, day, time)
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun saveTimetableEntry(title: String, day: String, time: String) {
        val uid = firebaseHelper.getCurrentUserUid() ?: return
        val id = UUID.randomUUID().toString()
        val entry = Timetable(id, timetableType, title, time, day, uid)

        binding.progressBar.visibility = View.VISIBLE
        firebaseHelper.db.collection("timetables").document(id)
            .set(entry)
            .addOnSuccessListener {
                loadTimetable()
                Toast.makeText(this, "Entry saved", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to save", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateTimetableEntry(id: String, title: String, day: String, time: String) {
        binding.progressBar.visibility = View.VISIBLE
        val updates = mapOf(
            "title" to title,
            "dayOrDate" to day,
            "time" to time
        )
        firebaseHelper.db.collection("timetables").document(id)
            .update(updates)
            .addOnSuccessListener {
                loadTimetable()
                Toast.makeText(this, "Entry updated", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteTimetableEntry(timetable: Timetable) {
        binding.progressBar.visibility = View.VISIBLE
        firebaseHelper.db.collection("timetables").document(timetable.id)
            .delete()
            .addOnSuccessListener {
                loadTimetable()
                Toast.makeText(this, "Entry deleted", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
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
