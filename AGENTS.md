# AGENTS.md

Instructions for AI coding agents (Claude Code, Cursor, etc.) working on this
repository. Read this before making changes.

## Mission

A contacts app for an elderly user with low vision. Every design decision must
serve **legibility, simplicity, and reliability** over modern aesthetics. If a
choice trades clarity for minimalism, pick clarity.

## Hard constraints — do not violate

- **Language split**: all *visible* UI text is in **Spanish**. Code,
  identifiers, comments, log strings, and architecture stay in **English**.
  Spanish strings live in `res/values/strings.xml` — never hard-code Spanish
  in Kotlin files.
- **No database**, **no internet permission**, **no background services**,
  **no analytics**, **no DI framework**. The app must remain installable and
  fully functional offline with only `READ_CONTACTS` + `CALL_PHONE`.
- **No custom dialer or call UI**. Calls are always handed off to the system
  via `Intent.ACTION_CALL` (or `ACTION_DIAL` as fallback). See
  `call/PhoneCaller.kt`.
- **No tabs, drawers, bottom navigation, or hidden menus.** One screen, one
  LazyColumn, one expand-to-call interaction.
- **No deprecated APIs.** If unsure, prefer the currently recommended
  AndroidX / Compose approach.

## Accessibility rules

- Minimum touch target height: **88dp** for the `LLAMAR` button, **96dp** for
  contact rows.
- Typography sizes are tuned for low vision and live in `ui/theme/Type.kt` —
  don't shrink them. Title 32sp, body 26sp, button label 30sp, headline 36sp.
- Palette is fixed high-contrast light (black on white, green call button,
  blue header). Material You / dynamic color and dark mode are **disabled
  on purpose**. Don't reintroduce them.
- Animations: only subtle expand/fade on the call button reveal. No shared
  element transitions, no parallax, no shimmer.
- Icons are avoided. Text labels are clearer than glyphs for the target user.

## Architecture

```
data/        ContactsRepository (suspend, Dispatchers.IO) + Contact model
call/        PhoneCaller (ACTION_CALL / ACTION_DIAL helper)
ui/theme/    Colors, Typography, Theme — high-contrast light only
ui/contacts/ ContactsScreen + ContactItem + ContactsViewModel + UiState
```

- `ContactsViewModel` is an `AndroidViewModel` so the repository can use the
  application `Context` without leaking the activity.
- UI state is a sealed interface: `Loading | PermissionRequired | Ready`. Add
  new states only if a real new screen-level state appears.
- Side effects (permission launches, intents) live in composables that hold
  the launcher; the ViewModel never touches `Context` for UI work.

## Contact source

`ContactsRepository` queries `ContactsContract.CommonDataKinds.Phone.CONTENT_URI`
with `DISPLAY_NAME_PRIMARY COLLATE LOCALIZED ASC`. This covers device
contacts and SIM contacts that the system has synced.

**Do not** try to read `content://icc/adn` directly — it is undocumented and
unreliable across Samsung firmware revisions. The user's phone is a Galaxy
A10; treat the standard ContactsContract path as the source of truth.

One row per phone number (a contact with three numbers becomes three rows),
deduplicated by `(name.lowercase() + "|" + normalized-number)` to collapse
multi-account sync duplicates.

## Permission flow

1. `READ_CONTACTS` is requested in a `LaunchedEffect(Unit)` on first
   composition of `ContactsScreen`.
2. Denial puts the screen in `PermissionRequired` with a *DAR PERMISO* button
   and an *ABRIR AJUSTES* fallback.
3. `CALL_PHONE` is requested only when the user actually taps `LLAMAR`. The
   pending phone number is held in a `remember { mutableStateOf<String?>(...) }`
   so the call fires automatically once the user grants permission — they
   should never have to tap `LLAMAR` twice.

If you change this flow, preserve the "single tap to call" property.

## Build & verify

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

There is no automated test suite beyond the Android Studio template stubs.
Verify changes by:

1. Building the debug APK.
2. Installing on a real device or an API 24+ emulator at 720x1520.
3. Walking through: launch → grant contacts → tap a contact → tap LLAMAR →
   confirm the *system dialer* opens with the right number.

## What to avoid

- Adding emojis to UI text or code.
- Introducing a Splash screen, onboarding carousel, or settings screen.
- Refactoring the ViewModel into a Repository + UseCase + Mapper stack. The
  app is intentionally one layer thin.
- Catch-all `try { ... } catch (e: Exception) { }` blocks that swallow
  errors silently. `runCatching` is used in two specific places
  (`PhoneCaller.call`, `ContactsRepository.loadAllContacts`) where the fallback
  behavior is intentional and documented; don't propagate the pattern.
- Comments that restate what the code does. Comments here explain *why*
  something non-obvious is the way it is (e.g. why SIM ADN is skipped, why
  dynamic color is off).

## Out of scope

These are explicit non-goals; do not add them unless the user asks:

- Search / filter contacts
- Favorites / starred
- Contact photos
- Call history
- SMS or messaging
- Dark mode
- Multiple languages beyond Spanish
- Material You / dynamic color
- Adaptive layouts for tablets / foldables
