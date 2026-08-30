# Experiment 5: SQLite and SharedPreferences Data Persistence

Demonstrates Android Data Persistence using:
1. **SQLite Database**: Validates login credentials and records user tasks.
2. **SharedPreferences**: Manages login session variables (`isLoggedIn`) and App Theme setting configurations (Light/Dark mode toggle).

## Seeded Database Credentials
At database initialization, a default user is automatically pre-seeded inside the database `Users` table:
- **Username**: `admin`
- **Password**: `admin123`

## Features
- Dynamic system theme toggling with instant activity recreation.
- Automatic session restoration on app start (skips Login screen if already authenticated).
- Programmatic SQLite operations: validation query, insert query, and delete query.

## Setup Instructions
1. Open `05_PersistenceApp` in Android Studio.
2. Build, run, and login with `admin` and `admin123`.


## Learning Evaluation Tasks

To evaluate your understanding of SQLite storage and SharedPreferences:
1. **Dynamic Database Password Updates**: Add a form on the Main Activity dashboard that allows the logged-in user to change their password inside the SQLite database (verifying that the old password is correct first).
2. **Custom Welcome Banner Persistence**: Add a setting input field where the user can define a custom welcome message (e.g., "Good morning, Admin!"). Save this string in SharedPreferences so it displays at app startup.
