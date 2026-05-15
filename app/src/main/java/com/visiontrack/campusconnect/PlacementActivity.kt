package com.visiontrack.campusconnect

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.InputType
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.visiontrack.campusconnect.adapters.CompanyAdapter
import com.visiontrack.campusconnect.databinding.ActivityPlacementBinding
import com.visiontrack.campusconnect.models.Company
import com.visiontrack.campusconnect.utils.FirebaseHelper
import java.util.Calendar
import java.util.UUID

class PlacementActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPlacementBinding
    private val firebaseHelper = FirebaseHelper()
    private val companiesList = mutableListOf<Company>()
    private lateinit var adapter: CompanyAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlacementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        adapter = CompanyAdapter(companiesList, 
            onEditClick = { company -> showAddCompanyDialog(company) },
            onDeleteClick = { company -> deleteCompany(company) },
            onApplyClick = { company -> applyToCompany(company) }
        )
        
        binding.rvCompanies.layoutManager = LinearLayoutManager(this)
        binding.rvCompanies.adapter = adapter

        binding.fabAddCompany.setOnClickListener {
            showAddCompanyDialog(null)
        }

        loadCompanies()
    }

    private fun loadCompanies() {
        binding.progressBar.visibility = View.VISIBLE
        val uid = firebaseHelper.getCurrentUserUid() ?: return
        
        firebaseHelper.db.collection("companies")
            .whereEqualTo("userId", uid) // Only show YOUR companies
            .get()
            .addOnSuccessListener { result ->
                binding.progressBar.visibility = View.GONE
                companiesList.clear()
                for (document in result) {
                    val company = document.toObject(Company::class.java)
                    company.id = document.id
                    companiesList.add(company)
                }
                adapter.notifyDataSetChanged()
                
                binding.tvEmpty.visibility = if (companiesList.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Error loading companies", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showAddCompanyDialog(company: Company?) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(if (company == null) "Add Company" else "Edit Company")

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val nameBox = EditText(this)
        nameBox.hint = "Company Name"
        nameBox.setText(company?.name ?: "")
        layout.addView(nameBox)

        val cgpaBox = EditText(this)
        cgpaBox.hint = "Required CGPA"
        cgpaBox.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        cgpaBox.setText(company?.requiredCgpa?.toString() ?: "")
        layout.addView(cgpaBox)

        val dateBox = EditText(this)
        dateBox.hint = "Last Date"
        dateBox.isFocusable = false
        dateBox.setText(company?.lastDate ?: "")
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
        
        val roundsBox = EditText(this)
        roundsBox.hint = "Number of Rounds"
        roundsBox.inputType = InputType.TYPE_CLASS_NUMBER
        roundsBox.setText(company?.numRounds?.toString() ?: "")
        layout.addView(roundsBox)
        
        val criteriaBox = EditText(this)
        criteriaBox.hint = "Eligibility Criteria"
        criteriaBox.setText(company?.criteria ?: "")
        layout.addView(criteriaBox)

        val nextRoundBox = EditText(this)
        nextRoundBox.hint = "Next Round Details"
        nextRoundBox.setText(company?.nextRound ?: "")
        layout.addView(nextRoundBox)

        builder.setView(layout)

        builder.setPositiveButton("Save") { _, _ ->
            val name = nameBox.text.toString()
            val cgpa = cgpaBox.text.toString().toDoubleOrNull() ?: 0.0
            val date = dateBox.text.toString()
            val rounds = roundsBox.text.toString().toIntOrNull() ?: 0
            val criteria = criteriaBox.text.toString()
            val nextRound = nextRoundBox.text.toString()

            if (name.isNotEmpty() && date.isNotEmpty()) {
                if (company == null) {
                    saveCompany(name, cgpa, date, rounds, criteria, nextRound)
                } else {
                    updateCompany(company.id, name, cgpa, date, rounds, criteria, nextRound)
                }
            } else {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun saveCompany(name: String, cgpa: Double, date: String, rounds: Int, criteria: String, nextRound: String) {
        val uid = firebaseHelper.getCurrentUserUid() ?: return
        val id = UUID.randomUUID().toString()
        val company = Company(id, name, cgpa, date, rounds, criteria, false, nextRound, uid)

        binding.progressBar.visibility = View.VISIBLE
        firebaseHelper.db.collection("companies").document(id)
            .set(company)
            .addOnSuccessListener {
                loadCompanies()
                Toast.makeText(this, "Company added", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateCompany(id: String, name: String, cgpa: Double, date: String, rounds: Int, criteria: String, nextRound: String) {
        val updates = mapOf(
            "name" to name,
            "requiredCgpa" to cgpa,
            "lastDate" to date,
            "numRounds" to rounds,
            "criteria" to criteria,
            "nextRound" to nextRound
        )
        binding.progressBar.visibility = View.VISIBLE
        firebaseHelper.db.collection("companies").document(id)
            .update(updates)
            .addOnSuccessListener {
                loadCompanies()
                Toast.makeText(this, "Updated successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Update failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteCompany(company: Company) {
        firebaseHelper.db.collection("companies").document(company.id)
            .delete()
            .addOnSuccessListener { loadCompanies() }
    }
    
    private fun applyToCompany(company: Company) {
        binding.progressBar.visibility = View.VISIBLE
        firebaseHelper.db.collection("companies").document(company.id)
            .update("isApplied", true)
            .addOnSuccessListener {
                loadCompanies() // Refreshes view and notifications
                Toast.makeText(this, "Applied mood activated!", Toast.LENGTH_SHORT).show()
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
