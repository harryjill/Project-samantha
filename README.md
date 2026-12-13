# SessionHub (personal use)

Runs parallel clones of one installed app. Phase 1: pick an app, make two clones (user 0 and user 1), start them.

## How it builds
`.github/workflows/build.yml` clones the open-source engine, drops the `sessionhub` module into it,
and builds `:sessionhub:assembleDebug` with the engine's own Gradle wrapper (JDK 17, NDK 29.0.13846066).
The engine asks for Java 21, so CI lowers its Java level to 17 before building (step "Lower engine Java level to 17"). If the engine turns out to need Java 21-only code, this will change back to JDK 21.
No Gradle wrapper is stored here on purpose.

## Engine and license
BlackBox virtual engine, community fork ALEX5402/NewBlackbox, Apache-2.0, built from source (no prebuilt binaries).
To pin: after the first run, put the printed commit hash in `BLACKBOX_REF` in the workflow.
The fork is unaudited - skim its source before trusting it.

## Permissions (this module declares none)
- INTERNET: stripped on purpose. Clones share this app's permissions, so an online game cannot connect.
  To allow it, edit `sessionhub/src/main/AndroidManifest.xml` as the comment there says.
- Anything else in the final APK comes from the engine's manifest; look at the merged manifest in the build output.
Later phases will add: POST_NOTIFICATIONS (pairing notification), SYSTEM_ALERT_WINDOW (floating windows).
