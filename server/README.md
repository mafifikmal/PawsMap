# Backend handoff

Add the PHP endpoints, web listing and database schema here. Keep real credentials out of Git. Provide an example configuration with blank values and keep config.php local to the host.

The Android client in app/src/main/java/my/edu/uitm/pawsmap/Reports.java uses the following contract.

## GET /get_reports.php

Respond with HTTP 200 and a UTF-8 JSON array. Return [] for an empty database. Each object must contain username, category, description, lat, lng and reported_at. Alias latitude and longitude to lat and lng. Use a readable date and time with a consistent timezone, preferably Asia/Kuala_Lumpur.

## POST /add_report.php

Read a JSON request body. Validate username (1–80 characters), description (1–500 characters), lat (−90 to 90), lng (−180 to 180), user_agent and category. The only category values are Needs Help, Feeding Spot and Up for Adoption. Set the timestamp on the server. Use parameterised queries and escape text on the web listing.

Return HTTP 200 or 201 and {"success":true} after saving. For invalid requests use a 4xx response with {"success":false}. Do not expose database errors.

## Integration test

Give the Android team the HTTPS base URL without the PHP filename. Set REPORT_SERVER in local.properties and rebuild. Submit a fictional report, check the web listing, then refresh a second device and tap the marker. Verify the category, description, reporter and date.
