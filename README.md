# Twahirah Islamic Center (Android)

Native Kotlin and Jetpack Compose student learning portal rewritten from the original React/Express web app (`Emicheal169/twahirah-app`).

## Features Ported
- **Authentication & First-Time Setup**: Student sign-in, self-registration (with automatic enrollment in the open-access Seerah course), optional `ADMIN_PASSCODE` login via `.env` / `BuildConfig`, and one-time administrator claim flow.
- **Public & Portal Course Catalog**: Searchable catalog across Quran & Tajweed, Arabic Language, Fiqh & Aqeedah, and Seerah & History with category filtering, tuition display in UGX, enrollment, preview access, and payment links.
- **Dashboard & Center Announcements**: Personalized greeting banner, quick action tiles, course progress cards, and announcements with staff publishing.
- **Classroom**: Course syllabus with lock/unlock enforcement (Module 1 preview for unpaid courses), RTL Arabic excerpts with bundled Amiri font, transliteration, English translation, lesson overview, numbered key takeaways, completion toggling, previous/next navigation, and streaming audio playback with speed controls (0.75x–1.5x).
- **Attendance**: Student summary metrics and session log; teacher/admin roster selection and session attendance marking.
- **Mobile Money & Receipts**: MTN MoMo / Airtel Money reference submission, history tracking, official receipt dialog with native Android printing (`PrintManager`) and sharing.
- **Teacher Feedback**: Student inquiry submission, threaded teacher replies, and staff inquiry review.
- **Staff Studio**: Admin Mobile Money verification queue (approve/reject with automatic receipt generation and enrollment activation), teacher/admin Add Lesson form, and admin Accounts directory and user creation.

## Local Persistence & Limitations
- Data is persisted atomically on-device as JSON in app internal storage (`twahirah_store.json`) with salted PBKDF2 password hashing rather than a remote Node/Express server.
- Video lessons open external `https://` media links via Android intent rather than an embedded HTML `<video>` player.
- Mobile Money verification is manual by an administrator, matching the original app workflow (no automated payment gateway).
- Optional `ADMIN_PASSCODE` is read from `.env` at build time into `BuildConfig.ADMIN_PASSCODE` (never hardcoded).
