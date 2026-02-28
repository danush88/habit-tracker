# 🌱 HabitFlow — Behavioral Intelligence Tracker

A full-stack Java habit tracker with beautiful UI, behavioral insights, gamification, and real-time feedback.

## Features

- **Clean Dashboard** — See all habits at a glance with progress rings and weekly bars
- **Auto Streak Calculation** — Streaks computed automatically from completion history
- **Smart Insights** — Personalized suggestions: top performers, struggling habits, streak alerts
- **Gamification** — Points (10 base + streak bonuses), XP levels, and 8 unlockable badges
- **Beautiful UI** — Dark modern design with animations, sparkle effects, and toast notifications
- **Real-time Updates** — Instant feedback on every action

## Tech Stack

- **Backend**: Pure Java (no frameworks), `com.sun.net.httpserver` HTTP server
- **Frontend**: Vanilla HTML/CSS/JavaScript — single beautiful page
- **Storage**: JSON file persistence (no database needed)
- **JSON**: Hand-rolled serializer/parser (zero dependencies)

## Project Structure

```
habit-tracker/
├── pom.xml
├── run.sh
└── src/main/
    ├── java/com/habittracker/
    │   ├── Main.java                    ← Entry point
    │   ├── model/
    │   │   ├── Habit.java               ← Habit model with streak logic
    │   │   └── UserProfile.java         ← Gamification: XP, levels, badges
    │   ├── service/
    │   │   └── HabitService.java        ← Business logic & insights engine
    │   ├── server/
    │   │   └── HabitServer.java         ← HTTP REST API server
    │   └── util/
    │       └── JsonUtil.java            ← Zero-dependency JSON (de)serializer
    └── resources/static/
        └── index.html                   ← Complete frontend (1 file)
```

## REST API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/habits` | Get all habits |
| POST | `/api/habits` | Create a new habit |
| PUT | `/api/habits/{id}` | Update a habit |
| DELETE | `/api/habits/{id}` | Delete a habit |
| POST | `/api/habits/toggle/{id}` | Toggle today's completion |
| GET | `/api/stats` | Get dashboard stats |
| GET | `/api/insights` | Get behavioral insights |

## Build & Run

### Option 1: Shell Script
```bash
chmod +x run.sh
./run.sh
```

### Option 2: Maven
```bash
mvn package
java -jar target/habitflow.jar
```

### Option 3: Manual javac
```bash
mkdir -p out
find src/main/java -name "*.java" | xargs javac -d out
cp -r src/main/resources/. out/
cd out && java com.habittracker.Main
```

Open **http://localhost:8080** in your browser.

## Gamification System

| Action | Points |
|--------|--------|
| Complete habit | +10 pts |
| 7+ day streak bonus | +5 pts |
| 30+ day streak bonus | +15 pts |
| 100+ day streak bonus | +30 pts |

### Badges
| Badge | Requirement |
|-------|-------------|
| 🏆 Century | 100 total points |
| 🔥 Week Warrior | 7-day streak |
| ⚡ High Five | 500 total points |
| 💎 Monthly Master | 30-day streak |
| 👑 Grand | 1000 total points |
| 🌟 Century Streak | 100-day streak |

## Keyboard Shortcuts
- **N** — Open "Add Habit" modal
- **Escape** — Close modal
// cd "D:\26 project\files"
java -cp target\classes com.habittracker.Main