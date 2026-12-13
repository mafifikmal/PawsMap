# PawsMap · ICT602

Android frontend in Java and XML. Open this directory in Android Studio. Sync Gradle using the bundled JDK, Android SDK 37 and an Android 7+ Google Play device or emulator.

## Configure Google Maps

1. Run the Gradle task `gradlew.bat signingReport` (PowerShell uses `.\gradlew.bat signingReport`). Copy the debug SHA-1.
2. Follow the [Google Maps SDK for Android setup](https://developers.google.com/maps/documentation/android-sdk/start). Enable billing and Maps SDK for Android, create a key and restrict it to that SDK and the Android app with package `my.edu.uitm.pawsmap` and your signing SHA-1.
3. In the project root, keep the existing sdk.dir line in local.properties and append `MAPS_API_KEY=your_actual_key`. Never put the real key in source, screenshots, chat or Git. Use separate restricted keys for teammates.
4. Sync and run. Allow precise location. For an emulator, send a test location from Extended Controls → Location. Without a key you can still test the form and About page.

## Test before connecting the server

Use fictional names and descriptions. Reports including device details and coordinates stay in local app storage until you clear the app data. No reports are preloaded. Save a report, tap the pin and confirm category, description, name and date. Test each category at a different location so pins do not overlap. Test empty fields, denied permission, disabled GPS, rotation and refresh.

Edit app/src/main/res/values/theme.xml for colours, app name, group, programme, one team item per name and student number, and the full HTTPS repository URL in website. The launcher artwork is in res/drawable/paw.xml. See [first GitHub upload](GITHUB.md).

## Later integration

Add `REPORT_SERVER=https://your-host.example/api` to local.properties and rebuild. Local preview reports remain separate and are never uploaded. Use the group’s own HTTPS host.

* GET /get_reports.php returns a JSON array of objects with username, category, description, lat, lng and reported_at. Return numeric coordinates and a readable timestamp. Alias database latitude and longitude as lat and lng.
* POST /add_report.php accepts JSON with username, category, description, lat, lng and user_agent. The server should assign reported_at and return {"success":true} after insertion. Accept only Needs Help, Feeding Spot and Up for Adoption.
* Verify that a report appears on another device after refresh and on the web listing. Test loss of network and recovery. Server storage, listing, validation and hosting are separate work. Local preview alone does not meet the server rubric.

See [backend handoff](server/README.md) for the API contract. Public builds use a generic team label. For assessment, put a private Android resource file at app/local-team/values/team.xml with a string-array named team and one item per developer (name, \n, student number and programme). This ignored file overrides the public array on debug and release builds. Keep assessment APKs off public releases.

