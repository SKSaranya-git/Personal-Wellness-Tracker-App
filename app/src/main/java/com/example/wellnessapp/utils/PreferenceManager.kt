package com.example.wellnessapp.utils

import android.content.Context
import com.example.wellnessapp.model.Habit
import com.example.wellnessapp.model.MoodEntry
import org.json.JSONArray
import org.json.JSONObject

class PreferenceManager(context: Context) {

    private val prefs = context.getSharedPreferences("WellnessAppPrefs", Context.MODE_PRIVATE)

    // ------------------ HABITS ------------------
    fun saveHabits(habits: List<Habit>) {
        val jsonArray = JSONArray()
        for (habit in habits) {
            val obj = JSONObject()
            obj.put("name", habit.name)
            obj.put("isCompleted", habit.isCompleted)
            jsonArray.put(obj)
        }
        prefs.edit().putString("habits", jsonArray.toString()).apply()
    }

    fun loadHabits(): MutableList<Habit> {
        val habitsJson = prefs.getString("habits", null) ?: return mutableListOf()
        val jsonArray = JSONArray(habitsJson)
        val habits = mutableListOf<Habit>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            habits.add(
                Habit(
                    name = obj.getString("name"),
                    isCompleted = obj.getBoolean("isCompleted")
                )
            )
        }
        return habits
    }

    // ------------------ MOODS ------------------
    fun saveMoods(moods: List<MoodEntry>) {
        val jsonArray = JSONArray()
        for (mood in moods) {
            val obj = JSONObject()
            obj.put("date", mood.date)
            obj.put("time", mood.time)                // <- include time
            obj.put("mood", mood.mood)
            // store note explicitly; allow null via JSONObject.NULL
            if (mood.note != null) obj.put("note", mood.note) else obj.put("note", JSONObject.NULL)
            jsonArray.put(obj)
        }
        prefs.edit().putString("moods", jsonArray.toString()).apply()
    }

    fun loadMoods(): MutableList<MoodEntry> {
        val moodsJson = prefs.getString("moods", null) ?: return mutableListOf()
        val jsonArray = JSONArray(moodsJson)
        val moods = mutableListOf<MoodEntry>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val date = obj.optString("date", "")
            val time = obj.optString("time", "")           // <- read time
            val moodStr = obj.optString("mood", "")
            val note = if (obj.has("note") && !obj.isNull("note")) obj.getString("note") else null
            moods.add(
                MoodEntry(
                    date = date,
                    time = time,
                    mood = moodStr,
                    note = note
                )
            )
        }
        return moods
    }

    // ------------------ HYDRATION REMINDER ------------------
    fun saveHydrationInterval(minutes: Int) {
        prefs.edit().putInt("hydration_interval", minutes).apply()
    }

    fun loadHydrationInterval(): Int {
        return prefs.getInt("hydration_interval", 0)
    }

    fun saveNextHydrationTrigger(triggerAtMillis: Long) {
        prefs.edit().putLong("hydration_next_trigger", triggerAtMillis).apply()
    }

    fun loadNextHydrationTrigger(): Long {
        return prefs.getLong("hydration_next_trigger", 0L)
    }

    fun clearHydrationReminder() {
        prefs.edit()
            .remove("hydration_interval")
            .remove("hydration_next_trigger")
            .apply()
    }
}
