# HydroTrack

Offline-first Android app built with Kotlin, Jetpack Compose (Material 3), Room, and WorkManager to track hydroponic lettuce batches, milestone schedules, and nutrient/water logs.

## Features
- **Active Batches Dashboard**: Summary metrics (Active Batches, Tasks Due Today, Ready to Harvest) and per-batch growth progress cards with editable stage thresholds (Germination 0–5d, Seedling 6–14d, Vegetative 15–35d, Harvest Ready 36+d).
- **Add / Edit Batch Flow**: Cultivar presets (Romaine, Loose-leaf, Butterhead, Custom), system types (Kratky, NFT, DWC), cell count, sowing date picker, and automatic generation of 8 hydroponic milestone tasks.
- **Schedule & Checklist**: Overdue, Due Today, Upcoming (Next 7 Days), Later, and Completed sections with batch/status filters, one-tap completion, date editing, and custom task creation.
- **Nutrient & Water Log**: Quick-add form for pH (with live 5.5–6.5 target indicator), EC/PPM, water temperature, action type, notes, and a Compose Canvas pH trend chart.
- **Settings & Offline Backup**: Daily WorkManager reminders anchored to 8:00 AM `Asia/Manila` (with Android 13+ `POST_NOTIFICATIONS` permission handling and test notification trigger), CSV export via `FileProvider` Share Sheet, and System/Light/Dark high-contrast botanical palette.

## Phone-Only APK Build Workflow
Every push to `main` (or manual `workflow_dispatch`) runs `.github/workflows/build-apk.yml`, executes `./gradlew test` and `./gradlew assembleDebug` on JDK 17, and uploads `HydroTrack-debug-apk` (`app-debug.apk`) in GitHub Actions Artifacts for direct download onto your Android phone.
