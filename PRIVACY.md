# Privacy Policy — Tasbeeh Counter

Effective date: 16 November 2026

Tasbeeh Counter is an offline dhikr counting app. This policy describes the
current behavior of the app; update the developer name and contact details
before publishing.

## Data collection

The app does not collect, transmit, sell or share any personal data.

- No account or sign-in
- No analytics, advertising or tracking SDKs
- No internet permission and no network requests
- No location, contacts, camera, microphone or storage access
- No cloud sync or external database

## Data stored on the device

The app saves two values in its private app storage using Android
SharedPreferences:

- the current counter value
- the selected dhikr

This data never leaves the device through the app. Android system backup is
disabled (`android:allowBackup="false"`), so the values are not uploaded by the
app. Uninstalling the app deletes this data. Users can clear it at any time by
resetting the counter and choosing a dhikr, or by clearing app storage in
Android settings.

## Permissions

The app declares no Android permissions.

## Children

The app is suitable for general audiences and collects no data from anyone,
including children.

## Changes

If the app's data practices change, this policy and the Play Console Data Safety
form must be updated before the new version is published.

## Contact

Replace with the developer's support email before publishing:
`your-support-email@example.com`

## Play Console Data Safety answers (matching this build)

- Does your app collect or share any of the required user data types? **No**
- Is all user data encrypted in transit? Not applicable (no data leaves device)
- Do you provide a way for users to request data deletion? Not applicable (no
  server-side data; uninstalling or clearing storage removes local values)
- Data types: none
- Data practices: no collection, no sharing, no advertising or tracking
