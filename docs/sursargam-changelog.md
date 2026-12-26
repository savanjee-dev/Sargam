# SurSargam — Build #{{BUILD_NUMBER}}

## Update and release reliability

1. The in-app updater now accepts only valid, published SurSargam Stable releases, preventing unrelated legacy releases from being offered as updates.
2. The updater refreshes its release cache so outdated release information cannot continue to appear after the update.
3. Nightly and prerelease builds are hidden from the normal user update experience. The app no longer offers Nightly as a regular update channel or uses a Nightly APK as a fallback.
4. Previous Nightly update preferences and cached Nightly information are cleared during the updater migration, keeping the Stable update experience consistent.

## About page and visual improvements

5. The SurSargam About tile now follows the original clean design structure, including its rounded surface, subtle repeated-logo background pattern, original spacing and theme-based colour treatment.
6. The tile keeps SurSargam's own app name, logo, version details and build information. No Metrolist branding is introduced.
7. The custom animated corner decorations and the additional tagline have been removed to keep the tile closer to the original, simpler design.
8. The About tile now follows the active system or app theme. Its surfaces, logo treatment, text and badges adapt to light and dark mode and update immediately when the theme changes, without requiring an app restart.

## Compatibility

9. Existing playback, library, settings and other app functionality remain unchanged by these updater and About-page improvements.
