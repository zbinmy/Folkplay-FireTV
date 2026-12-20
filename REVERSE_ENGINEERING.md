# Reverse-engineering notes

## Input examined

The supplied Folkplay APK-set was inspected for package metadata and broad product behaviour. It did not include the original source project, dependency lockfile, backend credentials or original signing key.

## TVCAD implementation boundary

TVCAD is an independent native Android TV / Fire TV application in this repository. It does not reuse Folkplay's compiled application bundle or claim byte-for-byte compatibility.

The current catalogue contains 64 named entries implemented using 10 shared gameplay modes. Catalogue entries are themed variations, not 64 separately authored game engines or full commercial titles.

## Verification status

The release workflow compiles the Android release APK and verifies its package identity and APK signature. Static source review and APK archive inspection are additional checks. Physical Fire TV testing is still required to verify launcher presentation, remote focus behaviour, gameplay feel, and device-specific compatibility.
