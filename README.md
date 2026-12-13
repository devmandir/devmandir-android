# देव मंदिर — Android ऐप (13 दिसंबर 2026)

Kotlin + Jetpack Compose नेटिव ऐप। पंचांग पूरी तरह ऑफ़लाइन चलता है: हमारे इंजन से पहले से बना डेटा
(34 शहर × 2026–2030) APK के अंदर है, और साप्ताहिक ऑटो-अपडेट उसे नया कर सकता है।

## APK कैसे बनाएँ
इस क्लाउड मशीन से Google का Android SDK/Maven सर्वर (dl.google.com) नहीं खुलता, इसलिए APK यहाँ नहीं बना।
प्रोजेक्ट पूरा तैयार है; इनमें से कोई एक रास्ता:

1. **Android Studio (कंप्यूटर पर):** यह फ़ोल्डर खोलें → Sync → फ़ोन जोड़कर Run ▶।
   या टर्मिनल में `./gradlew :app:assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`।
2. **GitHub (बिना Android Studio):** इस फ़ोल्डर को एक private GitHub repo में डालें।
   `.github/workflows/build-apk.yml` अपने-आप टेस्ट चलाकर APK बनाता है; Actions → Build APK → Artifacts में मिलेगा।
3. **अपना VPS:** JDK 17 + Android command-line tools (platform 35) लगाकर वही `./gradlew :app:assembleDebug`।

ज़रूरी: JDK 17+, Android SDK platform 35। Gradle wrapper 8.11.1, AGP 8.7.3, Kotlin 2.1.20, Compose BOM 2024.12.01।

## मॉड्यूल
| फ़ोल्डर | क्या है |
|---|---|
| `app/` | ऐप: `ui/` (सभी स्क्रीनें, Compose), `android/` (MainActivity, Application, GPS, सेटिंग्स-स्टोर, चित्र), `assets/panchang/` (डेटा + manifest.json), `assets/ui/` (प्रोटोटाइप के चित्र), `res/font/` (Noto Sans Devanagari, OFL) |
| `panchang-data/` | डेटा-परत (सादा Kotlin): फ़ाइलें पढ़ना, शहर/राज्य, दिन का पंचांग, व्रत-त्योहार, आगामी 30 दिन। टेस्ट: `sh panchang-data/run_tests.sh` |
| `updater-core/`, `updater-android/` | डेटा का साप्ताहिक ऑटो-अपडेट (kundli-engine/update_system/android से कॉपी) |
| `ui-preview/` | डेस्कटॉप पर वही स्क्रीनें बनाकर तस्वीरें लेने का औज़ार (`sh ui-preview/render.sh` → `screenshots/`) |

## बदलने लायक सेटिंग (`app/build.gradle.kts`)
- `applicationId = "com.devmandir.app"` — अभी अस्थायी नाम; Play Store से पहले तय करें।
- `PANCHANG_DATA_URL` — डेटा-सर्वर का पता। अभी `https://data.example.com/panchang/` (placeholder): तब कोई अपडेट-जाँच नहीं चलती, ऐप अपना डेटा ही पढ़ता है।
- `PANCHANG_DATA_KEY` — manifest पर हस्ताक्षर की public key (`publish.py keygen`); खाली = बिना हस्ताक्षर।
- release बिल्ड के लिए अपना keystore (signingConfig) जोड़ें।

## नियम जो कोड में रखे गए
- पंचांग का हर मान डेटा-फ़ाइलों से आता है; UI कोई ज्योतिषीय गणना नहीं करता।
- "आज" और "अभी" भारत के समय (IST) में, क्योंकि डेटा IST का है।
- रंग सिर्फ़ `ui/theme/Tokens.kt` (प्रोटोटाइप के tokens_computed_light_dark.json) से; अक्षर-आकार 12/14/16/18/20/24 × ज़ूम (A/A+/A++)।
- डेटा न मिले तो ऐप रुकता नहीं, "डेटा लोड नहीं हो सका" कार्ड दिखाता है।

## अभी बाकी
- यह बिल्ड यहाँ compile नहीं हुआ (Google सर्वर बंद)। UI का कोड डेस्कटॉप Compose पर compile होकर चित्र बने; Android वाला हिस्सा (MainActivity आदि) पहली बार Android Studio/GitHub पर compile होगा।
- AI चैट, मंदिर, स्टेटस, कुंडली, वॉलेट: backend के बाद। अभी "जल्द आ रहा है"।
- दोघटी मुहूर्त, चंद्रबल/ताराबल: डेटा में नहीं, इसलिए "जल्द"।
- English: strings एक जगह (`ui/Strings.kt`) हैं; अनुवाद बाद में।
- Swiss Ephemeris लाइसेंस (AGPL या paid) — लाइव होने से पहले मालिक का फ़ैसला।
