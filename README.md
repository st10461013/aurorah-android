# Aurorah Hub - Android app

Native Android (Kotlin + Jetpack Compose) companion app for **Aurorah Kuils River CAN**, built for the
XISD6329 / WIL 3A Task 2 submission. It implements the mobile side of the "Aurorah Digital Hub" designed in Task 1 and
talks to the **same hosted PHP API and MySQL database as the website** (repository: `aurorah-hub-web`).

> Demo video: **ADD UNLISTED YOUTUBE LINK HERE**
> Website and API repository: **ADD LINK HERE**

## Purpose
Aurorah coordinates volunteers, food-parcel requests and donations through Facebook posts, Google Forms and WhatsApp.
The app gives volunteers, beneficiaries and donors one place to act, and gives the founder an admin dashboard with
skill-based match suggestions - the centralisation, automation, resource matching, financial trust and transparency
needs identified in Task 1.

## Features
| Feature | Where |
|---|---|
| Register / log in with email + password (hashed with bcrypt on the server, never stored in plain text) | `ui/AuthScreens.kt`, `data/Repository.kt`, API `auth/*` |
| **Single sign-on** with Google (Credential Manager; the server verifies the ID token) | `ui/AuthScreens.kt`, API `auth/google` |
| Volunteer registration (skills, availability, suburb) | `ui/MainScreens.kt` |
| Request assistance (category, urgency, household size) | `ui/MainScreens.kt` |
| Donation pledge (money / food / clothing) | `ui/MainScreens.kt` |
| News feed | Home tab |
| Admin impact dashboard + suggested volunteer matches | Home tab (role = admin) |
| Settings: change display name (saved to the database), dark mode, notifications, low-data mode (DataStore) | Settings tab |
| Help system (in-app FAQ) and user guide | Settings > Help, `USER_GUIDE.md` |
| Input validation with inline errors (no crashes on bad input) | `data/Validation.kt` + server-side rules |
| Logging (`Log.d/e`) of requests, status codes and errors (never passwords) | `data/Repository.kt`, `AppViewModel.kt` |

## Architecture
```
Compose UI -> AppViewModel (state, error mapping) -> Repository (Retrofit) -> PHP JSON API -> MySQL
                              \-> SettingsStore (DataStore, on-device)
```
* Online-hosted **authentication service**: `/api/auth/*` (bcrypt, SHA-256-hashed bearer tokens, Google ID-token verification).
* Online-hosted **API**: PHP 8 + PDO prepared statements.
* Online-hosted **database**: MySQL tables `users`, `auth_tokens`, `volunteers`, `needs`, `donations`, `news` (10+ rows each, `sql/seed.sql` in the web repo).

## Design considerations
* **Low bandwidth and non-technical users** (Task 1): few screens, one action per tab, low-data setting, small JSON payloads.
* **POPIA / privacy by design**: only administrators can read personal records (enforced by the API), tokens are revocable, passwords are never logged.
* **Accessibility**: Material 3 components, content descriptions on icons, light and dark themes.
* **Testability**: validation, matching and API-error parsing are pure Kotlin and covered by JVM unit tests.

## Setup
1. Deploy the web repository's `api/` and database (see its README) and note the API URL, e.g. `https://your-domain.example/api/`.
2. Put the URL in `gradle.properties`: `apiBaseUrl=https://your-domain.example/api/` (must end with `/`).
3. For Google sign-in create an OAuth **Web** client in Google Cloud Console and an **Android** client (package `za.org.aurorah.hub`, your debug SHA-1). Put the *Web* client ID in `app/src/main/res/values/strings.xml` (`google_web_client_id`) and in the API's `config.php`.
4. Open in Android Studio, sync, and run on a physical phone.
5. Demo logins (from `seed.sql`, change them for real use): admin `admin@aurorah.test` / `Admin#2026`; members use `Aurorah#2026`.

## GitHub Actions (CI)
`.github/workflows/android.yml` runs on every push and pull request: sets up JDK 17 and Gradle, runs
`gradle testDebugUnitTest`, builds the debug APK and uploads the test report and the APK as artifacts. No secrets are needed.
Follows the guide: https://github.com/marketplace/actions/automated-build-android-app-with-github-action

## DevOps lifecycle
Plan (Azure DevOps board) -> Code (GitHub) -> Build and Test (GitHub Actions) -> Release (signed APK / Play Console)
-> Monitor (server logs + Logcat) -> back to Plan with feedback.

## Testing
* Unit tests (`app/src/test`): validation, matching, API error parsing - `gradle testDebugUnitTest`.
* Manual test plan (physical phone): register with weak/invalid input (errors shown), register valid, log out/in, Google SSO,
  submit each form with bad then good input, toggle each setting and restart (settings persist), open Help, admin dashboard,
  airplane mode (friendly "No internet" message).

## Publishing (Google Play)
1. Create `keystore.properties` (git-ignored) with `storeFile`, `storePassword`, `keyAlias`, `keyPassword`.
2. `gradle bundleRelease` (or `assembleRelease` for a signed APK).
3. Upload to Play Console with screenshots, privacy policy and the data-safety form (POPIA).

## Help, documentation, website
In-app: Settings > Help and user guide. Full manual: [USER_GUIDE.md](USER_GUIDE.md).
`website-update/app-download-section.html` is superseded by the "Get the app" section already built into the new website's home page.

## Screenshots
See `docs/screenshots/` (embed here: `![Home](docs/screenshots/03-home.png)`).

## References
* Square (2025) *Retrofit*. https://square.github.io/retrofit/
* Google (2025) *Sign in with Google using Credential Manager*. https://developer.android.com/identity/sign-in/credential-manager-siwg
* Google (2025) *Jetpack Compose*. https://developer.android.com/compose
* Google (2025) *Publish your app*. https://developer.android.com/studio/publish
* PHP.net (2025) *password_hash*. https://www.php.net/manual/en/function.password-hash.php
* Parliament of South Africa (2013) *Protection of Personal Information Act 4 of 2013*.

## Known limitations
* Donations are recorded as pledges; no payment gateway yet.
* Match suggestions are advisory; an admin still confirms matches.
