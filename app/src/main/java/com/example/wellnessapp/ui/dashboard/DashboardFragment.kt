package com.example.wellnessapp.ui.dashboard

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.wellnessapp.R
import com.example.wellnessapp.model.Habit
import com.example.wellnessapp.model.MoodEntry
import com.example.wellnessapp.utils.PreferenceManager
import com.example.wellnessapp.viewModel.WellnessViewModel
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry

class DashboardFragment : Fragment() {

    private val viewModel: WellnessViewModel by activityViewModels()
    private lateinit var tvNextReminder: TextView
    private lateinit var pieChart: PieChart
    private lateinit var progressBar: ProgressBar
    private lateinit var progressText: TextView
    private lateinit var preferenceManager: PreferenceManager
    private var countdownTimer: CountDownTimer? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)

        pieChart = view.findViewById(R.id.moodPieChart)
        tvNextReminder = view.findViewById(R.id.countdownText)
        progressBar = view.findViewById(R.id.progressBar)
        progressText = view.findViewById(R.id.progressText)

        preferenceManager = PreferenceManager(requireContext())

        // Load saved data into ViewModel
        viewModel.setHabits(preferenceManager.loadHabits().toMutableList())
        viewModel.setMoods(preferenceManager.loadMoods().toMutableList())

        setupMoodChart()
        observeHabits()
        startCountdown()

        return view
    }

    private fun setupMoodChart() {
        pieChart.apply {
            description.isEnabled = false
            legend.isEnabled = true
            isDrawHoleEnabled = true
            setHoleColor(android.R.color.transparent)
            transparentCircleRadius = 55f
            holeRadius = 45f
        }

        viewModel.moods.observe(viewLifecycleOwner) { moods ->
            if (moods.isEmpty()) {
                pieChart.clear()
                return@observe
            }

            val moodCounts = moods.groupingBy { it.mood }.eachCount()

            val entries = moodCounts.map { (mood, count) ->
                PieEntry(count.toFloat(), mood)
            }

            val dataSet = PieDataSet(entries, getString(R.string.mood_trends)).apply {
                colors = listOf(
                    "#FFEB3B".toColorInt(), // yellow
                    "#03A9F4".toColorInt(), // blue
                    "#4CAF50".toColorInt(), // green
                    "#F44336".toColorInt(), // red
                    "#9C27B0".toColorInt()  // purple
                )
                valueTextSize = 12f
                valueTextColor = android.graphics.Color.WHITE
            }

            pieChart.data = PieData(dataSet)
            pieChart.invalidate()

            // Save moods whenever updated
            preferenceManager.saveMoods(moods)
        }
    }

    private fun observeHabits() {
        viewModel.habits.observe(viewLifecycleOwner) { habits ->
            if (habits.isEmpty()) {
                progressBar.progress = 0
                progressText.text = getString(R.string.no_habits_yet)
                return@observe
            }

            val completed = habits.count { it.isCompleted }
            val total = habits.size
            val percentage = (completed * 100) / total

            progressBar.progress = percentage
            progressText.text = "$completed/$total habits completed – $percentage%"

            // Save habits whenever updated
            preferenceManager.saveHabits(habits)
        }
    }

    private fun startCountdown() {
        val intervalMinutes = preferenceManager.loadHydrationInterval()
        val triggerAtMillis = preferenceManager.loadNextHydrationTrigger()

        if (intervalMinutes <= 0 || triggerAtMillis == 0L) {
            tvNextReminder.text = getString(R.string.no_reminder_set)
            return
        }

        val now = System.currentTimeMillis()
        var millisUntilTrigger = triggerAtMillis - now

        if (millisUntilTrigger <= 0) {
            millisUntilTrigger = intervalMinutes * 60 * 1000L
            preferenceManager.saveNextHydrationTrigger(now + millisUntilTrigger)
        }

        countdownTimer?.cancel()
        countdownTimer = object : CountDownTimer(millisUntilTrigger, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = (millisUntilFinished / 1000) / 60
                val seconds = (millisUntilFinished / 1000) % 60
                tvNextReminder.text = getString(
                    R.string.next_reminder_countdown,
                    minutes,
                    seconds
                )
            }

            override fun onFinish() {
                tvNextReminder.text = getString(R.string.reminder_time)
            }
        }.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countdownTimer?.cancel()
    }
}
