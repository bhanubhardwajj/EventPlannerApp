# Personal Event Planner App

A simple Android app for organising upcoming events, trips, and appointments. Built as part of **SIT708 - Pass Task 4.1** at Deakin University.

## Overview

The app lets a user keep track of personal events with a title, category, location and a date/time. Events are stored locally on the device using the Room database, so everything is still there after the app is closed or the phone is restarted.

## Features

- **Add events** with a title, category (Work / Social / Travel / Personal / Health / Other), location, and a date and time picked from native pickers.
- **Dashboard list** of all upcoming events, sorted automatically by date (earliest first).
- **Edit existing events** by tapping any item in the list.
- **Delete events** either from the list item directly or from inside the edit screen.
- **Input validation** — title and date are required, and past dates are blocked when creating a new event.
- **User feedback** through Snackbars on every save / update / delete.
- **Bottom navigation** between the *Events* list and the *Add Event* form.

## Tech Stack

| Area | Choice |
|---|---|
| Language | Kotlin |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 34 |
| Persistence | Room 2.6.1 |
| Navigation | Jetpack Navigation Component 2.7.7 |
| Architecture | MVVM (ViewModel + LiveData + Repository) |
| UI | Material 3, View Binding, RecyclerView, Fragments |
| Async | Kotlin Coroutines |

## Project Structure

```
app/src/main/java/com/deakin/eventplanner/
├── data/
│   ├── Event.kt              # Room entity
│   ├── EventDao.kt           # CRUD interface
│   ├── AppDatabase.kt        # Room database singleton
│   └── EventRepository.kt    # Repository wrapper around the DAO
├── ui/
│   ├── EventViewModel.kt     # Shared ViewModel between fragments
│   ├── list/
│   │   ├── EventListFragment.kt
│   │   └── EventListAdapter.kt
│   └── edit/
│       └── EventEditFragment.kt
├── util/
│   └── DateUtils.kt          # Date formatting helpers
└── MainActivity.kt           # Hosts the NavHost + bottom nav
```

## How to Run

1. Clone this repository.
2. Open the folder in **Android Studio Hedgehog (2023.1.1)** or newer.
3. Let Gradle sync and download the dependencies.
4. Run on an emulator or a physical device with API level 24 or higher.

## How It Works (Quick Walkthrough)

1. The user lands on the **Event List** fragment. The list observes a `LiveData<List<Event>>` from Room, so it updates automatically whenever the database changes.
2. Tapping the floating **+** button (or the *Add Event* tab in the bottom bar) navigates to the **Event Edit** fragment with no arguments — this puts it in "create" mode.
3. The user fills in the form. The date picker has its `minDate` set to today, so past dates can't be picked. An extra check at save time also blocks past timestamps.
4. On save, the event is inserted through the repository on a background coroutine. A Snackbar confirms the action, then navigation pops back to the list.
5. Tapping any list item opens the same edit screen but passes the event's ID as a bundle argument — the fragment loads the existing record and shows it in "edit" mode (with a Delete button visible).

## Validation Rules

- **Title** must not be empty.
- **Date** must be picked (and must not be in the past for new events).
- If a category is somehow left blank, it defaults to "Other".

## Notes

This project was created as a learning exercise for Deakin's SIT708 unit. It's deliberately a small, self-contained app focused on demonstrating CRUD with Room, Jetpack Navigation, and clean MVVM separation rather than being a fully featured calendar app.
