# NOUS v1.10.109 — Build 155

## Summary of Changes
- **Keyboard IME Lift Fix (`MainActivity.kt`):**
  - Switched `Scaffold` `contentWindowInsets` to `WindowInsets.systemBars` and added `.imePadding()` on the root content `Column` so the chat composer box lifts cleanly above the soft keyboard when opened instead of being covered.
  - Auto-hides the bottom `NavigationBar` while `WindowInsets.ime` is open so the composer sits flush above the keyboard with maximum chat viewport space.
  - Auto-scrolls `chatListState` to the newest message when the keyboard opens.
- **Slash-Command Autocomplete Bar (`MainActivity.kt`):**
  - Typing `/` in the chat box now surfaces an interactive horizontal chip bar of matching enabled Skill Packs (`/research`, `/brief`, `/audit`, `/android-fix`, `/docs`, `/clip`, and custom packs) for 1-tap insertion.
- **Skill Pack Preset Installer & JSON Export UI (`MainActivity.kt`):**
  - Added `+ Install Presets` (`/research`, `/brief`, `/audit`) and `Export JSON` (clipboard backup) buttons directly inside the Skill Packs dialog.
- **Trigger Rule Enable/Pause Toggle (`MainActivity.kt`):**
  - Added an inline `Switch` per saved trigger rule in **Triggers & Inbox Watcher** wired to `NousTriggerEngine.toggleRuleEnabled(...)`.
- **Version Bump:** Incremented `versionCode = 155` and `versionName = "1.10.109"`.
