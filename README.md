# TextingApp

TextingApp is an Android app for creating contact groups and sending the same SMS message to everyone in a selected group. It stores contacts and groups locally with Room, then sends each SMS individually through Android's `SmsManager` (a BCC-style workflow).

## What This App Does

- Create and store contacts (name + phone number)
- Create and store groups
- Link contacts to groups using IDs
- Send one message to all contacts in a group
- Keep data persisted locally on-device

## App Flow

The app has three bottom navigation tabs:

- **Messages**
  - Enter a `Group ID` and a message body
  - Tap **Send to Group** to send the SMS to every contact in that group
- **Groups**
  - Create groups
  - View existing groups and IDs
  - Delete groups
  - Add a contact to a group by entering `Contact ID` + `Group ID`
- **Contacts**
  - Create contacts
  - View existing contacts and IDs
  - Delete contacts

## Tech Stack

- Kotlin
- Jetpack Compose (Material 3 UI)
- Android Architecture Components (`ViewModel`)
- Room (local SQLite persistence)
- Kotlin Coroutines + Flow
- Android `SmsManager` API

## Requirements

- Android Studio (recent version, e.g. Meerkat or newer)
- Android SDK matching project config:
  - `compileSdk = 36`
  - `targetSdk = 36`
  - `minSdk = 24`
- A physical Android device or emulator image that supports SMS APIs
  - For real SMS delivery, use a physical device with an active SIM plan

## Permissions

The app requests:

- `android.permission.SEND_SMS` (required for sending messages)
- `android.permission.READ_CONTACTS` (declared but not currently used in UI logic)

If SMS permission is denied, message sending is blocked and the app shows a prompt/toast.

## Run the App

1. Open this folder in Android Studio.
2. Let Gradle sync complete.
3. Select a device/emulator.
4. Click **Run**.
5. Grant SMS permission when prompted.

## How to Use

1. Go to **Contacts** and create one or more contacts.
2. Go to **Groups** and create a group.
3. In **Groups**, add contacts to that group using their IDs.
4. Go to **Messages**, enter the group ID, write your message, and tap **Send to Group**.

## Notes and Current Limitations

- Group assignment uses manual ID entry instead of a picker.
- Sending occurs per contact as separate SMS messages (not MMS group chat).
- There is no delivery status UI.
- Errors while sending are caught in code but not surfaced in detail to the UI.

## Project Structure

- `app/src/main/java/com/personal/textingapp/ui/screens/` - Compose screens and tab content
- `app/src/main/java/com/personal/textingapp/data/` - Room entities/DAO/repository/viewmodel
- `app/src/main/AndroidManifest.xml` - permissions and app manifest

