package com.example.wellnessapp.ui.mood

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellnessapp.adapter.MoodAdapter
import com.example.wellnessapp.databinding.FragmentMoodJournalBinding
import com.example.wellnessapp.model.MoodEntry
import com.example.wellnessapp.utils.PreferenceManager
import com.example.wellnessapp.viewModel.WellnessViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.*

class MoodJournalFragment : Fragment() {

    private var _binding: FragmentMoodJournalBinding? = null
    private val binding get() = _binding!!

    private lateinit var preferenceManager: PreferenceManager
    private lateinit var moodAdapter: MoodAdapter

    private val viewModel: WellnessViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodJournalBinding.inflate(inflater, container, false)
        preferenceManager = PreferenceManager(requireContext())

        setupRecyclerView()
        setupButtons()
        observeMoods()

        if (viewModel.moods.value.isNullOrEmpty()) {
            val saved = preferenceManager.loadMoods()
            if (saved.isNotEmpty()) viewModel.setMoods(saved)
        }

        return binding.root
    }

    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(mutableListOf())
        binding.recyclerMoods.apply {
            adapter = moodAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupButtons() {
        binding.fabAddMood.setOnClickListener { showAddMoodDialog() }
        binding.btnShareMood.setOnClickListener { shareTodayMood() }
    }

    private fun observeMoods() {
        viewModel.moods.observe(viewLifecycleOwner) { list ->
            moodAdapter = MoodAdapter(list.toMutableList())
            binding.recyclerMoods.adapter = moodAdapter
        }
    }

    private fun showAddMoodDialog() {
        val moods = arrayOf("😊 Happy", "😔 Sad", "😡 Angry", "😨 Stressed", "😎 Relaxed")
        var selectedMood = moods[0]

        val noteInput = EditText(requireContext()).apply {
            hint = "Add a note (optional)"
            setPadding(32, 16, 32, 16)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("How do you feel?")
            .setSingleChoiceItems(moods, 0) { _, which ->
                selectedMood = moods[which]
            }
            .setView(noteInput)
            .setPositiveButton("Save") { _, _ ->
                val now = Date()
                val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(now)
                val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
                val entry = MoodEntry(date, time, selectedMood, noteInput.text.toString())

                viewModel.addMood(entry)
                preferenceManager.saveMoods(viewModel.moods.value ?: mutableListOf())
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun shareTodayMood() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val moods = viewModel.moods.value ?: mutableListOf()
        val todayMoods = moods.filter { it.date == today }

        val summary = if (todayMoods.isNotEmpty()) {
            todayMoods.joinToString("\n") { "• ${it.time} ${it.mood} (${it.note ?: "No note"})" }
        } else {
            "No mood logged today."
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "My mood today:\n$summary")
        }
        startActivity(Intent.createChooser(shareIntent, "Share Mood"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
