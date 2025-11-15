package com.example.wellnessapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessapp.databinding.ItemMoodBinding
import com.example.wellnessapp.model.MoodEntry

class MoodAdapter(private val moods: MutableList<MoodEntry>) :
    RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    inner class MoodViewHolder(val binding: ItemMoodBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val binding = ItemMoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val mood = moods[position]
        holder.binding.apply {
            moodDate.text = "${mood.date} • ${mood.time}"
            moodType.text = mood.mood
            moodNote.text = mood.note?.takeIf { it.isNotBlank() } ?: "No note added"
        }
    }

    override fun getItemCount(): Int = moods.size
}
