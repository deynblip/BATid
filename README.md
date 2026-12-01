<div align="center">

<img src="app/src/main/res/drawable/batid_logo.png" alt="BATid logo" width="260">

# BATid

### *Stay BATid, stay informed.*

**A Department-Based Mobile Announcement and Alert System for the College of Informatics and Computing Sciences (CICS)**

![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20FCM-FFCA28?logo=firebase&logoColor=black)
![Course](https://img.shields.io/badge/CS%20312-Mobile%20Computing-103D8D)

[Features](#-features) · [Download](#-download-the-app) · [How it works](#-how-it-works) · [Developers](#-getting-started-for-developers) · [Team](#-developers)

</div>

---

BATid is an Android app that gives CICS students, faculty, student council officers and administrators of Batangas State University (BatStateU), The National Engineering University – Alangilan Campus, one official place for departmental announcements and alerts.

> 🎓 Final project for **CS 312: Mobile Computing**, 1st Semester AY 2026–2027, Group 15, CS-3101.

---

## 📌 Project Description

Authorized publishers post categorized announcements such as class suspensions, room changes, schedule adjustments and events, with an optional link and image. Students receive them on their phones, filtered by their **program** (BSCS or BSIT) and **year level**, and can search, filter and save the announcements they need. New announcements are delivered as push notifications, and emergency alerts always notify.

## ❗ Problem

CICS students often miss important departmental announcements (class suspensions, room changes, schedule adjustments, academic activities). These are spread across emails, Google chats, Messenger conversations and other channels, so students overlook updates or cannot find announcements that were shared earlier. The lack of a centralized platform causes confusion, delayed information and missed updates.

BATid solves this with one mobile app for official CICS announcements.

## 🎯 Objectives

**General:** To develop a mobile-based announcement and alert system for CICS that improves the accessibility and delivery of departmental information.

**Specific:**
1. Implement a centralized platform for publishing and managing categorized departmental announcements.
2. Provide program-based and year-level filtering so announcements reach the relevant audience.
3. Implement push notifications for timely delivery of important announcements and emergency alerts.

## ✨ Features

### 🎒 Students
- Sign up with a school email (`@g.batstate-u.edu.ph`) and verify it through the link sent by email, or use **Continue with Google** with the school account (no password, no verification step)
- Home feed filtered by program and year level, updated in real time, with emergency announcements shown first
- Category filters: All, Academics, Events, General
- Search with filters, and a Saved tab for bookmarked announcements
- Announcement details with an optional **Open link** button and an optional **image** (tap to zoom)
- Push notifications that open the announcement when tapped, plus an in-app notification list (bell)
- Notification preferences per account (Emergency alerts are always on); year level can be changed in Profile
- "No internet connection" banner, previously loaded announcements stay readable offline (Firestore cache), and the app opens offline with the saved profile
- Menu with Help & FAQ, About BATid, Contact / Report a problem and Privacy note
- Adapts to different phones: long titles, names and emails shrink to fit instead of being cut off, and the Log in / Sign up screens hide the long description on small screens or large text sizes so the header never hides behind the form

### 🏛️ Student Council
- Same as students, plus a Council dashboard to post Academics, Events and General announcements
- Cannot send Emergency alerts; can see, edit or delete only their own posts

### 🧑‍🏫 Faculty and Administrators
- Dashboard with the published feed and collapsible Program and Year filters
- Create, edit, delete and manage announcements (drafts and published), with optional link and image
- "Send an emergency alert" flow with quick templates ("Classes suspended", "Room unavailable", "Urgent notice") and a confirmation step
- Faculty can see, edit or delete only their own posts; administrators manage all posts, with filters by author (Mine, Faculty, Council), program and year

### 🏷️ Categories

| Category | Purpose |
|---|---|
| 🚨 Emergency | Class suspensions and urgent notices, always notifies |
| 📚 Academics | Room changes, schedule adjustments, academic reminders |
| 🎉 Events | College activities and registrations |
| 📢 General | Other departmental updates |

### 👥 Roles

| Role | How the account is created |
|---|---|
| Student | Normal sign up or Continue with Google |
| Student Council | Sign up (or Google + Complete profile) with a secret Council code |
| Faculty / Staff | Sign up (or Google + Complete profile) with a secret Faculty code |
| Administrator | Set manually in the Firebase console (never from the app) |

## 📡 Mobile Computing Principles in the Code

This section shows where BATid uses each mobile computing concept from CS 312: **which file**, **which part of the code**, and **how we used it**. Paths start at the repository root. Line numbers match this version of the code; if a file changes later, search for the function or object name instead.

> [!NOTE]
> `APP` below means `app/src/main/java/com/batid/app`.

### 🧭 Quick map

| # | Principle | Main file(s) | Key code |
|---|---|---|---|
| 1 | Data communication (TCP/IP, HTTPS/TLS) | [`PushSender.kt`](app/src/main/java/com/batid/app/notifications/PushSender.kt), [`Code.gs`](push-sender/Code.gs) | `HttpURLConnection`, `UrlFetchApp.fetch` |
| 2 | Wi-Fi and cellular connectivity | [`ConnectivityObserver.kt`](app/src/main/java/com/batid/app/data/network/ConnectivityObserver.kt), [`BatidApp.kt`](app/src/main/java/com/batid/app/ui/navigation/BatidApp.kt) | `registerDefaultNetworkCallback` |
| 3 | Push notifications (FCM) instead of polling | [`BatidMessagingService.kt`](app/src/main/java/com/batid/app/notifications/BatidMessagingService.kt), [`PushTopics.kt`](app/src/main/java/com/batid/app/notifications/PushTopics.kt), [`Code.gs`](push-sender/Code.gs) | topics such as `bscs_3`, data-only messages |
| 4 | Real-time sync and offline cache | [`AnnouncementStore.kt`](app/src/main/java/com/batid/app/data/repository/AnnouncementStore.kt) | `addSnapshotListener` |
| 5 | Notification channels | [`NotificationHelper.kt`](app/src/main/java/com/batid/app/notifications/NotificationHelper.kt) | `NotificationChannel` |
| 6 | Runtime permissions | [`StudentRoot.kt`](app/src/main/java/com/batid/app/ui/student/StudentRoot.kt), [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml) | `POST_NOTIFICATIONS` |
| 7 | Local storage on the device | [`SavedPrefs.kt`](app/src/main/java/com/batid/app/data/local/SavedPrefs.kt), [`NotificationPrefs.kt`](app/src/main/java/com/batid/app/notifications/NotificationPrefs.kt) | `SharedPreferences` |
| 8 | Limited bandwidth and resources | [`ImageStore.kt`](app/src/main/java/com/batid/app/data/repository/ImageStore.kt), [`Code.gs`](push-sender/Code.gs) | image compression, short push text |
| 9 | Background work and threading | [`PushSender.kt`](app/src/main/java/com/batid/app/notifications/PushSender.kt), [`ConnectivityObserver.kt`](app/src/main/java/com/batid/app/data/network/ConnectivityObserver.kt) | `thread {}`, `callbackFlow` |
| 10 | Opening the app from a notification | [`MainActivity.kt`](app/src/main/java/com/batid/app/MainActivity.kt), [`OpenFromPush.kt`](app/src/main/java/com/batid/app/notifications/OpenFromPush.kt) | `PendingIntent`, `onNewIntent` |
| 11 | Mobile security | [`firestore.rules`](firestore.rules), [`AuthRepository.kt`](app/src/main/java/com/batid/app/data/remote/AuthRepository.kt), [`GoogleSignIn.kt`](app/src/main/java/com/batid/app/data/remote/GoogleSignIn.kt) | security rules, ID token, school-domain filter |
| 12 | Different screen sizes and text sizes | [`BatidHeader.kt`](app/src/main/java/com/batid/app/ui/components/BatidHeader.kt), [`AuthComponents.kt`](app/src/main/java/com/batid/app/ui/auth/AuthComponents.kt) | `FitOneLineText`, `fontScale` |

---

<details>
<summary><b>1. Data communication: TCP/IP and HTTPS/TLS</b></summary>

**Where:** `APP/notifications/PushSender.kt` (lines 52–70), `push-sender/Code.gs` (`UrlFetchApp.fetch` calls), `app/src/main/AndroidManifest.xml` (`INTERNET` permission)

```kotlin
val conn = (URL(SENDER_URL).openConnection() as HttpURLConnection).apply {
    requestMethod = "POST"
    doOutput = true
    instanceFollowRedirects = false
    connectTimeout = 15_000
    readTimeout = 30_000
    setRequestProperty("Content-Type", "application/json")
}
```

**How we used it:**
- The app sends a small JSON message (`idToken`, `announcementId`) to the notification sender over **HTTPS**, which runs on top of **TCP/IP**, so the data is encrypted in transit (TLS).
- Timeouts (15 s to connect, 30 s to read) keep the app from waiting forever on a weak mobile connection.
- Apps Script answers with a redirect, so the code follows the `Location` header to read the reply.
- Firebase Authentication, Firestore and FCM also use HTTPS/TLS through the Firebase SDK.

</details>

<details>
<summary><b>2. Wi-Fi and cellular connectivity (network switching)</b></summary>

**Where:** `APP/data/network/ConnectivityObserver.kt` (lines 16–45), `APP/ui/navigation/BatidApp.kt` (lines 37–50), `APP/ui/components/ConnectionBanner.kt`, `AndroidManifest.xml` (`ACCESS_NETWORK_STATE`)

```kotlin
fun isCurrentlyOnline(): Boolean {
    val network = connectivityManager.activeNetwork ?: return false
    val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

val isOnline: Flow<Boolean> = callbackFlow {
    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) { trySend(isCurrentlyOnline()) }
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) { trySend(isCurrentlyOnline()) }
        override fun onLost(network: Network) { trySend(false) }
    }
    connectivityManager.registerDefaultNetworkCallback(callback)
    ...
    awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
}.distinctUntilChanged()
```

**How we used it:**
- Android's `ConnectivityManager` tells the app when the network is available, changes or is lost, including Wi-Fi ↔ cellular switches.
- We check `NET_CAPABILITY_VALIDATED`, so the app treats the network as online only after Android confirms it really has internet. This is also why recovery on cellular can take a few seconds (see the test results in the documentation, requirement R4).
- `BatidApp.kt` collects the flow with `collectAsStateWithLifecycle`, so listening stops when the app is not visible (saves battery), and shares the state through `LocalIsOnline`.
- `NoConnectionBanner` shows the "No internet connection" strip on the student and admin screens.

</details>

<details>
<summary><b>3. Push notifications (FCM) instead of polling</b></summary>

**Where:** `APP/notifications/BatidMessagingService.kt`, `TopicNames.kt`, `PushTopics.kt`, `APP/ui/student/StudentRoot.kt` (lines 99–100), `push-sender/Code.gs` (`sendToTopic_`, lines 171–180), `AndroidManifest.xml` (`<service>`)

```kotlin
// TopicNames.kt
fun topic(program: Program, year: YearLevel) = "${program.name.lowercase()}_${year.topicKey}"   // e.g. bscs_3
fun subscriptionsFor(program: Program, year: YearLevel) =
    setOf(topic(program, year), topic(program, YearLevel.ALL))
```

```javascript
// Code.gs: one data-only message per topic, high priority
payload: JSON.stringify({ message: { topic: topic, data: data, android: { priority: 'HIGH' } } })
```

**How we used it:**
- The phone does not keep asking the server for news (polling). Google Play services holds one shared connection, and the server **pushes** a message when something is published, which saves battery and data.
- Each student subscribes to two **topics**: their program and year (`bscs_3`) and their program for all years (`bscs_all`). `PushTopics.sync` updates the subscriptions when the year level changes, and `PushTopics.clear` removes them on sign out.
- Messages are **data-only**, so `BatidMessagingService.onMessageReceived` runs first and the app can check the student's Profile switches before showing anything. Emergency alerts always show.

</details>

<details>
<summary><b>4. Real-time sync and offline cache</b></summary>

**Where:** `APP/data/repository/AnnouncementStore.kt` (`start()`, lines 48–66)

```kotlin
publishedListener = FirebaseFirestore.getInstance()
    .collection("announcements")
    .whereEqualTo("status", PublishStatus.PUBLISHED.name)
    .addSnapshotListener { snapshot, error -> ... }
```

**How we used it:**
- A **snapshot listener** keeps the feed up to date in real time without the user refreshing, instead of repeated requests.
- Firestore's Android SDK keeps a local copy of data it has loaded, so previously loaded announcements stay readable without internet. New posts arrive again when the connection returns.
- `feedFor(...)` in `APP/data/model/Announcement.kt` filters the list for the student's program and year level.
- `stop()` removes the listeners when the user signs out.

</details>

<details>
<summary><b>5. Notification channels (Android 8.0+)</b></summary>

**Where:** `APP/notifications/NotificationHelper.kt` (`createChannels`, lines 20–34; channel choice, lines 63–66)

```kotlin
NotificationChannel(CHANNEL_EMERGENCY, "Emergency alerts", NotificationManager.IMPORTANCE_HIGH).apply {
    description = "Urgent CICS alerts such as class suspensions"
    enableVibration(true)
}
```

**How we used it:**
- Android 8.0 introduced notification channels, which is one reason BATid's `minSdk` is 26.
- There are two channels: **Emergency alerts** and **Announcements**, both high importance. `show()` puts an emergency in the first and everything else in the second, so the student can manage them separately in system settings.

</details>

<details>
<summary><b>6. Runtime permissions</b></summary>

**Where:** `APP/ui/student/StudentRoot.kt` (lines 88–98), `APP/notifications/NotificationHelper.kt` (`canPost`, lines 37–38), `AndroidManifest.xml` (permissions)

```kotlin
val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
...
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
) {
    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
}
```

**How we used it:**
- Android 13 and above requires the user to allow notifications, so the app asks only on those versions.
- `NotificationHelper.canPost` checks whether notifications are enabled before posting. If the user denies the permission, nothing crashes and the feed still works (tested in the documentation).
- BATid asks only for `INTERNET`, `ACCESS_NETWORK_STATE` and `POST_NOTIFICATIONS`. It does not use the camera, Bluetooth or location.

</details>

<details>
<summary><b>7. Local storage on the device</b></summary>

**Where:** `APP/data/local/SavedPrefs.kt`, `APP/notifications/NotificationPrefs.kt`, `APP/ui/navigation/SidePrefs.kt`

```kotlin
// SavedPrefs.kt
fun setSaved(context: Context, uid: String, ids: Set<String>) {
    prefs(context).edit().putStringSet("saved_$uid", ids).apply()
}
```

**How we used it:**
- Saved announcements and read notifications are stored on the phone with `SharedPreferences`, so they work offline. Each key includes the user's `uid`, so two accounts on one phone don't mix.
- The Profile notification switches are also saved in `SharedPreferences` instead of screen state, so `BatidMessagingService` can read them **even when the app is closed**.

</details>

<details>
<summary><b>8. Limited bandwidth and resources</b></summary>

**Where:** `APP/data/repository/ImageStore.kt` (lines 22–65), `push-sender/Code.gs` (message body, lines 56–57)

```kotlin
private const val MAX_WIDTH = 1280
private const val MAX_BYTES = 400 * 1024
...
var quality = 70
do {
    val out = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
    bytes = out.toByteArray()
    quality -= 10
} while (bytes.size > MAX_BYTES && quality >= 30)
```

**How we used it:**
- Photos are resized to at most 1280 px wide and compressed as JPEG until they are under about 400 KB, so uploads and downloads are small on mobile data.
- The image decoder uses a different method on Android 8 (`BitmapFactory` with `inSampleSize`) than on Android 9 and above (`ImageDecoder`), to avoid loading very large pictures into memory.
- The push message text is cut to 300 characters in `Code.gs`, and the full announcement is read from Firestore only when the student opens it.

</details>

<details>
<summary><b>9. Background work and threading</b></summary>

**Where:** `APP/notifications/PushSender.kt` (lines 21–44), `APP/data/network/ConnectivityObserver.kt` (`callbackFlow`)

```kotlin
user.getIdToken(false).addOnSuccessListener { result ->
    thread {                       // network call runs off the main thread
        val (ok, message) = try { post(idToken, announcementId) } catch (e: Exception) { ... }
        main.post { onResult(ok, message) }   // result goes back to the main thread
    }
}
```

**How we used it:**
- Network calls never run on the main (UI) thread, so the screen stays responsive. The result is posted back to the main thread to update the screen.
- Image compression is documented as slow work that must run off the main thread (`ImageStore.compress`).
- Connectivity changes are delivered as a Kotlin `Flow`, so the UI updates when the network changes.

</details>

<details>
<summary><b>10. Opening the app from a notification (Intents)</b></summary>

**Where:** `APP/notifications/NotificationHelper.kt` (lines 54–61), `APP/MainActivity.kt` (lines 16–30), `APP/notifications/OpenFromPush.kt`

```kotlin
val openApp = PendingIntent.getActivity(
    context, id,
    Intent(context, MainActivity::class.java)
        .putExtra(OpenFromPush.EXTRA_ANNOUNCEMENT_ID, announcementId.orEmpty())
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)
```

**How we used it:**
- Each notification carries a `PendingIntent` with the announcement ID. Tapping it opens BATid and remembers which post to show.
- `onCreate` handles a tap when the app was closed, and `onNewIntent` handles a tap when the app is already open.

</details>

<details>
<summary><b>11. Mobile security</b></summary>

**Where:** `firestore.rules` (functions `schoolEmail` line 18, `userRole` line 34, `canPublish` line 50, rule for `users` lines 71–97), `APP/data/remote/AuthRepository.kt` (`signUp`, `needsEmailVerification`), `APP/data/remote/GoogleSignIn.kt` (line 29), `push-sender/Code.gs` (`verifyIdToken_`, line 95)

```
// firestore.rules: a user can change only yearLevel
allow update: if signedIn()
  && request.auth.uid == uid
  && request.resource.data.diff(resource.data).affectedKeys().hasOnly(['yearLevel'])
```

```kotlin
// GoogleSignIn.kt: only school Google accounts
.setHostedDomainFilter(SCHOOL_DOMAIN)
```

**How we used it:**
- **Authentication:** Firebase Authentication handles the login, email verification link and school-email check. Google sign-in uses Android Credential Manager and is limited to the school domain.
- **Authorization:** Firestore security rules run on Google's servers for every read and write. They decide who can publish, who can use the Emergency category, and who can edit or delete which posts. Secret Council and Faculty codes are in `config/*`, which clients cannot read.
- **Tokens:** the app sends its login ID token to the push sender, which verifies it with Firebase and checks the publisher's role before sending any notification. Its secret keys are in Apps Script Script Properties, not in the code or the app.
- **In transit:** all communication uses HTTPS/TLS.

</details>

<details>
<summary><b>12. Different screen sizes, text sizes and the keyboard</b></summary>

**Where:** `APP/ui/components/BatidHeader.kt` (`FitOneLineText`, lines 89–110), `APP/ui/auth/AuthComponents.kt` (lines 103–108), `APP/ui/student/ProfileScreen.kt`, `APP/MainActivity.kt` (`enableEdgeToEdge`), `APP/ui/student/StudentRoot.kt` and `APP/ui/admin/AdminRoot.kt` (`imePadding`), `AndroidManifest.xml` (`adjustResize`)

```kotlin
// AuthComponents.kt: small screen or large text hides the long description
val screenHeight = LocalConfiguration.current.screenHeightDp.dp
val fontScale = LocalDensity.current.fontScale
val compact = screenHeight < 700.dp || fontScale > 1.15f
val tiny = screenHeight < 600.dp || fontScale > 1.4f
```

**How we used it:**
- `FitOneLineText` makes a title, name or email a little smaller until it fits on one line, instead of breaking in the middle of a word.
- The Log in and Sign up screens read the screen height and the user's font scale, and hide the long description (then the tagline) on small screens or large text, so the header is never covered by the form.
- `enableEdgeToEdge`, `statusBarsPadding` and `imePadding` keep content clear of the status bar and the keyboard, and the bottom bar hides while typing.

</details>

### 🧪 Where these were tested

Loading time, push delivery, network switching, airplane mode and invalid-input cases were tested on five Android phones. See **Section IV: Application Testing** of the project documentation for the results.

### 🚫 Concepts BATid does not use

BATid does not use GPS or location, the camera or Bluetooth. These are not needed for departmental announcements, so the app does not request those permissions. The only background component is the Firebase messaging service that receives push notifications.

## 🧰 Tech Stack

| Layer | Technology |
|---|---|
| Language / IDE | Kotlin, Android Studio |
| UI | Jetpack Compose |
| Authentication | Firebase Authentication (email and password with email verification, Google sign-in through Credential Manager) |
| Database | Cloud Firestore (with offline cache); announcement images stored as compressed Base64 JPEG |
| Push notifications | Firebase Cloud Messaging (FCM), topic-based, data-only messages |
| Push sender | Google Apps Script web app (free), code in `push-sender/Code.gs` |
| Network monitoring | Android ConnectivityManager |
| UI design | Canva |
| Version control | Git and GitHub |

> [!NOTE]
> The project uses the free Firebase **Spark** plan. Cloud Functions were replaced by a free Google Apps Script web app (push sender) due to no budget; the FCM topic design is unchanged. Cloud Storage is not used: images are compressed and saved in Firestore.

## ⚙️ How It Works

1. A publisher signs in and writes an announcement, choosing its category, program and year level, with an optional link and image.
2. The announcement is stored in Cloud Firestore (the image in its own `announcementImages` document), and Firestore security rules check the publisher's role.
3. After the post is saved, the app calls the Apps Script push sender. The sender verifies the publisher's Firebase login, checks the role and author, and sends a data-only push message to the matching FCM topics (for example `bscs_3` or `bsit_all`).
4. Students subscribed to those topics receive the notification, and the app applies their notification preferences.
5. Students open BATid (or tap the notification) and read the full announcement, which is also updated live in their feed.

## 📊 Project Status

| Component | Status |
|---|---|
| Theme, navigation, student and admin screens, menu | ✅ Done |
| Sign up, log in, roles and role codes | ✅ Done |
| Email verification and Google sign-in | ✅ Done |
| Firestore security rules (users, announcements, images) | ✅ Done |
| Announcements in Firestore with offline cache | ✅ Done |
| Links and images in announcements | ✅ Done |
| Topic subscription, push sender and notification preferences | ✅ Done |
| Emergency alert flow with templates | ✅ Done |
| Responsive headers and auth screens (small screens, large text) | ✅ Done |
| Clearer login errors and profile cache fallback on slow internet | ✅ Done |
| Demo content and documentation | 🔄 In progress |

## 📲 Download the App

You can install BATid on any Android phone without Android Studio.

**[Download BATid (APK)](https://drive.google.com/drive/folders/1pAdQR_oVS5Cz3-vPCJEyUU0AhVhi9Czi?usp=sharing)**

1. Open the link on an Android phone (Android 8.0 or newer) and download the `.apk` file.
2. Open the downloaded file. If asked, allow **Install unknown apps** for your browser or Google Drive.
3. If Google Play Protect shows a warning, tap **More details > Install anyway** (the app is not on the Play Store).
4. Open BATid and sign in with your `@g.batstate-u.edu.ph` account, or tap **Continue with Google**.

To update, download the newest APK from the same link. If the install fails, uninstall the old version first.

## 💻 Getting Started (for developers)

**Requirements:** Android Studio (latest stable), JDK 17 or newer, an Android phone or emulator with Android 8.0 (API 26) or higher.

1. Clone the repository:
   ```
   git clone https://github.com/deynblip/BATid.git
   ```
2. Open the project folder in Android Studio and wait for Gradle sync to finish.
3. Make sure `app/google-services.json` is present (it is included in the repository).
4. Connect a phone with USB debugging on, or start an emulator, then press **Run**.

To test sign up, use a school email ending in `@g.batstate-u.edu.ph`.

**Optional, Google sign-in from your own computer:** Continue with Google only works in builds from computers whose SHA-1 fingerprint is registered in Firebase. Run `.\gradlew signingReport`, add the debug `SHA1` in Firebase (Project settings > Your apps > BATid > Add fingerprint), then download the new `google-services.json`. Email and password sign-in works without this.

> [!WARNING]
> Do not upgrade Kotlin, the Android Gradle plugin or the Firebase BoM, and keep `googleid` at 1.1.1 (newer versions need a newer Kotlin).

### 🔨 Build an APK

1. In Android Studio, choose **Build > Clean Project**, then **Build > Generate App Bundles or APKs > Generate APKs**.
2. Click **locate** in the notification. The file is `app/build/outputs/apk/debug/app-debug.apk`; it can be renamed (keep the `.apk` ending).
3. Share the file and install it on a phone. Uninstall an older BATid first if the install fails.

### 📱 Test on different screen sizes

- Use several emulators or phones (a small one such as Pixel 4a and a large one) and open Log in, Sign up, Notifications and Profile.
- Set **Settings > Display > Font size** and **Display size** to the largest, or run `adb shell settings put system font_scale 1.5`, then check that no title, name or email is cut off.
- Reset with `adb shell settings put system font_scale 1.0` (and `adb shell wm density reset` if the density was changed).

### 🩹 Troubleshooting

| Problem | What to check |
|---|---|
| Cannot log in on another device | Check the internet connection and the password (use the eye icon to see extra spaces from keyboard suggestions). The error message ends with a Firebase code such as `(ERROR_...)`; use it to find the cause. Too many failed attempts block the account for a few minutes; use **Forgot password?** |
| Continue with Google fails on a new build | The SHA-1 of that computer is not registered in Firebase (see above) |
| `Unresolved reference` in shared components (for example `EmptyState`, `NoConnectionBanner`, `LocalIsOnline`) | A file in `ui/components` is missing; restore it from Git (right-click it in the Commit panel > Rollback) |

## 🗂️ Project Structure

### Repository layout

```
BATid/
├── app/                                   Android app module
│   ├── build.gradle.kts                   App settings and dependencies (minSdk 26, targetSdk 37)
│   ├── google-services.json               Firebase configuration for the app
│   └── src/main/
│       ├── AndroidManifest.xml            Permissions, MainActivity, FCM service, default notification channel
│       ├── java/com/batid/app/            All Kotlin source code (see the next section)
│       └── res/
│           ├── drawable/                  BATid logo, mascot, CICS logo, splash background, notification icon
│           ├── font/                      Poppins (regular, medium, bold)
│           ├── mipmap-*/                  App launcher icons
│           ├── values/                    strings.xml, themes.xml, launcher background color
│           └── xml/                       backup_rules.xml, data_extraction_rules.xml
├── push-sender/
│   └── Code.gs                            Google Apps Script push sender (no secrets in the file)
├── firestore.rules                        Firestore security rules (roles, codes, validation)
├── gradle/
│   └── libs.versions.toml                 Version catalog (Kotlin, Compose, Firebase)
├── build.gradle.kts                       Project-level Gradle settings
├── settings.gradle.kts                    Project name and modules
├── gradle.properties                      Gradle options
├── gradlew, gradlew.bat                   Gradle wrapper scripts
├── .gitignore                             Files Git should not track
└── README.md                              This file
```

### Source code: `app/src/main/java/com/batid/app/`

```
├── MainActivity.kt                        App entry point; handles taps on push notifications
│
├── data/
│   ├── local/
│   │   └── SavedPrefs.kt                  Saved and read announcements stored on the phone, per account
│   ├── model/
│   │   ├── Announcement.kt                Announcement data, audience label, isFor() and feedFor() filtering
│   │   ├── AppNotification.kt             Items for the bell list (emergency, new announcement, system)
│   │   ├── Enums.kt                       Category, Program, YearLevel, UserRole, PublishStatus
│   │   └── UserProfile.kt                 User profile data and role, program and year helpers
│   ├── network/
│   │   └── ConnectivityObserver.kt        Detects Wi-Fi and cellular changes (online/offline)
│   ├── remote/
│   │   ├── AuthRepository.kt              Sign up, log in, email verification, profile in Firestore
│   │   └── GoogleSignIn.kt                Continue with Google (school accounts only)
│   ├── repository/
│   │   ├── AnnouncementStore.kt           Real-time announcements, publish, edit, delete, push request
│   │   └── ImageStore.kt                  Compresses and stores announcement pictures
│   └── sample/
│       └── SampleAnnouncement.kt          Sample data for previews
│
├── notifications/
│   ├── BatidMessagingService.kt           Receives FCM push messages
│   ├── NotificationHelper.kt              Notification channels and showing notifications
│   ├── NotificationPrefs.kt               Profile notification switches, saved per account
│   ├── OpenFromPush.kt                    Remembers which announcement to open after a tap
│   ├── PushSender.kt                      Asks the Apps Script sender to send a push
│   ├── PushTopics.kt                      Subscribes and unsubscribes the phone from topics
│   └── TopicNames.kt                      Topic names such as bscs_3 and bsit_all
│
├── ui/
│   ├── admin/
│   │   ├── AdminProfileScreen.kt          Publisher profile, Student view and sign out
│   │   ├── AdminRoot.kt                   Admin and Council navigation and bottom bar
│   │   ├── AdminScreens.kt                Dashboard and Manage announcements
│   │   └── AnnouncementFormScreen.kt      New / edit announcement form and Emergency alert screen
│   ├── auth/
│   │   ├── AuthComponents.kt              Shared auth UI: form layout, fields, Google button, password rules
│   │   ├── CompleteProfileScreen.kt       First-time program and year level after Google sign-in
│   │   ├── SignInScreens.kt               Log in and Create account screens
│   │   ├── SplashScreen.kt                Splash screen
│   │   ├── VerifyEmailScreen.kt           "Verify your email" screen
│   │   └── WelcomeScreen.kt               Welcome screen
│   ├── components/
│   │   ├── AnnouncementCard.kt            Announcement card used in lists
│   │   ├── AnnouncementImage.kt           Announcement picture with tap-to-zoom
│   │   ├── BatidBottomBar.kt              Bottom navigation bar
│   │   ├── BatidButton.kt                 Main button style
│   │   ├── BatidHeader.kt                 Blue header, FitOneLineText and rounded sheet
│   │   ├── CategoryChips.kt               Filter pills and category tags
│   │   ├── ConnectionBanner.kt            "No internet connection" banner
│   │   └── SystemBars.kt                  Status bar icon color
│   ├── help/
│   │   ├── HelpDrawer.kt                  Side menu and help destinations
│   │   └── HelpScreens.kt                 Help & FAQ, About, Contact, Privacy
│   ├── navigation/
│   │   ├── BatidApp.kt                    Main navigation and role-based routing
│   │   ├── Routes.kt                      Route names for app, student, admin and help screens
│   │   └── SidePrefs.kt                   Remembers which side a Council member last used
│   ├── student/
│   │   ├── AnnouncementDetailScreen.kt    Full announcement with image, link and Save
│   │   ├── HomeScreen.kt                  Student feed with category filters
│   │   ├── NotificationScreen.kt          In-app notification list
│   │   ├── ProfileScreen.kt               Program, year level and push notification switches
│   │   ├── SavedScreen.kt                 Saved announcements
│   │   ├── SearchScreen.kt                Search and filters
│   │   └── StudentRoot.kt                 Student navigation, bottom bar, permission and topic setup
│   └── theme/
│       ├── Color.kt                       App colors
│       ├── Fonts.kt                       Poppins font family
│       ├── Theme.kt                       BATidTheme
│       └── Type.kt                        Text styles
│
└── util/
    └── TimeFormat.kt                      "2 hr ago" and date formatting
```

### How the folders relate

| Layer | Folders | Role |
|---|---|---|
| **UI (what the user sees)** | `ui/` | Screens and shared components built with Jetpack Compose |
| **Data and backend access** | `data/` | Talks to Firebase Authentication and Firestore, keeps local data on the phone |
| **Notifications** | `notifications/` | Receives and shows push messages, and asks the sender to send them |
| **Backend code we wrote** | `firestore.rules`, `push-sender/Code.gs` | Security rules and the Apps Script push sender |

> [!NOTE]
> `local.properties` is created by Android Studio for your own computer (SDK path). It should not be committed.

## 🔒 Security Notes

- The Faculty and Council sign-up codes are stored only in Firestore, in documents that apps cannot read. They are never written in the code or in this repository.
- The push sender's service account key is stored only in the Apps Script project's Script Properties.
- 🚫 Do not commit passwords, service account keys or any secret code.
- Administrator accounts can only be assigned in the Firebase console. Presentation accounts can skip email verification only through a field set in the console (`skipEmailVerification`); the app cannot set it.
- Users can change only their year level; role and program are locked by the security rules.

## 🚧 Limitations and Future Work

- Faculty and Council codes are shared per role; per-person codes with an expiry date would be safer.
- The APK is a test (debug) build shared by link; a signed release build would need its own SHA-1 fingerprint for Google sign-in.
- Profile pictures and section-level targeting are not included.
- Screen-size fixes cover the shared header, Profile and the auth screens; Home, Search, Saved and the admin screens still need testing on very small screens and the largest font size.
- Images are limited to one per announcement (under 400 KB) because Cloud Storage is not used.

## 👩‍💻 Developers

- Boo, Vianci Mariz
- Banaag, Ace Angela
- Cura, Dane Mercy

**Course:** CS 312 Mobile Computing, Computer Science Department
**School:** College of Informatics and Computing Sciences, Batangas State University – The National Engineering University, Alangilan Campus

---

<div align="center">

**Stay BATid, stay informed.** 📣

</div>