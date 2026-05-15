package com.visiontrack.campusconnect.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.visiontrack.campusconnect.R
import com.visiontrack.campusconnect.databinding.ItemCompanyBinding
import com.visiontrack.campusconnect.models.Company

class CompanyAdapter(
    private val companies: List<Company>,
    private val onEditClick: (Company) -> Unit,
    private val onDeleteClick: (Company) -> Unit,
    private val onApplyClick: (Company) -> Unit
) : RecyclerView.Adapter<CompanyAdapter.CompanyViewHolder>() {

    inner class CompanyViewHolder(val binding: ItemCompanyBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompanyViewHolder {
        val binding = ItemCompanyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CompanyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CompanyViewHolder, position: Int) {
        val company = companies[position]
        val context = holder.itemView.context
        with(holder.binding) {
            tvCompanyName.text = company.name
            tvReqCgpa.text = "Req CGPA: ${company.requiredCgpa}"
            tvRounds.text = "Rounds: ${company.numRounds}"
            tvLastDate.text = "Last Date: ${company.lastDate}"
            tvCriteria.text = company.criteria
            
            if (company.nextRound.isNotEmpty()) {
                tvNextRound.text = "Next Round: ${company.nextRound}"
                tvNextRound.visibility = View.VISIBLE
            } else {
                tvNextRound.visibility = View.GONE
            }
            
            val cardRoot = root as com.google.android.material.card.MaterialCardView

            if (company.isApplied) {
                // "Applied Mood" - Green theme
                btnApplyStatus.text = "Applied ✓"
                btnApplyStatus.setTextColor(ContextCompat.getColor(context, R.color.applied_green))
                btnApplyStatus.isEnabled = false
                
                // Card styling for Applied state
                cardRoot.setCardBackgroundColor(ContextCompat.getColor(context, R.color.applied_green_light))
                cardRoot.strokeWidth = 5
                cardRoot.strokeColor = ContextCompat.getColor(context, R.color.applied_green)
            } else {
                // Default Mood - White/Primary theme
                btnApplyStatus.text = "Mark as Applied"
                btnApplyStatus.setTextColor(ContextCompat.getColor(context, R.color.primary))
                btnApplyStatus.isEnabled = true
                
                cardRoot.setCardBackgroundColor(ContextCompat.getColor(context, android.R.color.white))
                cardRoot.strokeWidth = 0
            }

            btnEdit.setOnClickListener { onEditClick(company) }
            btnDelete.setOnClickListener { onDeleteClick(company) }
            btnApplyStatus.setOnClickListener { onApplyClick(company) }
        }
    }

    override fun getItemCount(): Int = companies.size
}
