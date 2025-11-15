# Personal Wellness Tracker

**Android | Kotlin**

## Overview
The **Personal Wellness Tracker** is an Android app designed to help users manage daily health routines and promote overall well-being. It allows users to track habits, log moods, stay hydrated, and monitor wellness trends through an interactive and user-friendly interface.

## Features
1. **Daily Habit Tracker** – Add, edit, and delete daily wellness habits (e.g., drink water, meditate, steps). View daily completion progress.  
2. **Mood Journal with Emoji Selector** – Log moods with date/time and an emoji. Browse past entries in a list or calendar view.  
3. **Hydration Reminder** – Set reminders using Notifications/AlarmManager/WorkManager to drink water at preferred intervals.  
4. **Advanced Feature** – Optional features include:  
   - Home-screen Widget showing today’s habit completion percentage  
   - Sensor Integration (e.g., step counter or shake to log mood)  
   - Simple chart (MPAndroidChart) displaying mood trends over the week  

## Technical Details
- **Architecture:** Fragments and Activities for screen navigation (Habits, Mood Journal, Settings)  
- **Data Persistence:** SharedPreferences for storing user data  
- **Intents:** Explicit and implicit intents for navigation and sharing (e.g., share mood summary)  
- **State Management:** Retains user settings across sessions  
- **Responsive UI:** Supports phones and tablets in both portrait and landscape modes  

## Tools & Technologies
- Android Studio  
- Kotlin  
- MPAndroidChart (for charts)  
- SharedPreferences for data persistence  
- WorkManager / AlarmManager for reminders  

## Installation
1. Clone the repository:  
```bash
git clone https://github.com/SKSaranya-git/Personal-Wellness-Tracker-App.git
