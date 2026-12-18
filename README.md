# LifeOS — Native Android routine & consistency tracker

A native Android app for a calm, Apple-inspired glass / frosted-card personal dashboard.

## Included
- Editable daily routine seeded with the requested schedule:
  - 06:00 AM wake
  - 06:30–07:30 AM exercise
  - Breakfast
  - 08:00–10:00 AM deep study
  - No Shorts/Reels before 10:30 AM (manual self-check)
  - Lunch
  - 02:00–04:00 PM afternoon study
  - Reading
  - 07:00–09:00 PM night study
  - Dinner, day review and sleep
- Native Android home-screen snapshot widget with today's score, habit count and streak (tap to open app).\n- Daily checkboxes with date-specific persistent history.
- Daily completion score and current consecutive-day streak.
- 7-day completion bar chart, 365-day GitHub-style heatmap, and today's category breakdown to reveal neglected life areas.
- Routine editor: tap EDIT ROUTINE; long-press a routine row to edit; add/delete habits.
- Optional daily reminder alarms for routine items with reminders enabled.
- CSV export of the last 365 days for backup and spreadsheet analysis.
- Local-only storage; no account or cloud sync.

## Build APK without Android Studio
1. Create a GitHub repository.
2. Upload all project files, including the hidden `.github/workflows/build-apk.yml`.
3. Open the repository's **Actions** tab and enable GitHub Actions if asked.
4. Run **Build LifeOS APK** (or push to `main` to trigger it).
5. Download the `LifeOS-debug-APK` artifact from the completed workflow.
6. Extract `app-debug.apk`, transfer it to your Android phone and install it.
7. Open LifeOS, allow notifications if prompted, then use **EDIT ROUTINE** to customize.\n8. Long-press the Android home screen → Widgets → LifeOS Daily Snapshot; drag it onto the home screen.

## Important limitations
- This is a starter native project and has not been compiled or tested on a physical Android device in this environment.
- The Shorts/Reels restriction is a self-report checkbox. It does not block apps or inspect phone usage. True app blocking requires Android Usage Access / Accessibility permissions and a separate explicit opt-in implementation.
- Reminder alarms are inexact repeating reminders. Android battery settings and notification permission may affect delivery.
- Data is stored on the device. Export the CSV periodically; uninstalling the app may delete its local data.
- The in-app dashboard shows a 7-day completion chart and a GitHub-style 365-day heatmap.
