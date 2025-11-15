package com.example.wellnessapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessapp.databinding.ItemHabitBinding
import com.example.wellnessapp.model.Habit
import com.example.wellnessapp.utils.PreferenceManager

class HabitAdapter(
    private val preferenceManager: PreferenceManager // kept for compatibility, not used for persistence here
) : ListAdapter<Habit, HabitAdapter.HabitViewHolder>(DiffCallback()) {

    // (Habit, position, isChecked)
    private var onItemCheckedChange: ((Habit, Int, Boolean) -> Unit)? = null
    private var onItemEdit: ((Habit, Int) -> Unit)? = null
    private var onItemDelete: ((Habit, Int) -> Unit)? = null

    fun setOnItemCheckedChangeListener(listener: (Habit, Int, Boolean) -> Unit) {
        onItemCheckedChange = listener
    }

    fun setOnItemEditListener(listener: (Habit, Int) -> Unit) {
        onItemEdit = listener
    }

    fun setOnItemDeleteListener(listener: (Habit, Int) -> Unit) {
        onItemDelete = listener
    }

    inner class HabitViewHolder(private val binding: ItemHabitBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(habit: Habit) {
            binding.habitName.text = habit.name

            // Prevent recycled checkbox firing
            binding.habitCheck.setOnCheckedChangeListener(null)
            binding.habitCheck.isChecked = habit.isCompleted

            // Checkbox toggle -> report to fragment
            binding.habitCheck.setOnCheckedChangeListener { _, isChecked ->
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    val updatedHabit = habit.copy(isCompleted = isChecked)
                    onItemCheckedChange?.invoke(updatedHabit, pos, isChecked)
                }
            }

            // Edit button -> report to fragment
            binding.btnEdit.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onItemEdit?.invoke(habit, pos)
                }
            }

            // Delete button -> report to fragment
            binding.btnDelete.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onItemDelete?.invoke(habit, pos)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HabitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private class DiffCallback : DiffUtil.ItemCallback<Habit>() {
        override fun areItemsTheSame(oldItem: Habit, newItem: Habit): Boolean =
            oldItem.name == newItem.name

        override fun areContentsTheSame(oldItem: Habit, newItem: Habit): Boolean =
            oldItem == newItem
    }
}
