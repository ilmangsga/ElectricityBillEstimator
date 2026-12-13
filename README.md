# Electricity Bill Estimator - ICT602 Individual Assignment

Complete Android Studio project for estimating monthly electricity bills (UiTM ICT602).

## How to open in Android Studio

1. Extract this folder to `C:\Users\YourName\` (or any location).
2. Open Android Studio (Meerkat or latest recommended).
3. **File → Open** → select the `ElectricityBillEstimator` folder.
4. Wait for Gradle Sync. If prompted, use the embedded JDK or JDK 17.
5. If `local.properties` is missing SDK path, Android Studio will create it automatically after detecting your SDK.

## Required customizations before submission

1. **strings.xml** (`app/src/main/res/values/strings.xml`):
   - Replace `YOUR FULL NAME HERE` with your real name.
   - Replace `2024XXXXXX` with your student ID.
   - Replace `https://github.com` with your actual GitHub repository URL.

2. **Student photo**:
   - Put your photo (e.g. `my_photo.jpg`) into `app/src/main/res/drawable/`.
   - In `activity_about.xml`, change `android:src="@mipmap/ic_launcher_round"` to `android:src="@drawable/my_photo"`.

3. **App icon** (optional but recommended for full marks):
   - Right-click `res` → New → Image Asset → choose a lightning/bolt icon → Finish.

## Features implemented (matches full rubric)

- Month spinner (Jan–Dec)
- Units input (1–1000 kWh) with validation & error messages
- Rebate radio buttons (0%–5%)
- Total charges + Final cost after rebate (same page)
- SQLite local database (insert / update / delete / list)
- ListView showing Month + Final Cost only
- Detail page for edit & delete
- About page with name, ID, course, clickable GitHub URL, instructions
- Custom theme colors, MaterialToolbar title bars, adaptive icon
- Helpful tip notice + full user instructions

## Calculation rates (from assignment)

| Block                  | Rate (RM/kWh) |
|------------------------|---------------|
| 1 – 200 kWh            | 0.218         |
| 201 – 300 kWh          | 0.334         |
| 301 – 600 kWh          | 0.516         |
| 601 – 1000 kWh         | 0.546         |

Final Cost = Total Charges − (Total Charges × rebate%)

## Build signed APK

Build → Generate Signed Bundle / APK → APK → create keystore → release.

## Notes

- Keep Dark Mode **OFF** when recording the demo video.
- Minimum SDK 24, Target/Compile SDK 36, Java 17.
