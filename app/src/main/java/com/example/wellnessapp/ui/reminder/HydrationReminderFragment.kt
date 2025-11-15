package com.example.wellnessapp.ui.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.SeekBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.wellnessapp.databinding.FragmentHydrationReminderBinding
import com.example.wellnessapp.reminder.HydrationReminderReceiver
import com.example.wellnessapp.utils.PreferenceManager
import java.util.concurrent.TimeUnit

class HydrationReminderFragment : Fragment() {

    private var _binding: FragmentHydrationReminderBinding? = null
    private val binding get() = _binding!!
    private lateinit var preferenceManager: PreferenceManager

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: Bundle?
    ): android.view.View {
        _binding = FragmentHydrationReminderBinding.inflate(inflater, container, false)
        preferenceManager = PreferenceManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Load saved interval or default
        val savedInterval = preferenceManager.loadHydrationInterval().takeIf { it > 0 } ?: 30
        binding.seekBarInterval.progress = (savedInterval - 10) / 10
        binding.tvSelectedInterval.text = "$savedInterval minutes"

        // SeekBar listener
        binding.seekBarInterval.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val minutes = 10 + progress * 10
                binding.tvSelectedInterval.text = "$minutes minutes"
                preferenceManager.saveHydrationInterval(minutes)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Switch toggles reminder
        binding.switchEnableReminder.setOnCheckedChangeListener { _, isChecked ->
            val interval = 10 + binding.seekBarInterval.progress * 10
            if (isChecked) {
                setReminder(interval)
            } else {
                cancelReminder()
            }
        }
    }

    private fun setReminder(intervalMinutes: Int) {
        if (intervalMinutes <= 0) {
            Toast.makeText(requireContext(), "Enter a valid interval (minutes)", Toast.LENGTH_SHORT).show()
            return
        }

        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val intervalMillis = TimeUnit.MINUTES.toMillis(intervalMinutes.toLong())
        val triggerAtMillis = System.currentTimeMillis() + intervalMillis

        preferenceManager.saveNextHydrationTrigger(triggerAtMillis)

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            intervalMillis,
            pendingIntent
        )

        Toast.makeText(requireContext(), "Reminder set every $intervalMinutes minutes 💧", Toast.LENGTH_SHORT).show()
    }

    private fun cancelReminder() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        preferenceManager.clearHydrationReminder()

        Toast.makeText(requireContext(), "Reminder canceled ❌", Toast.LENGTH_SHORT).show()
        binding.switchEnableReminder.isChecked = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
