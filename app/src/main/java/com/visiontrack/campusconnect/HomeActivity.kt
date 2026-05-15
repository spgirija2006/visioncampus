package com.visiontrack.campusconnect

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.visiontrack.campusconnect.databinding.ActivityHomeBinding
import com.visiontrack.campusconnect.models.Assignment
import com.visiontrack.campusconnect.models.Company
import com.visiontrack.campusconnect.utils.FirebaseHelper
import java.text.SimpleDateFormat
import java.util.*

class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    private val firebaseHelper = FirebaseHelper()
    private var notificationBadge: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        loadUserProfile()

        binding.cardAcademic.setOnClickListener {
            startActivity(Intent(this, AcademicActivity::class.java))
        }

        binding.cardPlacement.setOnClickListener {
            startActivity(Intent(this, PlacementActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        checkNotifications()
    }

    private fun loadUserProfile() {
        val uid = firebaseHelper.getCurrentUserUid() ?: return
        firebaseHelper.db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val name = document.getString("name")
                    binding.tvUserName.text = name
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
    }

    private fun checkNotifications() {
        val uid = firebaseHelper.getCurrentUserUid() ?: return
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = Calendar.getInstance()
        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        today.set(Calendar.MILLISECOND, 0)
        
        var count = 0

        // 1. Check Assignments
        firebaseHelper.db.collection("assignments")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->
                for (document in result) {
                    val assignment = document.toObject(Assignment::class.java)
                    try {
                        val dueDate = sdf.parse(assignment.dueDate)
                        if (dueDate != null) {
                            val diff = dueDate.time - today.timeInMillis
                            val days = diff / (24 * 60 * 60 * 1000)
                            if (days in 0..3) count++
                        }
                    } catch (e: Exception) {}
                }

                // 2. Check Companies - Fetch all user companies and filter 'Applied' in code
                firebaseHelper.db.collection("companies")
                    .whereEqualTo("userId", uid)
                    .get()
                    .addOnSuccessListener { companyResult ->
                        for (document in companyResult) {
                            val company = document.toObject(Company::class.java)
                            if (!company.isApplied) {
                                try {
                                    val lastDate = sdf.parse(company.lastDate)
                                    if (lastDate != null) {
                                        val diff = lastDate.time - today.timeInMillis
                                        val days = diff / (24 * 60 * 60 * 1000)
                                        if (days in 0..3) count++
                                    }
                                } catch (e: Exception) {}
                            }
                        }
                        updateBadge(count)
                    }
                    .addOnFailureListener {
                        updateBadge(count)
                    }
            }
            .addOnFailureListener {
                // Try companies even if assignments fail
                firebaseHelper.db.collection("companies")
                    .whereEqualTo("userId", uid)
                    .get()
                    .addOnSuccessListener { result ->
                        for (document in result) {
                            val company = document.toObject(Company::class.java)
                            if (!company.isApplied) {
                                try {
                                    val lastDate = sdf.parse(company.lastDate)
                                    if (lastDate != null) {
                                        val diff = lastDate.time - today.timeInMillis
                                        val days = diff / (24 * 60 * 60 * 1000)
                                        if (days in 0..3) count++
                                    }
                                } catch (e: Exception) {}
                            }
                        }
                        updateBadge(count)
                    }
            }
    }

    private fun updateBadge(count: Int) {
        notificationBadge?.visibility = if (count > 0) View.VISIBLE else View.GONE
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val notificationItem = menu?.add(0, 1, 0, "Notifications")
        notificationItem?.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        notificationItem?.setActionView(R.layout.layout_notification_icon)
        
        val actionView = notificationItem?.actionView
        notificationBadge = actionView?.findViewById(R.id.tv_badge)
        
        actionView?.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }

        menu?.add(0, 2, 0, "Logout")?.setIcon(android.R.drawable.ic_lock_power_off)?.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER)
        
        checkNotifications()
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            2 -> {
                firebaseHelper.logout()
                startActivity(Intent(this, AuthChoiceActivity::class.java))
                finish()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }
}
