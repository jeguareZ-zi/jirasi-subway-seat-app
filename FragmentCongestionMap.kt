package com.jirashi.app

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jirashi.app.databinding.FragmentCongestionMapBinding

class FragmentCongestionMap : Fragment() {

    private var _binding: FragmentCongestionMapBinding? = null
    private val binding get() = _binding!!

    private val seatViewModel: SeatItemViewModel by activityViewModels()
    private lateinit var adapter: CarCongestionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCongestionMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 🚇 공통 헤더 삽입
        childFragmentManager.beginTransaction()
            .replace(R.id.headerFragmentContainer, HeaderFragment())
            .commit()

        // 🚃 RecyclerView 설정
        adapter = CarCongestionAdapter()
        binding.congestionRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.congestionRecyclerView.adapter = adapter

        // 🚃 ViewModel에서 seatItems 관찰
        seatViewModel.seatItems.observe(viewLifecycleOwner) { seatList ->
            val grouped = seatList.groupBy { it.carNumber }

            val congestionMap = grouped.mapValues { entry ->
                entry.value.mapNotNull { it.crowdVote }.average().toInt()
            }.toSortedMap()

            adapter.submitList(congestionMap.toList())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// 🚃 혼잡도 표시용 RecyclerView Adapter
class CarCongestionAdapter : RecyclerView.Adapter<CarCongestionAdapter.CarViewHolder>() {

    private var items: List<Pair<Int, Int>> = emptyList()

    fun submitList(newList: List<Pair<Int, Int>>) {
        items = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_car_congestion, parent, false)
        return CarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        val (carNumber, averageCrowd) = items[position]
        holder.bind(carNumber, averageCrowd)
    }

    override fun getItemCount(): Int = items.size

    class CarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val carNumberText: TextView = itemView.findViewById(R.id.carNumberText)
        private val progressBar: ProgressBar = itemView.findViewById(R.id.congestionProgressBar)
        private val congestionValue: TextView = itemView.findViewById(R.id.congestionValue)

        fun bind(carNumber: Int, averageCrowd: Int) {
            carNumberText.text = "${carNumber}호차"
            progressBar.progress = averageCrowd
            congestionValue.text = "혼잡도 ${averageCrowd}%"

            // 혼잡도에 따라 색상 변경
            progressBar.progressDrawable.setTint(
                when {
                    averageCrowd <= 30 -> Color.parseColor("#4CAF50")  // 초록
                    averageCrowd <= 70 -> Color.parseColor("#FFC107")  // 노랑
                    else -> Color.parseColor("#F44336")                // 빨강
                }
            )
        }
    }
}
