# Life Quest Android (Java)

A starter Android Studio project for a personal daily-quest tracker.

## Features
- Wake-up time prompt and saved wake time
- Create your own daily quests with details and EXP
- Check off quests; EXP is credited once per quest per day
- Uncheck to reverse today's EXP credit
- Persistent SQLite storage for quests and completed-day records
- Level progression, E rank, progress to next level, daily completions, and streak
- Dark UI; works offline

## EXP balancing
Suggested rewards: easy 10-20 EXP, regular 25-40 EXP, challenging 45-70 EXP, major 75-100 EXP.\nLevel thresholds follow total EXP: level N begins at (N-1)^2 * 100 EXP. Therefore levels take progressively more effort.

## Open/build
1. Extract ZIP.
2. Android Studio > Open > select the extracted `LifeQuestAndroid` folder.
3. Let Gradle sync (Android Gradle Plugin 8.7.3; compile SDK 35; JDK 17 recommended).
4. Run on an Android phone/emulator.

This is a first MVP. Daily quests are user-created and appear every day. EXP and level are permanent. Reminders, richer animations, editable quest scheduling, food-plan prompts, and history UI are not yet included.
