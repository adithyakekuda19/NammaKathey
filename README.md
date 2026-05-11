# Namma Kathey — National Pride

> An interactive history app for children featuring local heroes from all 31 districts of Karnataka.
> *MindMatrix VTU Internship · Project Title 05 (Regional Hero Storybook)*

---

## ✨ What this app does

When Indian kids look up to heroes, the names that come to mind are almost always national or international. But every district has its own hero — a freedom fighter, a poet, a saint, an engineer, a queen — whose story is just as inspiring. **Namma Kathey** ("Our Story") brings these regional heroes to life for children, one swipe at a time.

The app covers **all 31 districts of Karnataka** with stories told in simple, child-friendly language in **both English and Kannada**.

### Features (all 5 from the spec)

| # | Feature | What it does |
|---|---|---|
| 1 | **District map + storybook** | Tap any district to read a swipeable, illustrated story about its hero |
| 2 | **Hero quiz with badges** | Answer 3 questions on each hero to earn a 🏅 Heritage Badge for that district |
| 3 | **Text-to-speech narration** | Tap the play button on any story page; it reads aloud in the chosen language |
| 4 | **Kannada / English toggle** | One tap in the toolbar flips the entire app — UI labels, story text, quiz, badge captions |
| 5 | **Statue finder** | Lists statues and memorials of all 31 heroes, sorts by distance from your location, opens directions in Google Maps |

---

## 🛠 Tech stack

- **Language:** Kotlin
- **Min SDK:** 24 (Android 7.0) · **Target SDK:** 34 (Android 14)
- **Architecture:** Single-Activity + Fragments, MVVM (`AndroidViewModel` shared via `activityViewModels()`)
- **Navigation:** AndroidX Navigation Component
- **Storybook:** ViewPager2 with swipeable pages, paginated at sentence boundaries
- **TTS:** Android's built-in `TextToSpeech` (no API keys, no internet needed)
- **Persistence:** AndroidX DataStore Preferences (badges + language flag)
- **JSON:** Moshi with KSP code-gen
- **Build:** Gradle 8.2, AGP 8.2.2

---

## 🚀 How to open and run

### 1. Open in Android Studio

1. Open **Android Studio Hedgehog (2023.1.1) or later**.
2. `File` → `Open` → select the `NammaKathey` folder.
3. Studio will say "Gradle wrapper not found" — that's expected. Click **Use Gradle wrapper** when prompted, OR run from Terminal inside Studio:
   ```
   gradle wrapper --gradle-version 8.2
   ```
   This generates `gradle/wrapper/gradle-wrapper.jar` (a binary file that can't be committed as text).
4. Studio will then sync. Wait for it to finish downloading dependencies (first time: ~3-5 minutes).

### 2. Run on a device or emulator

- **Emulator:** Create an AVD with API 24+ (Pixel 6 with API 34 recommended).
- **Physical device:** Enable USB Debugging in Developer Options.
- Click the green ▶ Run button.

### 3. Try it out

1. App opens to the **District Map** with cards for all 31 districts.
2. Tap, say, **Belagavi** → read the story of Sangolli Rayanna.
3. Swipe through the pages → tap the ▶ button to hear it read aloud.
4. On the last page, tap **Take the Quiz** → answer 3 questions → earn a Heritage Badge if you get 2 or more right.
5. Use the language toggle in the toolbar (top-right) to flip everything to **ಕನ್ನಡ**.
6. Tap **Profile** at the bottom to see all badges you've earned.
7. Tap **Statues** at the bottom → tap **Use My Location** → see distances and open directions in Google Maps.

---

## 📁 Project structure

```
NammaKathey/
├── app/
│   ├── build.gradle.kts                       # App dependencies
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── assets/
│   │   │   └── heroes.json                    # ⭐ All 31 districts + heroes (EN + KN)
│   │   ├── java/com/mindmatrix/nammakathey/
│   │   │   ├── data/
│   │   │   │   ├── HeroRepository.kt          # Loads heroes.json, paginates stories
│   │   │   │   ├── UserPrefs.kt               # DataStore for language & badges
│   │   │   │   └── QuizGenerator.kt           # Builds 3-question quiz per hero
│   │   │   ├── model/
│   │   │   │   └── Models.kt                  # District, Hero, StoryPage data classes
│   │   │   ├── viewmodel/
│   │   │   │   └── MainViewModel.kt           # App-wide state (lang, badges, districts)
│   │   │   └── ui/
│   │   │       ├── MainActivity.kt            # Hosts toolbar + nav + bottom-nav
│   │   │       ├── map/                       # District grid
│   │   │       ├── storybook/                 # Swipeable story + TTS
│   │   │       ├── quiz/                      # 3-question quiz
│   │   │       ├── profile/                   # Earned badges
│   │   │       └── statue/                    # Statue finder + maps
│   │   └── res/
│   │       ├── layout/                        # All screen + item layouts
│   │       ├── values/strings.xml             # English strings
│   │       ├── values-kn/strings.xml          # Kannada strings (system-locale fallback)
│   │       ├── colors.xml, themes.xml
│   │       ├── drawable/                      # Vector icons + shape backgrounds
│   │       ├── navigation/nav_graph.xml
│   │       └── menu/bottom_nav_menu.xml
│   └── proguard-rules.pro
├── build.gradle.kts                           # Root build file
├── settings.gradle.kts
├── gradle.properties
└── gradle/wrapper/gradle-wrapper.properties
```

---

## 📝 Adding more content

All hero content lives in **one file**: `app/src/main/assets/heroes.json`. To add a new story or improve an existing one, just edit that file. Every district entry has the same shape:

```json
{
  "id": "districtkey",
  "name_en": "...",
  "name_kn": "...",
  "lat": 12.34,
  "lng": 75.67,
  "hero": {
    "name_en": "...",
    "name_kn": "...",
    "era": "...",
    "title_en": "...",
    "title_kn": "...",
    "story_en": "Long story in English...",
    "story_kn": "ಕನ್ನಡ ಕಥೆ...",
    "statue_name_en": "...",
    "statue_name_kn": "...",
    "statue_lat": 12.34,
    "statue_lng": 75.67
  }
}
```

The story is automatically split into swipe-able pages (~450 chars each, breaking at sentence boundaries). Quiz questions are generated automatically from this data — no need to write them.

---

## 🔊 Notes on TTS

- The Kannada Text-to-Speech voice is provided by your Android device. Most modern phones have it preinstalled.
- If Kannada voice data is missing, the app falls back to English so the demo still works.
- Users can install Kannada TTS manually: **Settings → System → Languages & input → Text-to-speech output → Install voice data → Kannada**.

---

## 📍 Notes on Statue Finder

- Uses Android's built-in `LocationManager` (no Google Maps API key required for basic functionality).
- Requests location permission at runtime when the user taps **Use My Location**.
- Tapping **Open in Maps** uses a `geo:` intent — works with any installed map app (Google Maps, OsmAnd, etc.). Falls back to a web URL if no map app is installed.
- Without permission, it still shows the list — just without distance sorting.

---

## 🎓 Built for

**MindMatrix VTU Internship Program — Project Title 05** ("Regional Hero Storybook")

Demonstrates:
- ✅ Local pride and character building through storytelling (project goal)
- ✅ All 5 success criteria from the spec
- ✅ Modern Android best practices (MVVM, Navigation, DataStore, ViewPager2)
- ✅ Bilingual content (Kannada + English)
- ✅ Works fully offline after install (data ships in `assets/`)

---

## 📜 License

Educational/internship project. Hero stories and historical content are based on widely-known public-domain history and folklore.
