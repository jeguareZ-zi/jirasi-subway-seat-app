package com.jirashi.app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.Timestamp
import com.jirashi.app.R
import com.jirashi.app.model.EmergencyReport
import java.text.SimpleDateFormat
import java.util.*

class EmergencyReportAdapter(
    private val reportList: List<EmergencyReport>
) : RecyclerView.Adapter<EmergencyReportAdapter.ReportViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_emergency_report, parent, false)
        return ReportViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = reportList[position]
        holder.bind(report)
    }

    override fun getItemCount(): Int = reportList.size

    class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val situationText: TextView = itemView.findViewById(R.id.textSituation)
        private val contentText: TextView = itemView.findViewById(R.id.textContent)
        private val locationText: TextView = itemView.findViewById(R.id.textLocation)
        private val timestampText: TextView = itemView.findViewById(R.id.textTimestamp)

        fun bind(report: EmergencyReport) {
            situationText.text = "🚨 ${report.situation}"
            contentText.text = report.content
            locationText.text = if (report.location.isNotBlank()) "📍 ${report.location}" else ""
            timestampText.text = report.timestamp?.let {
                formatTimestamp(it)
            } ?: "시간 정보 없음"
        }

        private fun formatTimestamp(timestamp: Timestamp): String {
            val sdf = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault())
            return sdf.format(timestamp.toDate())
        }
    }
}
