# SurSargam release announcements

The app checks this file independently of the upstream Metrolist APK updater:

`sursargam-announcement.json` on the repository's default branch.

## Publish an announcement

Edit the JSON file on the default branch and set:

- `enabled`: `true` to publish, `false` to turn the announcement off.
- `id`: a new unique ID for every public announcement. Dismissal is remembered per ID on each device.
- `title` and `message`: the popup heading and release summary.
- `artworkUrl`: optional publicly accessible HTTPS image URL, or `null`.
- `releaseUrl`: optional HTTPS release page or download page.
- `actionLabel`: optional primary button text.
- `critical`: optional flag that highlights an important announcement.

Users see each announcement once. **Maybe Later** dismisses that announcement on that device; a later announcement with a different ID can still appear. The most recent valid announcement is cached locally and can still be shown when a device is offline.

Changing this JSON file does not require a new APK. The announcement is fetched from the repository's raw file URL at app startup. The app's actual APK update/install flow remains separate and continues to follow Android's installation confirmation rules.

The starter manifest is disabled by default. Keep it disabled until you are ready to publish a real announcement.
