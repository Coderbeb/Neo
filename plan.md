# Neo — Complete Project Plan
## The Fully Autonomous Phone Assistant for Blind & Visually Impaired Users

---

**Document Version:** 2.0  
**Date:** February 2025  
**Status:** Ready for Development  
**Application Name:** Neo  
**Wake Word:** Neo  
**Supported Languages:** Hindi, English, Hinglish  
**Target Platform:** Android 8.0+ (API 26)  
**APK Size Target:** Under 15 MB  
**Language:** Kotlin (100%)  

---

## Table of Contents

1. [What is Neo?](#1-what-is-neo)
2. [Who is it For?](#2-who-is-it-for)
3. [Core Philosophy — 7 Principles](#3-core-philosophy--7-principles)
4. [System Architecture — Big Picture](#4-system-architecture--big-picture)
5. [Feature 1: Neo Wake Word System](#5-feature-1-neo-wake-word-system)
6. [Feature 2: Volume Button Activation](#6-feature-2-volume-button-activation)
7. [Feature 3: Audio Intelligence — 5-Layer Filtering](#7-feature-3-audio-intelligence--5-layer-filtering)
8. [Feature 4: The Command Brain — 7-Phase Engine](#8-feature-4-the-command-brain--7-phase-engine)
9. [Feature 5: Language Mirroring](#9-feature-5-language-mirroring)
10. [Feature 6: Massive Synonym Database](#10-feature-6-massive-synonym-database)
11. [Feature 7: Adaptive Memory & Learning](#11-feature-7-adaptive-memory--learning)
12. [Feature 8: Gemini AI Integration](#12-feature-8-gemini-ai-integration)
13. [Feature 9: Universal App Control](#13-feature-9-universal-app-control)
14. [Feature 10: Smart Screen Reading](#14-feature-10-smart-screen-reading)
15. [Feature 11: Multi-Step Autonomous Tasks](#15-feature-11-multi-step-autonomous-tasks)
16. [Feature 12: Phone Calls & Contacts](#16-feature-12-phone-calls--contacts)
17. [Feature 13: Hardware Toggles](#17-feature-13-hardware-toggles)
18. [Feature 14: Media Control & Utilities](#18-feature-14-media-control--utilities)
19. [Feature 15: Security Vault](#19-feature-15-security-vault)
20. [Feature 16: UPI & Banking App Safety](#20-feature-16-upi--banking-app-safety)
21. [Feature 17: Blind Navigation System](#21-feature-17-blind-navigation-system)
22. [Feature 18: Raspberry Pi Integration](#22-feature-18-raspberry-pi-integration)
23. [Feature 19: Chat Monitoring & Auto-Readout](#23-feature-19-chat-monitoring--auto-readout)
24. [Feature 20: Feedback System](#24-feature-20-feedback-system)
25. [Complete Command List (86 Commands)](#25-complete-command-list-86-commands)
26. [Offline vs Online Behavior](#26-offline-vs-online-behavior)
27. [Accuracy Strategy](#27-accuracy-strategy)
28. [Latency Targets](#28-latency-targets)
29. [Error Handling Philosophy](#29-error-handling-philosophy)
30. [App Permissions](#30-app-permissions)
31. [Technology Stack](#31-technology-stack)
32. [Development Timeline — 14 Weeks](#32-development-timeline--14-weeks)
33. [Testing Plan](#33-testing-plan)
34. [Device Compatibility](#34-device-compatibility)
35. [Data Flow — Complete Example](#35-data-flow--complete-example)

---

## 1. What is Neo?

Neo is a **complete autonomy system** for blind and visually impaired people. It acts as a virtual finger and virtual eye for the Android phone.

The app uses Android's Accessibility Service to:
- **See** what is on the screen (read text, find buttons, detect input fields)
- **Touch** the screen on behalf of the user (tap buttons, scroll pages, type text)
- **Listen** to the user's voice commands and execute them
- **Speak** back results, confirmations, and screen content
- **Learn** how the user speaks and adapt over time
- **Navigate** the real world using maps
- **Connect** to a Raspberry Pi for environmental awareness

> **One sentence summary:** Neo gives a blind person complete control over their phone and surroundings using only their voice.

---

## 2. Who is it For?

**Primary Users:**
- Blind and visually impaired individuals
- Users with physical disabilities limiting touch interaction
- Elderly users who find touchscreen navigation difficult

**Key Principle:** Every single feature must work with ZERO visual feedback. The user should never need to look at the screen for any reason.

---

## 3. Core Philosophy — 7 Principles

| # | Principle | Rule |
|---|-----------|------|
| 1 | **Blind-First Design** | If a sighted person needs to look at the screen to fix something, the feature is broken. |
| 2 | **Zero On-Device ML Models** | No downloaded AI models on the phone. Intelligence comes from smart algorithms + cloud APIs when needed. Keeps APK small and fast. |
| 3 | **Accuracy Over Speed** | Doing the wrong thing is worse than doing nothing. Ask for confirmation when unsure. |
| 4 | **Graceful Degradation** | No internet? Core features still work 100%. Internet available? Unlock advanced features. |
| 5 | **Latency Under 300ms** | For local commands, action must begin within 300 milliseconds of user finishing speaking. |
| 6 | **Real Voice Only** | Never react to system sounds, speaker output, call audio, TV, or any non-direct-voice source. |
| 7 | **Financial Safety** | Never store PINs, account numbers, or transaction data. Double-confirm money actions. |

---

## 4. System Architecture — Big Picture

**Input Sources:** Voice (Mic), Bluetooth Button, Volume Buttons

**Processing Pipeline (in order):**

```
User Input (Voice / Buttons)
        │
        ▼
┌─────────────────────────┐
│   AUDIO INTELLIGENCE    │  ← 5 layers of filtering (real voice only)
└───────────┬─────────────┘
            ▼
┌─────────────────────────┐
│     COMMAND BRAIN       │  ← 7 phases of intent classification
└───────────┬─────────────┘
            ▼
┌─────────────────────────┐
│    SECURITY CHECK       │  ← Only for: unlock phone + locked apps
└───────────┬─────────────┘
            ▼
┌─────────────────────────┐
│   ACTION EXECUTORS      │
│                         │
│  • Screen Control       │  (tap, scroll, read, type)
│  • Phone Calls & SMS    │
│  • Hardware Toggles     │  (WiFi, BT, flash, brightness)
│  • Media Control        │  (music, video)
│  • Maps & Navigation    │  (100km radius)
│  • Raspberry Pi         │  (camera, ultrasonic sensor)
│  • Auto Tasks           │  (multi-step autonomous)
│  • UPI & Banking        │  (safe mode with double confirm)
└───────────┬─────────────┘
            ▼
┌─────────────────────────┐
│   FEEDBACK ENGINE       │  ← Voice (TTS) + Sound Effects + Vibration
│                         │     Always in user's detected language
└───────────┬─────────────┘
            ▼
┌─────────────────────────┐
│   LEARNING ENGINE       │  ← Saves commands, adapts to accent,
│                         │     learns preferences (runs in background)
└─────────────────────────┘
```

---

## 5. Feature 1: Neo Wake Word System

The app responds to the wake word **"Neo"**. It can appear **anywhere** in the sentence.

### 5.1 Five Activation Modes

| Mode | Example | Behavior |
|------|---------|----------|
| **MODE 1: FRONT** (Most Common) | "Neo, open WhatsApp" / "Neo, call Mom" | Strip "Neo", execute rest |
| **MODE 2: END** | "Open WhatsApp, Neo" / "Turn on flashlight Neo" | Strip "Neo", execute rest |
| **MODE 3: MIDDLE** | "Please Neo open WhatsApp" / "Can you Neo call John" | Strip "Neo", execute rest |
| **MODE 4: ONLY WAKE WORD** | User says just: "Neo" | App responds: "Haan, boliye" / "Yes, I'm listening". Then waits for the next command **without** needing "Neo" again. |
| **MODE 5: CONTINUOUS** | No wake word needed within 60-second window | After system is ACTIVE, subsequent commands don't need "Neo" until 60-second idle timeout |

### 5.2 State Machine

```
States: SLEEPING, ACTIVE, EXECUTING, WAITING_RESPONSE

SLEEPING  ──("Neo" or Volume Buttons)──►  ACTIVE
ACTIVE    ──(60 sec silence or Volume Buttons)──►  SLEEPING
ACTIVE    ──(Command received)──►  EXECUTING
EXECUTING ──(Task done)──►  ACTIVE (timer reset to 60s)
ACTIVE    ──(System asks question)──►  WAITING_RESPONSE
WAITING_RESPONSE ──(User answers)──►  ACTIVE
```

### 5.3 60-Second Idle Timeout — Rules

- When ACTIVE and no command for 60 seconds → transition to SLEEPING
- Announce: "Main so raha hoon. Neo bolke jagao." (Hindi) / "Going to sleep. Say Neo to wake me." (English)
- After sleeping: only responds to "Neo" wake word or volume button press
- **During active task execution, the timer is PAUSED. It resumes after the task completes.**
- **Continuous mode example flow:**
  - User: "Neo, open WhatsApp" ← wakes system
  - App: "WhatsApp khul gaya"
  - User: "Search for John" ← no "Neo" needed
  - App: "John search kar rahe hain"
  - User: "Send hello" ← no "Neo" needed
  - App: "Message bhej diya"
  - ... 60 seconds of silence ...
  - App goes to SLEEP
  - User: "Open settings" ← **IGNORED** (need "Neo")
  - User: "Neo, open settings" ← **WORKS**

---

## 6. Feature 2: Volume Button Activation

### 6.1 Button Behavior Rules

| Action | Result |
|--------|--------|
| **Single Volume UP press** | Normal volume increase — **NOT intercepted** by Neo |
| **Single Volume DOWN press** | Normal volume decrease — **NOT intercepted** by Neo |
| **BOTH buttons pressed together (held 0.5 seconds) while SLEEPING** | Wake up to ACTIVE → Play "wake" sound → Short vibration → Say "Haan, boliye" / "Yes, I'm listening" |
| **BOTH buttons pressed together (held 0.5 seconds) while ACTIVE** | Go to SLEEPING → Play "sleep" sound → Short vibration → Say "Main so raha hoon" / "Going to sleep" |
| **BOTH buttons pressed DURING A PHONE CALL** | Activate listening for **call-related commands only** (end call, speaker on/off, mute/unmute). This prevents the other person's voice from being misinterpreted. |

### 6.2 Why This Matters

For blind users, physical buttons provide a reliable, tactile way to control the app. In noisy environments where voice activation might be difficult, or during phone calls where voice detection is restricted, the volume buttons serve as a **guaranteed** activation method.

---

## 7. Feature 3: Audio Intelligence — 5-Layer Filtering

This is one of the most critical features. The app must **ONLY** process the voice of the real person speaking close to the phone microphone. Everything else must be rejected.

### 7.1 Layer 1: Echo Cancellation

**What it removes:** ALL sound that the phone itself produces:
- YouTube/Music playing from speaker
- Notification sounds
- Call audio from other person (on speaker)
- Neo's own TTS voice
- Alarm and ringtone sounds

**How:** Uses Android's hardware-level **Acoustic Echo Canceler** (AEC) that subtracts the phone's speaker output from the microphone input.

### 7.2 Layer 2: Self-Sound Awareness

The app knows when IT is producing sound:
- When TTS is speaking → **ignore all mic input**
- When notification just arrived → **ignore for 1 second**
- When alarm is ringing → **ignore until stopped**

This prevents the app from hearing its own voice and trying to execute it as a command.

### 7.3 Layer 3: Voice Activity Detection (VAD)

Determines if the sound is actually human speech or just noise:
- Checks **audio energy level**
- Analyzes **frequency pattern** (human voice has specific frequency characteristics: 85Hz–255Hz fundamental)
- Measures **zero-crossing rate** (distinguishes speech from wind, fan, traffic)

**Rejects:** fan noise, traffic, keyboard clicks, music, random environmental sounds

### 7.4 Layer 4: Proximity Detection

Determines if the speaker is CLOSE to the phone (actual user) or FAR away (TV, other room):

| Source | Energy Level | Signal Pattern | Result |
|--------|-------------|----------------|--------|
| Close voice (within 1 meter) | Higher | Clearer | **ACCEPTED** |
| Far voice (TV, other person across room) | Lower | Different acoustic pattern | **REJECTED** |

**Thresholds are personalized** during setup when the user speaks calibration sentences.

### 7.5 Layer 5: Noise Reduction & Focus

When the user IS speaking:
- Reduces volume of any playing media by **75%**
- Subtracts ambient noise pattern from audio
- Sends clean, focused audio to speech recognizer

After command is processed:
- Media volume returns to normal
- Noise reduction continues in background

### 7.6 What Gets Blocked vs Accepted

**BLOCKED:**
- ✗ YouTube/Music from phone speaker
- ✗ Notification sounds
- ✗ App's own TTS voice
- ✗ Other person on phone call (earpiece or speaker)
- ✗ TV/Radio in background
- ✗ People talking far away
- ✗ Traffic, wind, fan, AC noise
- ✗ Ringtone/Alarm sounds

**ACCEPTED:**
- ✓ User's real voice spoken close to microphone

### 7.7 Phone Call Special Handling

**EARPIECE MODE (phone against ear):**
- Other person's voice goes into ear, not into microphone
- Very little leakage. App can still listen with **raised confidence threshold**
- Only **call-related commands** allowed

**SPEAKER MODE (loudspeaker on):**
- Other person's voice comes through loudspeaker and **WILL** be picked up by microphone
- This is the hardest scenario
- **Protection:**
  - Echo cancellation removes speaker output
  - Proximity detection rejects speaker audio pattern
  - Voice recognition **almost disabled** in this mode
  - **Only activated via Bluetooth button or volume button press**
  - Only call commands accepted (hang up, mute, speaker off)

### 7.8 Voice Calibration (First-Time Setup)

During the setup wizard, the app calibrates to the user's voice:

1. User speaks **two calibration sentences** while holding phone normally
2. App records their typical **voice energy level and frequency pattern**
3. App then records **3 seconds of silence** to learn the ambient noise
4. These personal thresholds ensure maximum accuracy for that specific user
5. Thresholds **continuously refine** as the user gives more commands

---

## 8. Feature 4: The Command Brain — 6-Phase Engine + Background Learning

When the user speaks a command, it passes through **up to** 6 local phases of understanding. The system **exits as soon as** it finds a confident match — it does NOT run all 6 phases for every command. Most commands are matched in Phase 2 (less than 1 millisecond).

**CRITICAL RULE:** If NO phase matches the command, the command **FAILS IMMEDIATELY**. The user is told "not understood" and can **immediately say another command**. There is **NO waiting** for any cloud service. The failed command is sent to Gemini **silently in the background** for learning purposes only.

### 8.1 Phase 0: Pre-Processing (< 5ms)

- Check system state (sleeping/active?)
- Detect language (Hindi/English/Hinglish)
- Apply accent corrections ("vatsapp" → "whatsapp")
- Strip wake word "Neo"
- Remove filler words (please, ok, kya, zara)
- Lowercase and normalize

### 8.2 Phase 2: Synonym Dictionary Lookup (< 1ms, catches ~70%)

- Check against **3000+ pre-loaded synonyms** (30-40 per command in Hindi + English)
- Examples:
  - "piche jao" → NAVIGATE_BACK ✓
  - "go home" → NAVIGATE_HOME ✓
  - "wifi chalu karo" → ENABLE_WIFI ✓
- **If found → EXECUTE immediately, skip remaining phases**

### 8.3 Phase 3: Pattern Matching (< 5ms, catches ~15%)

For commands with **variable parts**:
- "open [any app name]" → LAUNCH_APP
- "call [any contact]" → MAKE_CALL
- "type [any text]" → TYPE_TEXT
- "set brightness to [number]%" → SET_BRIGHTNESS
- "[name] ko call karo" → MAKE_CALL
- **If found → EXECUTE, skip remaining phases**

### 8.4 Phase 4: Learned Memory Lookup (< 1ms, catches ~10% initially, grows to 90%+)

- Check commands that were **previously learned by Gemini background learning** or fuzzy matching confirmations
- Example: "roshni zyada karo" → BRIGHTNESS_UP (Gemini learned this mapping last week in background)
- **If found → EXECUTE, skip remaining phases**

### 8.5 Phase 5: Fuzzy Matching (< 20ms, catches ~3%)

Uses **three similarity algorithms together:**
- **Edit distance** (catches typos/STT errors)
- **Prefix matching** (catches partial words)
- **Phonetic matching** (catches words that SOUND the same but spell differently)

**Confidence thresholds:**
- High confidence (>85%) → EXECUTE
- Medium confidence (65-85%) → ASK USER: "Kya aapka matlab scroll down hai?"
  - If yes → **execute + save to memory for future**

### 8.6 Phase 6: Context Resolver (< 5ms, catches ~1%)

Uses the **last 5 actions** as context:
- User just typed "hello" in WhatsApp → User says: "send it" → "send it" after typing = tap Send button
- User searched for "John Smith" → User says: "call him" → "him" refers to John Smith

### 8.7 When ALL Phases Fail — Immediate Fail + Background Learning

If none of the 6 local phases match the command:

**What the USER experiences (INSTANT, no waiting):**
1. Command **fails immediately** — no delay, no "processing" message
2. App tells user: "Samajh nahi aaya. Doosra command boliye." (Hindi) / "Didn't understand. Please say another command." (English)
3. User can **immediately say their next command** — the system is ready to listen again right away
4. The user is **NEVER made to wait** for Gemini or any cloud service

**What happens in the BACKGROUND (invisible to user):**
1. The failed command text is **silently queued** and sent to Gemini AI on a background thread
2. Gemini analyzes the phrase and tries to map it to one of our 86 known command intents
3. If Gemini successfully identifies the intent → the mapping ("user's phrase" → "command intent") is **permanently saved** to local memory database
4. If Gemini cannot identify the intent → the phrase is discarded, nothing is saved
5. **Next time** the user says the same phrase → it is caught by **Phase 4 (Learned Memory)** in less than 1 millisecond and **executes instantly**

**Key behavior:**
- Gemini **NEVER executes** a command directly
- Gemini **NEVER blocks** the user or the app
- Gemini is **ONLY used for learning** — teaching the local system new phrase-to-command mappings
- The user will not know Gemini is working in the background
- The user will only notice that "a command that didn't work yesterday now works today"

**Offline behavior:**
- No internet → background learning is skipped (phrase is queued and sent when internet returns)
- App still tells user: "Samajh nahi aaya. Doosra command boliye."
- All **previously learned** commands from Gemini work **offline forever** (stored locally)

### 8.8 Why This Design is Fast and Non-Blocking

Most commands (70%) are caught by Phase 2 in less than 1 millisecond. The system only goes deeper when needed. Over time, as the background learning fills up the memory, Phase 4 catches more and more phrases that previously failed, and failures become increasingly rare. The user experience **never involves waiting** — commands either work instantly or fail instantly.

---

## 9. Feature 5: Language Mirroring

### 9.1 The Rule

Whatever language the user speaks in, the app responds in that **same language**.

| User Speaks | App Responds | Example |
|-------------|-------------|---------|
| Hindi | Hindi | "Neo, wifi chalu karo" → "WiFi chalu ho gaya" |
| English | English | "Neo, turn on wifi" → "WiFi turned on" |
| Hinglish | Hinglish | "Neo, wifi on karo" → "WiFi on ho gaya" |

### 9.2 How Language is Detected

The app maintains a dictionary of **500+ common Hindi words** written in English script (romanized Hindi). Words like "karo", "kholo", "batao", "jao", "dikhao", etc.

- If sentence contains Hindi words → respond in Hindi
- If all words are English → respond in English
- If both mixed → respond in Hinglish

Every response has **dual versions** (Hindi and English) pre-written and ready to speak instantly.

---

## 10. Feature 6: Massive Synonym Database

### 10.1 Scale

Every command has **30-40 different ways** to say it, in both Hindi and English. This creates approximately **3,000 total phrases** stored in a fast lookup dictionary.

### 10.2 Example: "Go Back" Command

**English versions (18):**
go back, back, go previous, previous screen, navigate back, return, step back, move back, backward, backwards, take me back, previous page, last screen, back screen, undo, exit this, leave this, go to previous

**Hindi versions (22):**
piche jao, piche, pichla screen, wapas jao, wapas, peechhe, peeche jao, pichle page pe jao, back jao, back karo, hatao, hato, peechhe chalo, piche wala, pichla page, wapas chalo, piche le jao, ulta jao, baahar jao, baahar niklo, chhodo ye, ye band karo

### 10.3 Example: "Make a Call" Command

**English:** call, dial, phone, ring, make a call to, connect me to, reach, call up, give a call to

**Hindi:** call karo, phone karo, dial karo, call laga do, phone laga do, baat karo, connect karo, bulao, call maar do, ring karo, baat karni hai, phone milao, number lagao, phone ghuma do, call kar do

This pattern repeats for ALL **86 commands**.

---

## 11. Feature 7: Adaptive Memory & Learning

### 11.1 What the App Learns

| Category | What It Learns | Example |
|----------|---------------|---------|
| **New Phrases** | When Gemini resolves a command, saves "user's phrase" → "command it means". Next time → instant execution without Gemini. | "roshni badha" → BRIGHTNESS_UP |
| **Accent Patterns** | If STT consistently hears "vatsapp", saves correction and auto-applies every time. | "vatsapp" → "whatsapp" |
| **Language Preference** | Tracks which language the user speaks most. After 50 commands, defaults to their preferred language. | 80% Hindi → default Hindi |
| **Command Frequency** | Tracks most-used commands. Checks frequent commands FIRST for faster matching. | "open WhatsApp" checked before "open Calculator" |
| **App Usage** | Tracks which apps opened most. When app name is ambiguous, prefers the most-used one. | "open photos" → Google Photos (if used more than Gallery) |

### 11.2 Growth Over Time

| Time | Learned Phrases | Gemini Usage |
|------|----------------|--------------|
| Day 1 | 0 | Called often |
| Day 3 | ~50 | Called less |
| Week 1 | ~150 | Rarely called |
| Week 2 | ~250 | Almost never called |
| Month 1 | 500+ | Everything is instant |

The app becomes **PERSONALIZED** to each user. Every user's memory database is unique to their speaking style, accent, and vocabulary.

All learning happens in the **BACKGROUND** with zero impact on response time.

---

## 12. Feature 8: Gemini AI — Background Learning Engine

### 12.1 Role in the System

Gemini AI is **NOT** a real-time command processor. It is a **BACKGROUND LEARNING ENGINE** that silently teaches the app new phrase-to-command mappings. The user **never interacts with Gemini** and **never waits for Gemini**.

### 12.2 How It Works — The Learning Loop

```
User says unknown command → ALL 6 local phases fail
        │
        ├──► TO USER (INSTANT): "Samajh nahi aaya. Doosra command boliye."
        │    User immediately speaks next command (no delay)
        │
        └──► TO BACKGROUND (SILENT): Failed phrase queued for Gemini
                │
                ▼
        Gemini receives: "roshni zyada karo"
        Gemini responds: { intent: "BRIGHTNESS_UP", confidence: 0.95 }
                │
                ▼
        App SAVES to local memory: "roshni zyada karo" → BRIGHTNESS_UP
                │
                ▼
        NEXT TIME user says "roshni zyada karo":
        → Phase 4 (Learned Memory) catches it in < 1ms
        → EXECUTES INSTANTLY
        → User thinks: "Oh, it works now!"
```

### 12.3 Pre-Priming (Done once at app startup)

The app sends Gemini a detailed instruction that teaches it about ALL 86 commands, their parameters, and expected user phrases in Hindi/English/Hinglish. This is **cached on Google's side** so every subsequent background call is fast.

### 12.4 Background Learning Rules

| Rule | Detail |
|------|--------|
| **Never blocks the user** | Gemini runs on a separate background thread. User flow is never paused. |
| **Never executes commands** | Gemini only identifies intent. The actual execution only happens when the user says the command AGAIN and Phase 4 catches it. |
| **Saves permanently** | Once Gemini maps a phrase → intent, it is saved to local Room database forever. |
| **Works offline after learning** | Learned mappings are local. No internet needed to use them. |
| **Queues when offline** | If there is no internet when a command fails, the phrase is queued locally. When internet returns, queued phrases are sent to Gemini in batch for learning. |
| **Timeout: 5 seconds** | If Gemini doesn't respond within 5 seconds, the phrase is discarded from the queue. |
| **Deduplication** | If the same phrase fails multiple times, it is only sent to Gemini once. |

### 12.5 Offline Behavior

- No internet → background learning is **queued** (sent later when internet returns)
- User still gets immediate "not understood" response and can continue using the app
- All **previously learned** commands from Gemini work offline **forever** (stored locally)

### 12.6 Model

**Gemini 2.0 Flash** — fastest, cheapest

---

## 13. Feature 9: Universal App Control

### 13.1 Layer 1: Generic UI Controller (Works on 100% of apps)

No configuration needed. For ANY app — Zomato, PhonePe, Paytm, Ola, Uber, Swiggy, Amazon, Flipkart, any banking app, any game, any government app — the user can:

| Command | Action |
|---------|--------|
| "Open [app]" | Fuzzy searches installed apps, launches |
| "Read screen" | Reads essential elements on screen |
| "List clickables" | Numbers every button on screen |
| "Click item 5" | Taps the 5th numbered button |
| "Tap [text]" | Finds text on screen and taps it |
| "Type [text]" | Types into any active input field |
| "Scroll down/up/left/right" | Scrolls the page |
| "Go back" | Returns to previous screen |
| "Long press [text]" | Long presses on element |

This alone allows **complete navigation of ANY app**. No template. No special setup. Just generic UI reading and touching.

### 13.2 Layer 2: Smart Templates (Optional speed boost)

Pre-mapped shortcuts for popular apps like WhatsApp, YouTube, Instagram. Templates provide **FASTER** multi-step automation.

Example: "Send WhatsApp to John saying hello" runs 6 steps automatically using the template.

Templates are stored as **simple configuration files** that can be updated without changing the app's code.

**IMPORTANT:** Templates are a BONUS, not a requirement. Without templates, the app still works perfectly using Layer 1's generic controls.

### 13.3 App Fuzzy Search

When user says "Open [something]", the app searches ALL installed apps using **5 strategies:**

1. **Exact name match**
2. **Partial name match** (app name contains the spoken word)
3. **Fuzzy similarity match** (catches misspellings and accent variations)
4. **Phonetic match** (catches words that sound similar)
5. **Alias match** (user-given nicknames for apps)

The same fuzzy matching is used for contacts when making calls.

---

## 14. Feature 10: Smart Screen Reading

### 14.1 The Problem with Current Screen Readers

Existing screen readers (like TalkBack) read EVERYTHING on screen, including invisible layout containers and decorative elements. This produces useless output like: "FrameLayout, LinearLayout, ActionBar, ImageView, RecyclerView..."

### 14.2 Our Approach: Read Only What Matters

**WHAT WE READ (Essential Information):**
- Text on buttons and clickable items
- Page headings and titles
- Content of input fields and their hints
- Chat messages (sender name + message)
- Error messages and alerts
- Toggle states (on/off)
- Descriptions of meaningful icons

**WHAT WE SKIP (Noise):**
- Layout containers (LinearLayout, FrameLayout...)
- Decorative images without descriptions
- Dividers and spacers
- Duplicate text appearing in parent and child elements
- Empty text nodes
- Elements outside the visible screen area

### 14.3 Example — WhatsApp Chat Screen

**DUMB READING (Current screen readers):**
"FrameLayout, LinearLayout, ActionBar, ImageView, TextView Nitish Bhaiya, TextView last seen today, RecyclerView, LinearLayout, TextView Hello, LinearLayout, TextView Hi how are you, EditText Type a message, ImageButton, ImageButton..."

**SMART READING (Neo):**
"WhatsApp screen. Heading: Nitish Bhaiya. Message: Hello. Message: Hi how are you. Input: Type a message. Send button. 3 more items."

- Maximum **15 most important elements** read
- User can say **"aur batao"** for more details

---

## 15. Feature 11: Multi-Step Autonomous Tasks

The app can execute complex multi-step tasks across different screens within an app, all from a **single voice command**.

### 15.1 Example: Sending a WhatsApp Message

**USER SAYS:** "Neo, Nitish ko WhatsApp pe hello bhejo"

| Step | Action | Wait For |
|------|--------|----------|
| 1 | Open WhatsApp | WhatsApp screen loads |
| 2 | Find and tap the Search icon | Search box appears |
| 3 | Type "Nitish" in search box | Results appear |
| 4 | Find and tap "Nitish" in results (fuzzy: "Nitish Bhaiya" matches) | Chat screen opens |
| 5 | Find message input field, type "hello" | Text appears in field |
| 6 | Find and tap Send button | Verify: input field clears |

**APP SAYS:** "Nitish ko message bhej diya"  
**TOTAL TIME:** ~4-5 seconds  
**USER EFFORT:** One voice command  
**VISUAL EFFORT:** Zero  

### 15.2 Failure Handling

If something fails midway, the app **stops**, reports exactly what succeeded and what failed, and asks what to do next.

Example: "WhatsApp khola aur Nitish search kiya, lekin chat nahi mila. Doosra naam boliyega?"

### 15.3 Smart Waiting Between Steps

Instead of waiting a fixed amount of time (unreliable), the app **watches for specific screen changes**:
- On fast phones → proceeds quickly
- On slow phones → waits patiently
- On slow internet → waits for content to load
- **Never proceeds too early or too late**

---

## 16. Feature 12: Phone Calls & Contacts

### 16.1 Contact Fuzzy Search

When user says a name, the app searches contacts using the same **multi-strategy** approach as app search:
- "Nitish" matches "Nitish Bhaiya"
- "Mom" matches "Mom ❤️"
- "Doctor" matches "Dr. Sharma" (if aliased)

### 16.2 Smart Disambiguation

If the user says "Call John" and there are **multiple Johns:**
- App: "Do John mile. John Smith aur John Doe. Kaun sa?"
- User: "Smith"
- App calls John Smith

### 16.3 Incoming Call Announcer

When the phone rings, the app reads the caller's name:
- "Nitish Bhaiya ka call aa raha hai. Answer boliye ya reject boliye."
- "Unknown number 9876543210 se call aa raha hai."

### 16.4 In-Call Safe Mode

During a phone call, the app enters a **restricted mode:**
- Only accepts call-related commands (hang up, speaker, mute)
- Requires **volume button or Bluetooth button** to activate (prevents other person's voice from triggering commands)
- Returns to normal mode when call ends

---

## 17. Feature 13: Hardware Toggles

Direct control over phone hardware without navigating settings menus. **Response time: under 200 milliseconds for all toggles.**

### 17.1 Available Toggles

| Category | Commands |
|----------|----------|
| **Connectivity** | WiFi on/off, Bluetooth on/off, Hotspot on/off, Location on/off, Airplane mode on/off |
| **Device Control** | Flashlight (torch) on/off, Auto-rotate on/off, Do Not Disturb on/off |
| **Volume** | Volume up/down, Mute phone, Set volume to specific level |
| **Brightness** | Brightness up/down/max/min, Set brightness to specific percentage |

### 17.2 Status Queries

| Query | Response Example |
|-------|------------------|
| "Battery kitni hai?" | "Battery 67% hai, charging" |
| "WiFi on hai?" | "Haan, WiFi on hai, HomeNetwork se connected hai" |
| "Main kahan hoon?" | "Aap MG Road, Bangalore ke paas hain" |

**Every toggle CONFIRMS the new state aloud.**

---

## 18. Feature 14: Media Control & Utilities

### 18.1 Media Control

Works with **ANY media app** (Spotify, YouTube Music, etc.) without opening the app:
- Play / Pause / Resume music
- Next / Previous song
- Play a specific song by name
- "What's playing?" — reads current song title and artist

### 18.2 Camera

- "Take a photo" — silently captures a photo using the **rear camera** without opening any camera app, saves to gallery

### 18.3 Alarms & Timers

- Set alarms for specific times: "7 AM ka alarm lagao"
- Set timers for durations: "10 minute ka timer lagao"
- **Natural time understanding:** "half past 3", "quarter to 5", "aadha ghanta"

### 18.4 Voice Notes

- "Note likho: kal doctor ke paas jaana hai" — saves a text note
- "Notes padho" — reads all saved notes aloud

### 18.5 Time & Date

- "Kitne baje hain?" — speaks current time
- "Aaj kya date hai?" — speaks current date and day

### 18.6 Web Search

- "Google pe search karo [query]" — opens browser with search
- "YouTube pe [query] search karo" — opens YouTube with search, plays first result

---

## 19. Feature 15: Security Vault

### 19.1 Simplified Security — Only 2 Cases

The security code is **ONLY** required for:
1. Unlocking the phone
2. Opening apps that the user has locked

Everything else executes **WITHOUT** any security prompt.

### 19.2 Setup (First-Time, Voice-Guided)

1. User sets a **spoken security code** (example: "Alpha 567")
2. User enters their **phone's PIN** (via accessible keypad)
3. Both are stored with **strong encryption** (EncryptedSharedPreferences, AES-256)

### 19.3 Phone Unlock Flow

```
User: "Neo, phone unlock karo"
App: "Security code boliye"
User: "Alpha 567"
App: Validates → correct → wakes screen → swipes up → enters PIN → phone unlocked
App: "Phone unlock ho gaya"

Wrong code: "Galat code. Dubara boliye."
3 wrong attempts: locked for 2 minutes.
```

### 19.4 App Locking

- "Neo, WhatsApp lock karo" — adds WhatsApp to locked apps list
- Next time: "Neo, WhatsApp kholo" → "Security code boliye" → validates → opens
- Once unlocked in a session, stays unlocked **until the 60-second idle timeout**

---

## 20. Feature 16: UPI & Banking App Safety

### 20.1 What We CAN Do (Safe & Legal)

- ✓ Open any UPI/banking app
- ✓ Read the main screen
- ✓ Navigate (tap buttons, scroll)
- ✓ Enter recipient details (UPI ID, phone number)
- ✓ Enter payment amount
- ✓ Click Pay/Send button
- ✓ Read transaction history and balance
- ✓ Handle security warning popups automatically

### 20.2 What We CANNOT Do (Technically blocked)

- ✗ Enter UPI PIN (screen is protected, randomized keyboard)
- ✗ Bypass fingerprint or face authentication
- ✗ Read protected banking screens

### 20.3 What We SHOULD NOT Do (Our policy)

- ✗ Store any UPI PIN, account number, or balance
- ✗ Log any transaction details
- ✗ Automate complete payment without user confirmation

### 20.4 Safe Payment Flow (Double Confirmation)

```
User: "Neo, Nitish ko 500 rupaye PhonePe se bhejo"

Step 1: FIRST CONFIRMATION (Non-skippable)
App: "Main PhonePe se Nitish ko 500 rupaye bhejne wala hoon.
      Kya yeh sahi hai? Haan ya nahi boliye."
User: "Haan"

Steps 2-5: App opens PhonePe, navigates to Send Money,
           searches for Nitish, enters 500.

Step 6: SECOND CONFIRMATION (Non-skippable)
App: "500 rupaye Nitish ko. Pay button dabau? Haan ya nahi?"
User: "Haan"

Step 7: App taps Pay → UPI PIN screen appears

Step 8: HANDOVER TO USER
App: "Ab UPI PIN screen aa gaya hai. Apna PIN daliye.
      Yeh main nahi kar sakta kyunki yeh aapki security
      ke liye hai."

User enters PIN manually.

Step 9: App detects result
App: "Payment successful! 500 rupaye Nitish ko bhej diye."
```

**Double confirmation protects blind users from:**
- Mishearing amounts ("500" vs "5000")
- Wrong recipients
- Accidental transactions

---

## 21. Feature 17: Blind Navigation System

### 21.1 Complete Flow

```
User: "Neo, mujhe City Hospital jana hai"

Step 1: App gets user's current GPS location

Step 2: Searches for "City Hospital" within 100km radius
        Only shows results within 100 kilometers
        Sorted by distance (closest first)

Step 3: If multiple results found:
        "3 City Hospital mile.
         Pehla: Dwarka, 4 kilometer.
         Doosra: Gurgaon, 22 kilometer.
         Teesra: Noida, 35 kilometer.
         Kaun sa?"
        User: "Pehla"

Step 4: Ask travel mode:
        "Car se jaayein, bike se, ya paidal?"
        User: "Paidal"

Step 5: Launch Google Maps navigation
        "Navigation shuru ho gaya City Hospital,
         Dwarka ke liye. Paidal, 4 kilometer."
```

### 21.2 Why 100km Radius

Prevents confusion with far-away places of the same name. A blind person asking for "City Hospital" wants the nearby one, not one 500km away in another city.

### 21.3 Travel Mode Understanding

| User Says | Mode |
|-----------|------|
| Car / Gaadi / Driving | Driving directions |
| Bike / Scooty / Do pahiya | Two-wheeler directions |
| Walk / Paidal / Chalna | Walking directions |

---

## 22. Feature 18: Raspberry Pi Integration

### 22.1 Purpose

A Raspberry Pi device with a camera and ultrasonic sensor provides real-world environmental awareness for the blind user. The phone communicates with it over **WiFi or Bluetooth**.

### 22.2 Architecture

```
┌───────────────┐                ┌──────────────────┐
│    PHONE      │◄──── WiFi ────►│  RASPBERRY PI    │
│   (Neo App)   │  or Bluetooth  │                  │
│               │                │  Camera Module   │
│  Sends voice  │                │  Ultrasonic      │
│  commands     │                │  Sensor          │
│               │                │                  │
│  Receives     │                │  Processes       │
│  results and  │                │  images and      │
│  speaks them  │                │  distances       │
└───────────────┘                └──────────────────┘
```

### 22.3 Commands

| Command | Action |
|---------|--------|
| "Neo, saamne kya hai?" | Pi camera captures image → describes scene → "Aapke saamne ek darwaza hai, 2 meter door" |
| "Neo, kitni door hai koi cheez?" | Ultrasonic sensor reads distance → "Sabse nazdeeki cheez 45 centimeter door hai" |
| "Neo, yeh kya likha hai?" | Pi camera captures → reads text (OCR) → reads detected text aloud |
| "Neo, monitoring shuru karo" | Pi continuously checks ultrasonic sensor → if obstacle within 50cm → EMERGENCY alert |

### 22.4 Emergency Priority System

| Level | Trigger | Action |
|-------|---------|--------|
| 🔴 **EMERGENCY** | Obstacle <50cm from Raspberry Pi | STOP everything immediately. Cancel all pending tasks. Interrupt any speech. Play alarm sound. Vibrate continuously for 2 seconds. Speak emergency message. Repeat until user acknowledges. |
| 🟡 **HIGH** | Person/object detected in path | Interrupt current speech. Speak message. Resume previous task after. |
| 🟢 **NORMAL** | Scene descriptions, text reading | Queue after current speech. Don't interrupt anything. |

**Emergency examples:**
- "Obstacle 30cm ahead! Stop!"
- "Staircase detected ahead!"

---

## 23. Feature 19: Chat Monitoring & Auto-Readout

### 23.1 Background Notification Reading

When a WhatsApp message arrives (or from any monitored app), the app **automatically reads it aloud:**
- "Nitish se naya message: Kahan ho?"
- "Mom se naya message: Dinner ready hai"

### 23.2 Active Chat Monitoring

When the user is inside a chat screen:
- The app watches for **new messages** appearing on screen
- When the other person sends a message, it's read **automatically**
- Only **NEW** messages are read (duplicates are tracked and skipped)
- Only messages from the **OTHER person** are read (not the user's own messages)

---

## 24. Feature 20: Feedback System

### 24.1 The Rule

**Every action MUST produce feedback.** A blind user must NEVER be left in silence.

### 24.2 Three Types of Feedback

| Type | Purpose | Details |
|------|---------|---------|
| **Voice (TTS)** — Primary | Spoken feedback | Speaks in user's detected language. Speed configurable (blind users prefer 1.5x). Instantly stops if user starts speaking. Queue management for multiple messages. |
| **Sound Effects** — Secondary | Quick audio cues | "Ding" = command recognized. "Success" = action completed. "Error" = something went wrong. "Wake" = system activated. "Security" = security prompt. All sounds under 0.5 seconds. |
| **Vibration** — Tertiary | Haptic feedback | Short buzz = acknowledged. Double buzz = confirmation needed. Long buzz = error occurred. Triple buzz = security alert. Continuous = emergency from Raspberry Pi. |

### 24.3 Example Feedback Sequences

| Action | Sequence |
|--------|----------|
| "Open WhatsApp" | Ding → buzz → "WhatsApp khol rahe hain" → [opens] → success sound → "WhatsApp khul gaya" |
| "Turn on WiFi" | Ding → "WiFi chalu ho gaya" → success sound |
| Failed command | Error sound → long buzz → "Screen par yeh nahi mila" |

---

## 25. Complete Command List (86 Commands)

### Total: 86 command patterns, approximately 3,000 synonyms

| Category | Count | Commands |
|----------|-------|----------|
| **Navigation** | 12 | go home, go back, recent apps, open notifications, open quick settings, scroll down/up, swipe left/right, scroll to top/bottom, lock screen |
| **App Control** | 6 | open/launch app, close app, list apps, switch to app, clear notifications, lock/unlock app |
| **Screen Interaction** | 8 | read screen, list clickables, click item N, tap text, long press text, type text, clear text, focus next/previous |
| **Telephony** | 10 | call name, dial number, answer/end/reject call, speaker on/off, mute/unmute, read SMS, send SMS, redial |
| **Hardware Toggles** | 16 | WiFi, Bluetooth, hotspot, location, flashlight, auto-rotate, DND, airplane mode, volume up/down/mute, brightness up/down/max/min/percentage, battery status, WiFi status, location status |
| **Media** | 8 | play/pause music, next/previous song, play specific song, what's playing, next/previous reel |
| **Utilities** | 10 | tell time, tell date, set alarm, set timer, cancel alarm, take photo, search Google, search YouTube, take note, read notes |
| **Security** | 5 | unlock phone, lock phone, change security code, lock app, emergency call |
| **Autonomous Tasks** | 6 | send WhatsApp message, play YouTube video, read last chat, like post, share with contact |
| **Navigation/Maps** | 3 | take me to place, navigate to place, where am I |
| **Raspberry Pi** | 5 | what's in front, how far is object, read text, start/stop monitoring |
| **Meta** | 5 | help, stop/cancel, repeat, speak slower/faster, settings |

---

## 26. Offline vs Online Behavior

### Always Works (Online or Offline)

- ✓ All navigation commands (home, back, scroll, etc.)
- ✓ App launching
- ✓ Screen reading and tapping
- ✓ Phone calls and SMS
- ✓ All hardware toggles (WiFi, BT, flash, etc.)
- ✓ Media control (play, pause, next)
- ✓ Alarms and timers
- ✓ Voice notes
- ✓ Camera (take photo)
- ✓ Security (unlock, lock)
- ✓ All previously learned commands from Gemini

### Needs Internet

- Gemini AI fallback (for unknown commands)
- Google Maps navigation
- YouTube/Google search
- Hindi-to-English translation (for new phrases)
- Raspberry Pi over WiFi (Bluetooth works offline)
- Online speech recognition (offline model available)

The app **automatically detects connectivity** and adjusts. No user action needed. If internet drops mid-use, the app seamlessly switches to offline mode and tells the user **only if a specific feature needs internet**.

---

## 27. Accuracy Strategy

### Three Layers of Accuracy

| Layer | What | Expected Accuracy |
|-------|------|-------------------|
| **Layer 1: Speech-to-Text** | Uses Android's built-in speech recognizer (Google's engine). Provides up to 5 alternative transcriptions. If first doesn't match, checks alternatives. | ~95% English, ~90% Hindi |
| **Layer 2: Intent Recognition** | 3000+ synonym dictionary + triple matching algorithm (edit distance + prefix + phonetic) + confirmation for uncertain matches + adaptive learning from corrections + multiple STT alternatives checked. | >97% after 1 week of learning |
| **Layer 3: Action Execution** | Multiple strategies for finding screen elements (text → description → class → coordinates). Verification after actions (did screen change?). Retry logic (3 different tap methods before failing). App-specific templates. | >95% |

### Combined Accuracy

| Scenario | Accuracy |
|----------|----------|
| First attempt | ~87% end-to-end |
| With confirmation/retry | ~95% task completion |
| After 1 week of learning | ~97% with retries |

---

## 28. Latency Targets

| Phase | % of Commands | Total Latency | Feel |
|-------|--------------|---------------|------|
| Phase 2 match | 70% | ~57ms | INSTANT |
| Phase 3 match | 15% | ~120ms | INSTANT |
| Phase 4 match | 10% (growing) | ~110ms | INSTANT |
| Phase 5 match | 3% | ~240ms | VERY FAST |
| No match (all phases fail) | ~1-5% (decreasing over time) | < 30ms | INSTANT FAIL — user told "not understood", Gemini learns silently in background |

**TARGET:** 100% of commands either succeed or fail within 300ms. No command ever makes the user wait.

---

## 29. Error Handling Philosophy

Every possible failure has a defined **recovery path with spoken feedback:**

| Error | Recovery |
|-------|----------|
| Speech recognizer crashes | Auto-restart within 1 second, announce "restarting" |
| Accessibility not enabled | Guide user to settings via TTS |
| App not installed | Announce clearly, suggest alternatives |
| Screen element not found | Scroll and retry, then suggest "list clickables" |
| Multi-step task fails midway | Report what succeeded, ask what to do next |
| No internet when needed | Fall back to local-only, explain limitation |
| Permission denied | Explain why needed in plain language, open settings |
| Service killed by OS | Auto-restart via foreground service |
| App crash | Auto-restart within 1 second, announce "restarted" |

---

## 30. App Permissions

### 30.1 Critical Permissions (Required at Setup)

| Permission | Why |
|------------|-----|
| Accessibility Service | Read screen, tap buttons, inject gestures |
| Microphone | Listen for voice commands |
| Contacts | Find contact names for calls |
| Phone | Make and manage calls |
| Foreground Service | Stay alive in background |

### 30.2 Feature-Specific Permissions (Requested when first used)

| Permission | Feature |
|------------|---------|
| Camera | Silent photo capture |
| Settings Write | Brightness and toggle control |
| Notification Access | Chat auto-readout |
| SMS Read/Send | Message reading and sending |
| Location | Navigation and "Where am I" |
| Bluetooth | Button activation, Raspberry Pi |
| Battery Optimization Exempt | Prevent OS from killing service |

Permissions are requested **progressively** — critical ones during setup, others when the feature is first used, always with a **spoken explanation** of why.

---

## 31. Technology Stack

| Component | Choice |
|-----------|--------|
| Language | Kotlin (100%) |
| Minimum Android | 8.0 (API 26) — covers 95% of devices |
| Architecture | MVVM + Clean Architecture |
| Concurrency | Kotlin Coroutines (for background work) |
| Database | Room (SQLite wrapper for local storage) |
| Security Storage | EncryptedSharedPreferences (AES-256) |
| Network | Retrofit (for Gemini API) |
| WebSocket | OkHttp (for Raspberry Pi communication) |
| AI Model | Gemini 2.0 Flash (cloud only, not on device) |
| APK Size Target | Under 15 MB |

---

## 32. Development Timeline — 14 Weeks

### Phase 1: Core Engine (Weeks 1-3)

- Project setup and architecture
- Neo wake word system (all 5 modes)
- Volume button activation
- 5-layer audio filtering
- Voice calibration setup
- Speech recognizer (online + offline)
- TTS with language mirroring
- Synonym database (3000+ entries)
- Phase 2 and 3 matching
- Accessibility Service
- Navigation commands (home, back, scroll)
- App launching with fuzzy search
- Sound effects and haptic feedback

**DELIVERABLE:** Basic voice navigation in Hindi + English

### Phase 2: Full Features (Weeks 4-6)

- Smart screen reading
- Fuzzy tapping and clickables listing
- Gesture injection (all directions)
- Contact matching and telephony
- SMS reading and sending
- In-call safe mode
- Incoming call announcer
- All 16 hardware toggles
- Media control
- Utilities (time, alarm, camera, notes)
- Security vault
- Chain commands and context stack

**DELIVERABLE:** Feature-complete voice phone control

### Phase 3: Intelligence (Weeks 7-9)

- Gemini AI integration with pre-priming
- Adaptive learning engine
- Accent correction system
- Learned commands memory (Phase 4)
- Fuzzy matching (Phase 5)
- Context resolver (Phase 6)
- Autonomous task engine
- App templates (WhatsApp, YouTube, Instagram)
- UPI safety guard with double confirmation
- Chat monitoring and auto-readout

**DELIVERABLE:** Self-learning intelligent assistant

### Phase 4: Navigation + Raspberry Pi (Weeks 10-12)

- Blind navigation (Maps, 100km radius)
- Travel mode selection
- Raspberry Pi communication (WiFi + Bluetooth)
- Camera and ultrasonic commands
- Emergency priority system
- Comprehensive error handling
- Service persistence and crash recovery
- Device-specific handling

**DELIVERABLE:** Complete ecosystem with Raspberry Pi

### Phase 5: Polish & Testing (Weeks 13-14)

- 300+ automated tests
- Blind user testing (5-10 real users)
- Device compatibility testing
- 24-hour stability testing
- Performance optimization
- Final bug fixes

**DELIVERABLE:** Production-ready application

**TOTAL: 14 WEEKS (3.5 MONTHS)**

---

## 33. Testing Plan

### 33.1 Automated Tests (300+)

- String matching algorithms (correct similarity scores)
- Intent classification (every command maps correctly)
- Language detection (Hindi/English/Hinglish classified right)
- Wake word detection (all 5 modes, no false positives)
- Contact matching (fuzzy search finds correct contacts)
- Time parsing (all natural time formats understood)

### 33.2 Blind User Testing

Recruit 5-10 blind or visually impaired testers to perform real-world tasks:
- Complete the setup wizard without sighted help
- Make phone calls to specific contacts
- Send WhatsApp messages
- Navigate unfamiliar apps (like Zomato or PhonePe)
- Control hardware toggles
- Use the app for 2+ hours continuously
- Attempt a UPI payment (up to PIN entry)
- Navigate to a nearby location

### 33.3 Target Metrics

| Metric | Target |
|--------|--------|
| Task completion rate | > 95% |
| Average attempts per task | < 1.5 |
| Command recognition accuracy | > 92% |
| User satisfaction | > 4 out of 5 |
| Critical failures | Zero |

---

## 34. Device Compatibility

### 34.1 Minimum Requirements

- Android 8.0 or higher
- 1 GB RAM minimum (2 GB recommended)
- Built-in microphone and speaker
- 50 MB free storage
- Google Play Services installed

### 34.2 Manufacturer-Specific Handling

During setup, the app detects the phone manufacturer and provides specific instructions:

| Manufacturer | Special Handling |
|-------------|-----------------|
| **Xiaomi (MIUI)** | Guide user to enable autostart permission and disable battery saver for the app |
| **Samsung (One UI)** | Guide user to exclude app from sleeping apps |
| **OnePlus** | Guide user through battery optimization settings |
| **All** | Request battery optimization exemption |

---

## 35. Data Flow — Complete Example

### Scenario: User says "Neo, Nitish ko WhatsApp pe hello bhejo"

| Time | Event |
|------|-------|
| +0ms | User starts speaking |
| +100ms | Voice Activity Detection detects human speech. Proximity check confirms close voice. |
| +200ms | Audio Focus requested (other media ducked). SpeechRecognizer starts processing. |
| +1800ms | User stops speaking. Final text: "neo nitish ko whatsapp pe hello bhejo" |
| +1801ms | **PHASE 0:** State check. System is SLEEPING. "neo" detected → wake up to ACTIVE. Strip "neo" → "nitish ko whatsapp pe hello bhejo" |
| +1803ms | **PHASE 0.5:** Language detection. "ko", "pe", "bhejo" → HINDI detected. Response language set to Hindi. |
| +1805ms | **PHASE 0.7:** Accent correction. No corrections needed. |
| +1808ms | **PHASE 1:** Preprocessing. Remove fillers → "nitish ko whatsapp pe hello bhejo" |
| +1809ms | **PHASE 2:** Synonym lookup → No exact match |
| +1814ms | **PHASE 3:** Regex pattern matching. Pattern: "[name] ko whatsapp pe [message] bhejo" → MATCH! Intent: SEND_WHATSAPP_MESSAGE. Contact: "nitish", Message: "hello". Confidence: 0.95 |
| +1815ms | **SECURITY CHECK:** Is WhatsApp in locked_apps? → No → Pass through |
| +1816ms | Sound effect: "ding" + short vibration |
| +1820ms | TTS (Hindi): "Nitish ko WhatsApp pe hello bhej raha hoon" |
| +1900ms | **AUTONOMOUS TASK ENGINE starts:** Step 1: Launch WhatsApp → wait for screen |
| +2500ms | Step 2: Tap search → wait for input field |
| +2800ms | Step 3: Type "Nitish" → wait for results |
| +3400ms | Step 4: Tap "Nitish Bhaiya" → wait for chat |
| +3900ms | Step 5: Tap message field → type "hello" |
| +4100ms | Step 6: Tap Send → verify field cleared |
| +4400ms | Sound effect: "success". TTS (Hindi): "Nitish ko message bhej diya" |
| +4410ms | **BACKGROUND (zero latency impact):** Update command frequency for SEND_WHATSAPP. Update language preference (Hindi +1). Update context stack. Reset 60-second idle timer. |

**TOTAL:** ~4.4 seconds  
**USER EFFORT:** One voice command  
**VISUAL EFFORT:** Zero  

---

## Summary

| Aspect | Detail |
|--------|--------|
| 📱 Phone Control | Full control of ANY app, any action |
| 🗣️ Interface | Voice-only (zero visual dependency) |
| 🧠 Command Understanding | 6-phase local engine + background learning |
| 🌐 Languages | Hindi + English + Hinglish |
| 🔄 Language Mirroring | Responds in user's language |
| 📚 Synonym Dictionary | 3000+ entries |
| 🤖 Gemini AI | Background learning engine only (never blocks user, never executes commands) |
| 🧩 Adaptive Memory | Gets smarter with every use |
| 🔇 Audio Filtering | 5-layer real-voice-only system |
| 🔒 Security | Voice code (only for unlock + locked apps) |
| 💰 UPI Safety | Double confirmation, no PIN storage |
| 🗺️ Navigation | 100km radius, travel mode choice |
| 🤖 Raspberry Pi | Camera + ultrasonic sensor integration |
| 🆘 Emergency System | Priority interrupts from Pi |
| 📊 Screen Reading | Smart — essential info only |
| ⚡ Latency | <300ms for 95% of commands |
| 📴 Offline | Core features work fully offline |
| 🔘 Volume Buttons | Physical alternative activation |
| 💬 Chat Readout | Auto-reads new messages |
| 🎵 Media Control | Without opening apps |
| 📷 Camera | Silent photo capture |
| 📝 Notes | Voice notes |
| ⏰ Alarms | Natural language timers |
| 🔦 Toggles | 16+ hardware controls |

**Development:** 14 weeks (3.5 months)  
**APK Size:** Under 15 MB  
**Min Android:** 8.0  
**AI Models on Device:** None (Gemini cloud used ONLY for background learning, never for real-time execution)  

> **Everything through VOICE. Zero visual dependency. Built for blind people. By design.**

---

*Neo — Because independence shouldn't require sight.*
