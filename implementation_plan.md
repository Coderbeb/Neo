# Neo - Complete Implementation Plan 📱

## Table of Contents
1.  [Project Setup](#1-project-setup-🛠️)
2.  [Architecture Overview](#2-architecture-overview-🏗️)
3.  [UI Implementation](#3-ui-implementation-🎨)
4.  [Accessibility Service](#4-accessibility-service-♿)
5.  [Permission System](#5-permission-system-🔐)
6.  [Foreground Service](#6-foreground-service-🧠)
7.  [Voice Engine (SpeechRecognizer)](#7-voice-engine-speechrecognizer-🗣️)
8.  [Text-to-Speech Engine](#8-text-to-speech-engine-🔊)
9.  [State Machine](#9-state-machine-🔄)
10. [Command Brain (6-Phase Engine)](#10-command-brain-6-phase-engine-🧩)
11. [Action Executor](#11-action-executor-⚡)
12. [Hardware Controls](#12-hardware-controls-⚙️)
13. [App Control System](#13-app-control-system-📱)
14. [Screen Reading](#14-screen-reading-📖)
15. [Phone Calls and Contacts](#15-phone-calls-and-contacts-📞)
16. [SMS System](#16-sms-system-💬)
17. [Media Control](#17-media-control-⏯️)
18. [Utilities](#18-utilities-🧰)
19. [Navigation](#19-navigation-🗺️)
20. [Notification System](#20-notification-system-🔔)
21. [Chat Monitoring](#21-chat-monitoring-🗨️)
22. [Security Vault](#22-security-vault-🛡️)
23. [Gemini Background Learning](#23-gemini-background-learning-🤖)
24. [Database Design](#24-database-design-💾)
25. [Logs Feature](#25-logs-feature-📜)
26. [First Time Setup Flow](#26-first-time-setup-flow-🚀)
27. [Error Handling](#27-error-handling-⚠️)
28. [Testing Plan](#28-testing-plan-🧪)
29. [File Structure](#29-file-structure-📂)
30. [Development Tools and Recommendations](#30-development-tools-and-recommendations-💻)

---

## 1. Project Setup 🛠️

### Project Configuration
- **Language:** 100% Kotlin
- **Minimum SDK:** API 26 (Android 8.0)
- **Target SDK:** API 34 (Android 14)
- **Build System:** Gradle with Kotlin DSL
- **Architecture Pattern:** MVVM with Clean Architecture principles
- **Dependency Injection:** Hilt
- **Database:** Room
- **Background Work:** Kotlin Coroutines and WorkManager
- **Network:** Retrofit with OkHttp (only for Gemini API)
- **UI Framework:** Traditional XML layouts (No Jetpack Compose)

### Dependencies Required
- **Hilt** for dependency injection
- **Room** for local database
- **Kotlin Coroutines** for async operations
- **WorkManager** for background Gemini tasks
- **Retrofit and OkHttp** for Gemini API calls
- **Google Gson** for JSON parsing
- **AndroidX Core KTX**
- **AndroidX Lifecycle** (ViewModel, LiveData, Service)
- **AndroidX Activity KTX** for permission handling
- **Material Design Components** for UI

### Manifest Declarations
The `AndroidManifest.xml` must declare:
1.  `MainActivity` (the single screen UI)
2.  `NeoForegroundService` (the brain service) with `foregroundServiceType` including `microphone`
3.  `NeoAccessibilityService` with its `meta-data` pointing to accessibility config XML
4.  `NeoNotificationListenerService`
5.  All permissions listed in [Section 5](#5-permission-system-🔐)

---

## 2. Architecture Overview 🏗️

### Component Diagram

```text
┌─────────────────────────────────────────────────┐
│                  MainActivity                    │
│  (4 Buttons + Logs Screen)                       │
│  - Enable Accessibility                          │
│  - Grant Permissions                             │
│  - Start Voice Control                           │
│  - Stop All Services                             │
│  - Logs View                                     │
└──────────────────┬──────────────────────────────┘
                   │ starts/stops
                   ▼
┌─────────────────────────────────────────────────┐
│            NeoForegroundService                 │
│  ┌──────────────┐  ┌──────────────────────┐     │
│  │ SpeechRecognizer│  │   TTS Manager     │     │
│  │ Manager      │  │                      │     │
│  └──────┬───────┘  └──────────┬───────────┘     │
│         │                     │                  │
│  ┌──────▼──────────────────────▼───────────┐     │
│  │          State Machine                  │     │
│  │  SLEEPING → ACTIVE → EXECUTING →        │     │
│  │  WAITING_RESPONSE                       │     │
│  └──────────────┬───────────────────────────┘     │
│                 │                                  │
│  ┌──────────────▼───────────────────────────┐     │
│  │         Command Brain                      │     │
│  │  Phase 1: Pre-processing                   │     │
│  │  Phase 2: Synonym Lookup                   │     │
│  │  Phase 3: Pattern Matching                 │     │
│  │  Phase 4: Learned Memory                   │     │
│  │  Phase 5: Fuzzy Matching                   │     │
│  │  Phase 6: Context Resolver                 │     │
│  └──────────────┬───────────────────────────┘     │
│                 │                                  │
│  ┌──────────────▼───────────────────────────┐     │
│  │        Action Executor                     │     │
│  │  - Hardware Controls                       │     │
│  │  - Intent Launcher                         │     │
│  │  - Accessibility Bridge                    │     │
│  └──────────────────────────────────────────┘     │
│                                                    │
│  ┌──────────────────────────────────────────┐     │
│  │     Gemini Background Worker               │     │
│  │  (WorkManager - async learning)            │     │
│  └──────────────────────────────────────────┘     │
└─────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────┐
│         NeoAccessibilityService                   │
│  - Receives all screen events                    │
│  - Traverses UI trees                            │
│  - Performs click/type/scroll actions             │
│  - Communicates via shared singleton bridge       │
└─────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────┐
│       NeoNotificationListenerService              │
│  - Receives all notifications                    │
│  - Filters relevant ones                         │
│  - Forwards to foreground service                │
└─────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────┐
│              Room Database                        │
│  - synonyms_table                                │
│  - learned_commands_table                        │
│  - failed_commands_queue                         │
│  - command_history                               │
│  - contact_aliases                               │
│  - user_settings                                 │
│  - app_profiles                                  │
│  - logs_table                                    │
└─────────────────────────────────────────────────┘
```

### Communication Between Components
- **MainActivity** ↔ **ForegroundService**: Via bound service connection and intents.
- **ForegroundService** ↔ **AccessibilityService**: Via a shared singleton object called `AccessibilityBridge`.
  - `AccessibilityBridge` holds two queues: action requests (service → accessibility) and event data (accessibility → service).
- **NotificationListenerService** ↔ **ForegroundService**: Via `LocalBroadcastManager` or shared singleton.
- **Database Access**: Through Repository classes injected via Hilt.

---

## 3. UI Implementation 🎨

### Single Activity with Single Screen
The app has **ONE activity** and **ONE screen**. No fragments. No navigation. Just a vertical scrollable layout.

### Layout Structure

#### Top Section — App Header
- App icon and name **"Neo"** in large bold text.
- Tagline *"Voice Assistant for Visually Impaired"* in smaller text.
- **Status Indicator**: A colored circle with status text:
  - ⚪ **Grey**: "Setup Incomplete" (pending accessibility/permissions).
  - 🔴 **Red**: "Neo is not running" (services stopped).
  - 🟡 **Yellow**: "Neo is sleeping" (waiting for wake word).
  - 🟢 **Green**: "Neo is active" (processing commands).

#### Middle Section — 4 Action Buttons
1.  **Button 1: Enable Accessibility Service**
    - Large button with accessibility icon.
    - Status text: "Not Enabled" (red) or "Enabled ✓" (green).
    - **Action**: Fires intent to `Settings.ACTION_ACCESSIBILITY_SETTINGS`.
2.  **Button 2: Grant All Permissions**
    - Large button with permissions icon.
    - Status text: "X/Y Permissions Granted" or "All Permissions Granted ✓".
    - **Action**: Starts sequential permission request flow.
3.  **Button 3: Start Voice Control**
    - Large button with microphone icon (primary color).
    - **DISABLED** until Button 1 and 2 are completed.
    - **Action**: Starts `NeoForegroundService`.
    - Updates to "Voice Control Active" with pulsing animation.
4.  **Button 4: Stop All Services**
    - Large button with stop icon (red).
    - **DISABLED** when services are not running.
    - **Action**: Stops services, destroys SpeechRecognizer, shuts down TTS.

#### Bottom Section — Logs
- **Button 5 / Section**: Logs (expandable or scrollable).
- Shows real-time app information in a scrollable list.
- **Log Categories**:
  - **System Logs**: Service states, TTS ready, etc.
  - **Data Logs**: Contacts found, synonyms loaded.
  - **Runtime Logs**: "Heard: [text]", "Executed: [action]".
  - **Errors**: "Error: [description]".

### Logs Implementation Details
- Stored in `logs_table` in Room database.
- Observed via `LiveData`.
- Max **500 logs** stored (older auto-deleted).
- **Color Coded**: 🟢 Success, 🔴 Error, ⚪ Info, 🟡 Warning.
- `LogManager` singleton accessible from anywhere.

### UI Behavior Rules
- **Launch Check**: Always check accessibility/permissions state on `onResume`.
- **Status Updates**: Real-time via LiveData from foreground service.
- **Accessibility**: Entire UI works with TalkBack.
- **Orientation**: Locked to portrait.
- **Theme**: Dark by default.

---

## 4. Accessibility Service ♿

### Service Declaration
`NeoAccessibilityService` extends `AccessibilityService`. Declared in manifest with `meta-data` pointing to XML config.

### Configuration XML Settings
- `accessibilityEventTypes`: `typeAllMask`
- `accessibilityFeedbackType`: `feedbackSpoken`
- `canRetrieveWindowContent`: `true`
- `accessibilityFlags`: `flagReportViewIds`, `flagRetrieveInteractiveWindows`, `flagRequestKeyEvents`, `flagIncludeNotImportantViews`
- `notificationTimeout`: 100ms

### Core Responsibilities
1.  **Screen Event Monitoring**:
    - Listens for `TYPE_WINDOW_STATE_CHANGED`, `TYPE_VIEW_CLICKED`, etc.
    - Extracts package name, event type, source node.
    - Sends to `AccessibilityBridge`.
2.  **UI Tree Traversal**:
    - `getRootInActiveWindow()` to get screen root.
    - Recursively traverses nodes to extract text, IDs, class names, bounds.
    - Builds structured list of elements.
3.  **Action Execution**:
    - **CLICK**: `performAction(ACTION_CLICK)`
    - **TYPE**: `performAction(ACTION_SET_TEXT)`
    - **SCROLL**: `performAction(ACTION_SCROLL_...)`
    - **GLOBAL**: Back, Home, Recents, Notifications.
4.  **Key Event Interception**:
    - Intercepts Volume Up + Down to **Wake Neo**.

### Element Finding Strategy (Priority Order)
1.  **By Resource ID**: `com.whatsapp:id/menuitem_search`
2.  **By Content Description**: "Search", "खोजें"
3.  **By Text**: Exact text match.
4.  **By Class Type**: e.g., all Buttons.
5.  **By Position**: Screen bounds.

### App Profiles
Pre-defined element identifiers for popular apps (WhatsApp, YouTube) stored in `app_profiles` table for reliability.

### AccessibilityBridge (Shared Singleton)
- **Shared State**: `currentScreenContent`, `currentPackageName`.
- **Queues**: `actionRequestQueue`, `actionResultCallback`.
- **Methods**: `requestScreenRead()`, `requestClick()`, `requestType()`.

---

## 5. Permission System 🔐

### Runtime Permissions
- `RECORD_AUDIO` (Voice input)
- `CALL_PHONE`, `ANSWER_PHONE_CALLS`, `READ_PHONE_STATE`
- `READ_CONTACTS`, `WRITE_CONTACTS`
- `READ_CALL_LOG`
- `SEND_SMS`, `READ_SMS`, `RECEIVE_SMS`
- `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`
- `CAMERA`
- `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `READ_MEDIA_AUDIO` (Android 13+)
- `READ_EXTERNAL_STORAGE` (Android 12-)
- `POST_NOTIFICATIONS` (Android 13+)
- `BLUETOOTH_CONNECT` (Android 12+)
- `NEARBY_WIFI_NETWORKS` (Android 13+)

### Special Permissions (Settings Navigation)
- **Accessibility Service** (Button 1)
- **Notification Listener**
- **WRITE_SETTINGS** (Brightness, Timeout)
- **SYSTEM_ALERT_WINDOW** (Overlays)
- **ACCESS_NOTIFICATION_POLICY** (DND)
- **REQUEST_IGNORE_BATTERY_OPTIMIZATIONS**

### Permission Request Flow
1.  **Explanation Dialog**: "Neo needs permissions..."
2.  **Batch Requests**:
    - Batch 1: Core (Mic, Phone, Contacts)
    - Batch 2: SMS & Location
    - Batch 3: Storage & Media
    - Batch 4: Connectivity (Bluetooth, WiFi)
3.  **Special Permissions**: Directs user to specific system settings screens.

---

## 6. Foreground Service 🧠

### NeoForegroundService
The heart of the application. It runs continuously and orchestrates all components.

### Lifecycle
- **START**: `startForegroundService()` called from UI.
- **INIT**: Creates `SpeechRecognizerManager`, `TTSManager`, `CommandBrain`, `ActionExecutor`.
- **NOTIFICATION**: Shows persistent notification "Neo is listening...".
- **BIND**: Binds to `AccessibilityBridge`.
- **DESTROY**: Releases all resources.

### Wake Word Detection
- Uses `SpeechRecognizer` in continuous listening mode.
- Filters partial results for keywords: **"Neo"**, **"Hey Neo"**, **"Suniyo"**.
- Triggers state transition: `SLEEPING` → `ACTIVE`.

### Audio Focus Management
- Requests `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` when speaking (TTS).
- Abandons focus when listening.

---

## 7. Voice Engine (SpeechRecognizer) 🗣️

### Configuration
- **Engine**: Standard Google `SpeechRecognizer`.
- **Language**: `hi-IN` (Hindi India) - supports mixed Hindi/English ("Hinglish").
- **Intent Extras**:
  - `EXTRA_PARTIAL_RESULTS`: true (for faster wake word).
  - `EXTRA_MAX_RESULTS`: 1.
  - `EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS`: 1500.

### Continuous Listening Loop
1.  `startListening()`
2.  `onResults()` or `onError()`
3.  Process text.
4.  Restart `startListening()` immediately (unless stopped).
5.  **Error Handling**: If error 7 (No Match) or error 6 (Timeout), restart instantly.

---

## 8. Text-to-Speech Engine 🔊

### Configuration
- **Engine**: Android `TextToSpeech`.
- **Language**: Dynamically switches between `Locale.ENGLISH` and `Locale("hi", "IN")`.
- **Init**: Checks for installed language data.

### Features
- **Queueing**: `QUEUE_FLUSH` (interrupt current) or `QUEUE_ADD` (append).
- **UtteranceProgressListener**: To know when speaking finishes (to resume listening).
- **Contextual Language**:
  - If response contains Hindi chars → use Hindi voice.
  - If response is English → use English voice.

---

## 9. State Machine 🔄

### States
1.  **SLEEPING**: Service running, mic on, ignoring everything except "Neo".
2.  **ACTIVE**: Woken up, mic on, waiting for command.
3.  **EXECUTING**: Processing command, mic paused (usually), TTS speaking.
4.  **WAITING_RESPONSE**: Asked a question ("Did you mean X?"), waiting for "Yes/No".

### Transitions
- `SLEEPING` --("Neo")--> `ACTIVE`
- `ACTIVE` --(Command)--> `EXECUTING`
- `EXECUTING` --(Done)--> `SLEEPING`
- `ACTIVE` --(Timeout 10s)--> `SLEEPING`
- `EXECUTING` --(Needs Confirm)--> `WAITING_RESPONSE`

---

## 10. Command Brain (6-Phase Engine) 🧩

This is the intelligence pipeline. Every voice input goes through these 6 phases:

### Phase 1: Pre-processing
- Lowercase conversion.
- Trim whitespace.
- Remove filler words ("please", "karo", "zara").
- Example: "Please WhatsApp open karo" → "whatsapp open".

### Phase 2: Synonym Lookup
- Checks `synonyms_table` in DB.
- Replaces variations with standard terms.
- "chalu karo", "enable", "on" → "turn_on".
- "bhejo", "send", "karo" → "send".

### Phase 3: Pattern Matching
- Checks strict Regex patterns.
- `Call {name}` → `ACTION_CALL` + name.
- `Search {query} on {app}` → `ACTION_SEARCH` + query + app.

### Phase 4: Learned Memory
- Checks `learned_commands_table`.
- If user previously taught "magic word" = "open youtube", it resolves here.

### Phase 5: Fuzzy Matching
- Uses **Levenshtein Distance** algorithm.
- Matches input against known command list.
- If match score > 80%, assume match.

### Phase 6: Context Resolver
- If command is "click *this*" or "read *it*":
- Checks `AccessibilityBridge` for current screen content.
- Finds focused or relevant element.

---

## 11. Action Executor ⚡

Router that takes a resolved `CommandAction` and delegates it to the right controller.

### Controllers
- `HardwareController`: WiFi, BT, Flashlight.
- `AppController`: Launch apps, kill apps.
- `CallController`: Phone operations.
- `MediaController`: Music control.
- `NavigationController`: Maps.
- `AccessibilityBridge`: Clicks, scrolls, text entry.

---

## 12. Hardware Controls ⚙️

- **WiFi**: `WifiManager` (Android <10) or Intent Panel (Android 10+).
- **Bluetooth**: `BluetoothAdapter` or Intent Panel.
- **Flashlight**: `CameraManager.setTorchMode`.
- **Volume**: `AudioManager`.
- **DND**: `NotificationManager.setInterruptionFilter`.
- **Brightness**: `Settings.System.putInt`.
- **Battery**: `BatteryManager`.

---

## 13. App Control System 📱

### Launching
- `PackageManager.getLaunchIntentForPackage()`.
- Fuzzy match app name ("Whatapp" → "WhatsApp").

### In-App Interaction
- Uses Accessibility Service to control other apps.
- **Universal Search**: "Search X in Y"
  - Launch Y.
  - Wait for load.
  - Find search button → Click.
  - Find edit text → Type X.
  - Find enter/search icon → Click.

---

## 14. Screen Reading 📖

### Features
- **"Read this screen"**: Iterates all visible text nodes and speaks them.
- **"What is on screen?"**: Summarizes headings and buttons.
- **"Read from top"**: Sequential reading.

---

## 15. Phone Calls and Contacts 📞

### Contact Loading
- Loads all contacts with phone numbers into `contact_aliases` table on startup.
- Normalizes names for easy matching.

### Calling
- `ACTION_CALL` intent.
- Dual SIM handling: Uses default SIM or asks user.

### Incoming Call Announcer
- Listens to `PhoneStateListener`.
- "Call from Mom. Do you want to pick up?"
- Voice command "Pick up" (accepts) or "Cut" (rejects).

---

## 16. SMS System 💬

- **Send**: `SmsManager.sendTextMessage`.
- **Read**: Queries `Telephony.Sms.Inbox`.
- **Incoming**: `BroadcastReceiver` triggers Neo to read out sender and body.

---

## 17. Media Control ⏯️

- **Play/Pause/Next/Prev**: Sends `KeyEvent` via `AudioManager` or Accessibility `GLOBAL_ACTION_MEDIA_...`.
- Works with Spotify, YouTube, default players.

---

## 18. Utilities 🧰

- **Calculator**: "Calculate 5 plus 3" (Internal logic).
- **Date/Time**: "What time is it?".
- **Alarm**: `AlarmClock.ACTION_SET_ALARM`.
- **Timer**: `AlarmClock.ACTION_SET_TIMER`.

---

## 19. Navigation 🗺️

- **"Take me to X"**: Fires Google Maps intent `google.navigation:q=X`.
- **"Where am I?"**: Uses `LocationManager` + Geocoder to get address.

---

## 20. Notification System 🔔

### NeoNotificationListenerService
- Extends `NotificationListenerService`.
- **Filter**: Ignores system/ongoing notifications.
- **Announce**: "Notification from WhatsApp: Message from Rahul saying Hi".
- **Reply**: "Reply to this" → Uses `RemoteInput` from notification actions to send voice reply.

---

## 21. Chat Monitoring 🗨️

- Specifically monitors WhatsApp/Telegram notifications.
- Groups messages: "3 messages from Rahul".
- **"Read my messages"**: Reads unread notifications.

---

## 22. Security Vault 🛡️

### Protected Actions
- Reading OTPs.
- Opening Banking Apps.
- Deleting Photos.

### Mechanism
- Requires **4-digit PIN** (set during setup).
- If command is protected, Neo asks: "Please speak your PIN".
- Validates PIN before executing.

---

## 23. Gemini Background Learning 🤖

### The Loop
1.  Command fails (Brain returns `UNKNOWN`).
2.  Voice input + Screen Context saved to `failed_commands_queue`.
3.  **WorkManager** (GeminiWorker) runs every 15 mins (or when network available).
4.  Sends prompt to Gemini API: *"User said 'X' while on screen 'Y'. Valid actions are [...]. Map this to a JSON command."*
5.  Gemini returns JSON mapping.
6.  Neo saves mapping to `learned_commands_table`.
7.  **Next time**: Command works instantly!

---

## 24. Database Design 💾

### Tables (Room)
1.  **`synonyms_table`**: `(term, standard_term)`
2.  **`learned_commands_table`**: `(phrase, action_json, context)`
3.  **`failed_commands_queue`**: `(id, phrase, timestamp)`
4.  **`logs_table`**: `(id, timestamp, category, message, level)`
5.  **`app_profiles`**: `(package_name, element_map_json)`
6.  **`contact_aliases`**: `(name, number)`

---

## 25. Logs Feature 📜

- **Purpose**: Debugging and Trust (User sees what's happening).
- **Implementation**: RecyclerView with `ListAdapter`.
- **Auto-scroll**: Always scrolls to bottom on new log.

---

## 26. First Time Setup Flow 🚀

1.  **Welcome Screen**: TTS greeting.
2.  **Permissions**: Sequential dialogs.
3.  **Accessibility**: Guide user to settings.
4.  **Voice Training**: "Say 'Neo' 3 times".
5.  **PIN Setup**: Create security PIN.
6.  **Tutorial**: Interactive walk-through.

---

## 27. Error Handling ⚠️

- **No Internet**: "I am offline, but I can do local tasks."
- **App Not Found**: "I can't find WhatsApp on your phone."
- **Element Not Found**: "I can't find the search button on this screen."
- **Permission Denied**: "I need permission to do that."

---

## 28. Testing Plan 🧪

1.  **Unit Tests**: Command Brain logic, Utility functions.
2.  **Instrumented Tests**: Database, DAO.
3.  **Manual Testing**:
    - Real device (Xiaomi/Samsung/Pixel).
    - TalkBack enabled vs disabled.
    - Noisy environment test.
    - Offline mode test.

---

## 29. File Structure 📂

```
neo/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/neo/assistant/
│   │   │   │   ├── di/                          # Dependency Injection
│   │   │   │   │   ├── AppModule.kt
│   │   │   │   │   ├── DatabaseModule.kt
│   │   │   │   │   └── ServiceModule.kt
│   │   │   │   ├── ui/                          # UI Layer
│   │   │   │   │   ├── MainActivity.kt
│   │   │   │   │   ├── MainViewModel.kt
│   │   │   │   │   ├── LogsAdapter.kt
│   │   │   │   ├── service/                     # Services
│   │   │   │   │   ├── NeoForegroundService.kt
│   │   │   │   │   ├── NeoAccessibilityService.kt
│   │   │   │   │   ├── NeoNotificationListener.kt
│   │   │   │   ├── voice/                       # Voice Engine
│   │   │   │   │   ├── SpeechRecognizerManager.kt
│   │   │   │   │   ├── TTSManager.kt
│   │   │   │   ├── brain/                       # Command Brain
│   │   │   │   │   ├── CommandBrain.kt
│   │   │   │   │   ├── processors/
│   │   │   │   │   │   ├── PreProcessor.kt
│   │   │   │   │   │   ├── SynonymLookup.kt
│   │   │   │   │   │   ├── PatternMatcher.kt
│   │   │   │   │   │   ├── FuzzyMatcher.kt
│   │   │   │   │   │   └── ContextResolver.kt
│   │   │   │   ├── executor/                    # Action Executors
│   │   │   │   │   ├── ActionExecutor.kt
│   │   │   │   │   ├── HardwareController.kt
│   │   │   │   │   ├── AppController.kt
│   │   │   │   │   ├── CallController.kt
│   │   │   │   │   └── AccessibilityBridge.kt
│   │   │   │   ├── data/                        # Data Layer
│   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   ├── dao/
│   │   │   │   │   ├── entities/
│   │   │   │   │   └── repository/
│   │   │   │   ├── worker/                      # WorkManager
│   │   │   │   │   ├── GeminiWorker.kt
│   │   │   │   ├── utils/
│   │   │   │   │   ├── Constants.kt
│   │   │   │   │   ├── LogManager.kt
│   │   │   │   │   └── Permissions.kt
```

---

## 30. Development Tools and Recommendations 💻

### IDE and Agent Setup
- **Primary IDE**: Antigravity IDE (or Android Studio).
- **Agent Instructions**: Prompt agent to build one component at a time, strictly following this plan.

### Recommended MCPs
- **Android Documentation MCP**: For correct API usage.
- **File System MCP**: For reading/writing project files.

### Build Strategy
1.  **Phase 1**: Foundation (Project setup, DB, Hilt).
2.  **Phase 2**: UI (Main screen, Logs).
3.  **Phase 3**: Core Services (Foreground, Accessibility).
4.  **Phase 4**: Voice Engine (STT, TTS).
5.  **Phase 5**: State Machine.
6.  **Phase 6**: Command Brain.
7.  **Phase 7**: Action Executors.
8.  **Phase 8**: Advanced Accessibility (Screen reading).
9.  **Phase 9**: Notifications.
10. **Phase 10**: Gemini Learning & Polish.

### Important Warnings ⚠️
- **Main Thread**: SpeechRecognizer MUST be on main thread.
- **Background**: Database ops MUST be on background thread.
- **Service**: Start foreground within 5 seconds.
- **Permissions**: Handle Android 13+ differences.
- **Testing**: **MUST** test on real device (Emulator lacks hardware/mic features).
