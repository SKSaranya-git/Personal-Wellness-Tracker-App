package com.example.wellnessapp.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.wellnessapp.model.Habit
import com.example.wellnessapp.model.MoodEntry

class WellnessViewModel : ViewModel() {

    private val _habits = MutableLiveData<MutableList<Habit>>(mutableListOf())
    val habits: LiveData<MutableList<Habit>> = _habits

    private val _moods = MutableLiveData<MutableList<MoodEntry>>(mutableListOf())
    val moods: LiveData<MutableList<MoodEntry>> = _moods

    fun setHabits(list: MutableList<Habit>) {
        _habits.value = list
    }

    fun setMoods(list: MutableList<MoodEntry>) {
        _moods.value = list
    }

    fun addHabit(habit: Habit) {
        _habits.value?.let {
            it.add(habit)
            _habits.value = it
        }
    }

    fun updateHabit(index: Int, updatedHabit: Habit) {
        _habits.value?.let {
            if (index in it.indices) {
                it[index] = updatedHabit
                _habits.value = it
            }
        }
    }

    fun removeHabit(index: Int) {
        _habits.value?.let {
            if (index in it.indices) {
                it.removeAt(index)
                _habits.value = it
            }
        }
    }

    fun addMood(mood: MoodEntry) {
        _moods.value?.let {
            it.add(0, mood) // latest first
            _moods.value = it
        }
    }
}
