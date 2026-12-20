# TVCAD 1.0 — Fire TV Arcade

TVCAD is an independent, offline-first Android TV / Amazon Fire TV arcade app. It is designed for the television remote: D-pad to navigate and play, OK to select or act, and Back to return to the catalogue.

## Included
- 65 catalogue entries across Adventure, Racing, Action, Target, Platform, Puzzles and Arcade categories.
- Remote-controlled original mini-game modes, including racing, tank arena, D-pad target practice, platform jumping, maze exploration, breakout, memory pairs, sliding puzzle, adventure choices and space shooting.
- Duck Hunt-inspired target practice with a D-pad crosshair and OK-to-fire controls. No light gun is required.
- TV-first colourful launcher, TV banner and app logo.
- No account, ads, paid unlocks, game downloads or network permission required.

The 65 entries are original themed variations built on shared gameplay engines; they are not 65 unrelated standalone commercial games. All names, code and artwork are independent implementations, not copied from TVcade, Nintendo or other proprietary games.

## Build a signed release APK

GitHub Actions builds the release APK on pushes to main or tvcad-1.0-rebuild.

1. Open the repository Actions tab.
2. Select **TVCAD Fire TV release**.
3. Download **TVCAD-1.0.0-FireTV-release**.

The workflow verifies the APK signature and package name before uploading the artifact.

For a stable signing identity across future updates, configure the repository Actions secrets:
- TVCAD_RELEASE_KEYSTORE_BASE64
- TVCAD_STORE_PASSWORD
- TVCAD_KEY_PASSWORD
- TVCAD_KEY_ALIAS

If the Base64 keystore and matching passwords/alias are absent, the workflow generates a temporary signing identity for that build. Such an APK is installable, but a later build will not be able to update it in place; uninstalling the previous build will be required.

## Application identity
- Android package: `com.zbinmy.tvcad`
- Version: 1.0.0 (versionCode 100)

## Compatibility
- Amazon Fire TV / Android TV
- Minimum Android API 24
- Landscape TV layout
- Touchscreen not required
