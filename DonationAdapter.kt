package com.jirashi.app

import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.model.Donation
import java.text.SimpleDateFormat
import java.util.*

class DonationAdapter(private val items: List<Donation>) :
    RecyclerView.Adapter<DonationAdapter.DonationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_donation, parent, false)
        return DonationViewHolder(view)
    }

    override fun onBindViewHolder(holder: DonationViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    class DonationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nicknameText: TextView = itemView.findViewById(R.id.nicknameText)
        private val amountText: TextView = itemView.findViewById(R.id.amountText)
        private val messageText: TextView = itemView.findViewById(R.id.messageText)
        private val dateText: TextView = itemView.findViewById(R.id.dateText)

        fun bind(donation: Donation) {
            nicknameText.text = "👤 ${donation.nickname}"
            amountText.text = "💸 ${donation.amount}원"
            messageText.text = if (donation.message.isNotBlank()) "✉️ ${donation.message}" else ""
            dateText.text = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.KOREA)
                .format(Date(donation.timestamp))
        }
    }
}
