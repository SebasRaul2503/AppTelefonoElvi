# Teléfono Elvi

Native Android contacts app focused on accessibility for elderly users with
low vision. One tap opens a contact, one big green button starts the call
through the phone's native dialer.

## Target device

- Samsung Galaxy A10 (720x1520, low-end hardware)
- Android 11 in practice; `minSdk = 24` for broader compatibility
- All visible UI is in Spanish

## Stack

- Kotlin + Jetpack Compose + Material 3
- `AndroidViewModel` + `StateFlow` (no DI framework, no database, no network)
- Single screen, single LazyColumn, single high-contrast light theme

## Project layout

```
com.example.apptelefonoelvi/
├── MainActivity.kt
├── data/
│   ├── Contact.kt
│   └── ContactsRepository.kt      // ContactsContract query on Dispatchers.IO
├── call/
│   └── PhoneCaller.kt             // ACTION_CALL → native dialer
└── ui/
    ├── theme/{Color,Type,Theme}.kt
    └── contacts/
        ├── ContactsUiState.kt     // Loading | PermissionRequired | Ready
        ├── ContactsViewModel.kt
        ├── ContactsScreen.kt
        └── ContactItem.kt
```

## Building

```powershell
# Debug APK (signed with debug keystore, installable directly)
.\gradlew.bat assembleDebug
# output: app\build\outputs\apk\debug\app-debug.apk

# Install on a connected device with USB debugging
.\gradlew.bat installDebug
```

`JAVA_HOME` must point at a JDK. Android Studio's bundled one works:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```

## Installing on the phone

1. Copy the APK to the device (USB, WhatsApp, Drive, whatever works).
2. On the phone, open the file with the system file manager.
3. Allow "Install unknown apps" for the file manager when prompted.
4. Tap *Install*. If Samsung Play Protect warns, choose *Install anyway*.

On first launch the app requests contacts permission. The first time the user
taps `LLAMAR`, the system also asks for phone permission — after granting,
the call fires automatically without a second tap.

## Permissions used

- `READ_CONTACTS` — read the device contacts list (SIM contacts that the
  system has synced appear here too).
- `CALL_PHONE` — place calls via `Intent.ACTION_CALL`. Without it the app
  falls back to `ACTION_DIAL` (user has to press the green button in the
  dialer).

No internet permission, no background services, no analytics.
