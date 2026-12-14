# Functional test report · 0.4 preview · 14 December 2026

[Build 5](https://github.com/mustafagfx97-arch/IBCC/actions/runs/49356816961) passed. [Release](https://github.com/mustafagfx97-arch/IBCC/releases/tag/build-5) targets e4a8e2c485187c61a38d33fd957ad7a8cb133edd. No original IBCC clinical material was available to test.

- Public download checked independently against GitHub asset metadata. CriticalCareLibrary.apk is 40,121 bytes. SHA-256 c9ab0430b7573e2feab4a71de930192586fb81856994bec1a8b71ca67ee46115. ZIP integrity passed. The release job downloaded the published file, byte-compared it with the build and verified the APK signature.
- Android Debug certificate SHA-256 18cfc30ae6a6416e0025706db96ea6d7acf6693ad64078ef3e345f681a1e768b. No stable private signing key was supplied.
- Two JVM tests passed locally and in CI. They exercise aliases, accents, punctuation, table cell text including decimal values and units, manifest parsing, invalid ID, digest mismatch and missing entry rejection.
- Desktop SQLite test passed after reopening a persistent FTS4 database containing 500 synthetic chapters and 50,000 passages. Each of two searches returned the expected 500 paragraph IDs with marked snippets. This is not a phone performance benchmark.
- [Android emulator run](https://github.com/mustafagfx97-arch/IBCC/actions/runs/49356816795) passed on [Android 15](https://github.com/mustafagfx97-arch/IBCC/actions/runs/49356816795/job/151892778582) and [Android 16](https://github.com/mustafagfx97-arch/IBCC/actions/runs/49356816795/job/151892777731). Both logs returned IBCC_SMOKE_PASSED. The workflow installs an isolated test copy containing instrumentation and issues commands disabling Wi-Fi and mobile data before launch. Production manifest requests no internet permission. The public APK does not include the test harness.

## What the device assertions cover
Empty first launch, synthetic ZIP installation through the internal installer, specialty listing, 49 block anchors, horizontal table container, image drawable, heading jump invocation, favorite and note written through the database, return to pixel position 320, medication alias query against FTS, package replacement retaining the study entry, failed missing-image update preserving previous search data and switch to landscape.

## What remains unverified
Independent clinical fidelity, all live source links, real illustrations and tables, long chapter performance, visual readability and clipping, device-specific layouts on Honor 400 and Pixel 8, file picker, end-to-end search and internal link taps, zoom gestures, note editing via dialogs, process restart, backup/restore through document providers, sharing into ChatGPT, production APK install over older versions and signing continuity. A smoke pass is insufficient for hospital use.
