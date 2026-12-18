# ApexStudy v8.0 (Offline Pro Edition) — by Ka17aan Apps

Developed by **Kaishan Khan** (Instagram: [@ka17aan](https://www.instagram.com/ka17aan))

## What's New in v8.0 (100% Offline SaaS Pro):
- **Strict Mode 4-Digit PIN Lock (`SecurityUtils.kt`)**: Salted **SHA-256** offline PIN hashing required to unlock/pause Strict Mode sessions.
- **Verified Local Backup & Restore (`BackupManager.kt`)**: One-tap full JSON export & restore via Android Storage Access Framework with **SHA-256 checksum integrity verification**.
- **Board Exam Countdown & Smart Study Pace**: Set your target CBSE/BSEB exam date to automatically see **days remaining** and **recommended chapters/day pace** on both Focus and Syllabus screens.
- **SM-2 Spaced Repetition Flashcards**: Real SM-2 scheduling algorithm (`Again`, `Hard`, `Good`, `Master`) with **Due Today** queue and dynamic next-review intervals.
- **Exact Video Resume & Mini Quick Notes Drawer**: Remembers exact last playback second (`start=` resume) and lets you jot timestamped notes inline while watching without interrupting playback.
- **Haptic & Chime Feedback (`FeedbackHelper.kt`)**: Subtle native vibration & completion chimes with an on/off toggle in Focus Cockpit.
- **Dark Mode System Bars (`values-night/themes.xml`)**: Matches the Obsidian Studio palette seamlessly.
- **YouTube Error 152 Fix & Cached Video Thumbnails**: Clean WebView User-Agent, `youtube-nocookie.com/embed/` iframe, direct in-app fallback button, and `LruCache`-backed video banners.
- **In-App PDF Viewer (`InAppPdfViewer.kt`)**: Opens generated Board Practice Papers (with Answer Keys) directly inside the app via `PdfRenderer`.
