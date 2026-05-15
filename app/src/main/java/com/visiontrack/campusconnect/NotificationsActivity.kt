package com.visiontrack.campusconnect

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.tasks.Tasks
import com.visiontrack.campusconnect.adapters.NotificationAdapter
import com.visiontrack.campusconnect.databinding.ActivityNotificationsBinding
import com.visiontrack.campusconnect.models.Assignment
import com.visiontrack.campusconnect.models.Company
import com.visiontrack.campusconnect.models.Notification
import com.visiontrack.campusconnect.utils.FirebaseHelper
import java.text.SimpleDateFormat
import java.util.*

class NotificationsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationsBinding
    private val firebaseHelper = FirebaseHelper()
    private val notificationsList = mutableListOf<Notification>()
    private lateinit var adapter: NotificationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityNotificationsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        adapter = NotificationAdapter(notificationsList)

        binding.rvNotifications.layoutManager =
            LinearLayoutManager(this)

        binding.rvNotifications.adapter = adapter

        fetchNotifications()
    }

    private fun fetchNotifications() {

        binding.progressBar.visibility = View.VISIBLE

        val uid = firebaseHelper.getCurrentUserUid()

        if (uid == null) {
            binding.progressBar.visibility = View.GONE
            Toast.makeText(
                this,
                "User not logged in",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val sdf = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        val today = Calendar.getInstance().apply {

            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        notificationsList.clear()

        val assignmentsTask =
            firebaseHelper.db.collection("assignments")
                .whereEqualTo("userId", uid)
                .get()

        val companiesTask =
            firebaseHelper.db.collection("companies")
                .whereEqualTo("userId", uid)
                .get()

        Tasks.whenAllComplete(
            assignmentsTask,
            companiesTask
        ).addOnCompleteListener {

            binding.progressBar.visibility = View.GONE

            // Assignments Notifications
            if (assignmentsTask.isSuccessful) {

                for (doc in assignmentsTask.result) {

                    val a =
                        doc.toObject(Assignment::class.java)

                    if (
                        isDueSoon(
                            a.dueDate,
                            sdf,
                            today
                        )
                    ) {

                        notificationsList.add(
                            Notification(
                                "Assignment Due Soon",
                                "${a.title} is due on ${a.dueDate}",
                                "Assignment"
                            )
                        )
                    }
                }
            }

            // Placement Notifications
            if (companiesTask.isSuccessful) {

                for (doc in companiesTask.result) {

                    val c =
                        doc.toObject(Company::class.java)

                    if (
                        isDueSoon(
                            c.lastDate,
                            sdf,
                            today
                        )
                    ) {

                        val status =
                            if (c.isApplied)
                                "Applied"
                            else
                                "Not Applied"

                        notificationsList.add(
                            Notification(
                                "Placement Deadline",
                                "${c.name} deadline is ${c.lastDate} ($status)",
                                "Placement"
                            )
                        )
                    }
                }
            }

            adapter.notifyDataSetChanged()

            binding.tvNoNotifications.visibility =
                if (notificationsList.isEmpty())
                    View.VISIBLE
                else
                    View.GONE
        }
    }

    private fun isDueSoon(
        dateStr: String,
        sdf: SimpleDateFormat,
        today: Calendar
    ): Boolean {

        return try {

            val date = sdf.parse(dateStr)

            if (date != null) {

                val diff =
                    date.time - today.timeInMillis

                val days =
                    diff / (24 * 60 * 60 * 1000)

                days in 0..3

            } else {
                false
            }

        } catch (e: Exception) {

            false
        }
    }

    override fun onOptionsItemSelected(
        item: MenuItem
    ): Boolean {

        if (item.itemId == android.R.id.home) {

            finish()
            return true
        }

        return super.onOptionsItemSelected(item)
    }
}