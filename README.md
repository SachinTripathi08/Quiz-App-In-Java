# Quiz App in Java (Swing)

A simple, interactive Java quiz app with a Swing UI. Answer multiple-choice questions, see your score, view the last score, and check a basic leaderboard.

## Features
- Swing-based interactive quiz UI
- Multiple-choice questions
- Score screen after finishing
- Last score display
- Leaderboard (top scores saved locally)

## Project Structure
- `Main.java` — app entry point
- `QuizSwingApp.java` — Swing UI
- `QuestionsService.java` — quiz logic + score persistence
- `Question.java` — question model

## How to Run
```bash
javac *.java
java Main
```

## Leaderboard / Score Storage
Scores are stored locally in:
```
quiz_scores.csv
```
Each run adds a new line: `timestamp,score,total`.

## Notes
- This is a local desktop app (no backend).
- The leaderboard is local to your machine.

## Future Ideas
- Add player names to leaderboard
- Timer per question
- More question sets
