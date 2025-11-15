package com.example.wellnessapp.ui.habits

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellnessapp.adapter.HabitAdapter
import com.example.wellnessapp.databinding.FragmentHabitsBinding
import com.example.wellnessapp.model.Habit
import com.example.wellnessapp.utils.PreferenceManager
import com.example.wellnessapp.viewModel.WellnessViewModel
import com.google.android.material.snackbar.Snackbar

class HabitsFragment : Fragment() {

    private var _binding: FragmentHabitsBinding? = null
    private val binding get() = _binding!!

    private lateinit var preferenceManager: PreferenceManager
    private lateinit var adapter: HabitAdapter

    private val viewModel: WellnessViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitsBinding.inflate(inflater, container, false)
        preferenceManager = PreferenceManager(requireContext())

        setupRecyclerView()
        setupFab()
        observeHabits()

        // Load saved habits to viewModel if viewModel has none
        if (viewModel.habits.value.isNullOrEmpty()) {
            val saved = preferenceManager.loadHabits()
            if (saved.isNotEmpty()) {
                viewModel.setHabits(saved)
            }
        }

        return binding.root
    }

    private fun setupRecyclerView() {
        adapter = HabitAdapter(preferenceManager) // keep passing pref manager if you want; adapter doesn't persist anymore
        binding.recyclerHabits.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerHabits.adapter = adapter

        // Explicit edit button -> opens edit dialog
        adapter.setOnItemEditListener { habit, index ->
            showEditHabitDialog(habit, index)
        }

        // Explicit delete button -> deletes immediately
        adapter.setOnItemDeleteListener { habit, index ->
            deleteHabit(index)
        }

        // Checkbox toggled -> update viewModel + save + progress
        adapter.setOnItemCheckedChangeListener { habit, index, _ ->
            val current = viewModel.habits.value?.toMutableList() ?: return@setOnItemCheckedChangeListener
            if (index in current.indices) {
                current[index] = habit
                viewModel.setHabits(current)
                preferenceManager.saveHabits(current)
                updateProgress(current)
            }
        }
    }

    private fun setupFab() {
        binding.fabAddHabit.setOnClickListener { showAddHabitDialog() }
    }

    private fun observeHabits() {
        viewModel.habits.observe(viewLifecycleOwner) { habitList ->
            // submit copy so ListAdapter can diff
            adapter.submitList(habitList.toList())
            updateProgress(habitList)
        }
    }

    private fun showAddHabitDialog() {
        val editText = EditText(requireContext()).apply { hint = "Enter habit" }

        AlertDialog.Builder(requireContext())
            .setTitle("New Habit")
            .setView(editText)
            .setPositiveButton("Add") { _, _ ->
                val name = editText.text.toString().trim()
                if (name.isNotBlank()) {
                    val newHabit = Habit(name)
                    viewModel.addHabit(newHabit)
                    // persist and show feedback
                    preferenceManager.saveHabits(viewModel.habits.value ?: mutableListOf())
                    Snackbar.make(binding.root, "Habit added!", Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditHabitDialog(habit: Habit, index: Int) {
        val editText = EditText(requireContext()).apply { setText(habit.name) }

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(editText)
            .setPositiveButton("Save") { _, _ ->
                val newName = editText.text.toString().trim()
                if (newName.isNotBlank()) {
                    val current = viewModel.habits.value?.toMutableList() ?: mutableListOf()
                    if (index in current.indices) {
                        val updated = Habit(newName, current[index].isCompleted)
                        current[index] = updated
                        viewModel.setHabits(current)
                        preferenceManager.saveHabits(current)
                        Snackbar.make(binding.root, "Habit updated!", Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteHabit(index: Int) {
        val current = viewModel.habits.value?.toMutableList() ?: return
        if (index in current.indices) {
            val removedHabit = current[index]
            current.removeAt(index)
            viewModel.setHabits(current)
            preferenceManager.saveHabits(current)
            Snackbar.make(binding.root, "\"${removedHabit.name}\" deleted", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun updateProgress(habitList: List<Habit>) {
        val total = habitList.size
        if (total == 0) {
            binding.habitsProgressText.text = "No habits yet"
            binding.habitsProgressBar.progress = 0
            return
        }
        val completed = habitList.count { it.isCompleted }
        val percentage = (completed * 100) / total
        binding.habitsProgressText.text = "$completed/$total habits completed – $percentage%"
        binding.habitsProgressBar.progress = percentage
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
