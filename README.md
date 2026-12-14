# Twist Cubee

**A fast, private, open-source 3D cube puzzle for Android.** Cubes from 2×2×2 to 20×20×20,
a real solver, a speedcubing timer and statistics, in an app under 300 KB that never touches the internet.

<a href="https://f-droid.org/packages/io.github.zk_haunt.twistcubee/"><img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png" alt="Get it on F-Droid" height="80" /></a>

Or download the APK from [GitHub Releases](https://github.com/zk-haunt/Twist-cubee/releases/latest).
Both are the same build signed with the same key, so you can switch between them without reinstalling.

<p>
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="24%" alt="Menu" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="24%" alt="Playing" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="24%" alt="Settings" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="24%" alt="About" />
</p>

## Features

- **Every size from 2×2×2 to 20×20×20**, each with its own saved game.
- **Fast on any size:**
  - **Constant draw calls** on every size (one instanced call for all cubies, one for all
    stickers), with *bevel detail* dropping from about 1,450 to 108 triangles per cubie on big cubes.
  - Layer turns animate **entirely in the vertex shader** (*zero uploads per frame*); a move
    uploads only sticker colors, **under 10 KB** even on 20×20.
  - **No GPU use while idle**, since frames draw only while something moves, and **no allocations**
    in the render loop, touch handling or move queue.
  - **4× MSAA** with fallbacks, and a GL context that *survives pause and rotation*.
  - Solver tables are *built once in the background* while you're in the menu, and with
    **no libraries** the APK stays **under 300 KB**.
- **Natural controls:** drag a layer to turn it, drag the background to rotate, pinch to zoom,
  twist to roll. Haptics click like a real cube.
- **Speedcubing:** animated scramble, a timer that starts on your first move, optional 15-second
  WCA inspection, and per-size stats (best, average, Ao5, fewest moves).
- **Hints and auto-solve:** plain-word hints on 2×2 and 3×3 (*"Turn the green face clockwise"*),
  an optimal 2×2 solver and Kociemba's two-phase 3×3 solver. Bigger cubes rewind your moves.
- **Customize Appearance:** stickerless or classic stickers, 4 color schemes (one color-blind friendly),
  3 body colors, and 6 app themes: System, Dark night, Light, Midnight black, AMOLED black and E-ink white.
- English and Polish, portrait and landscape, undo/redo, and autosave that survives crashes.

## Privacy

The app removes the `INTERNET` permission and declares no permissions at all. There are no ads,
trackers or analytics, and no third-party libraries (only the Kotlin standard library). Your
progress stays on the device and is excluded from cloud backups.

## Building

Requirements: JDK 17+ and the Android SDK (platform 36). Android Studio works out of the box.

```bash
./gradlew installDebug          # build + install on a connected device (USB debugging on)
./gradlew testDebugUnitTest     # cube model and solver tests
./gradlew assembleRelease       # minified APK -> app/build/outputs/apk/release/
```

## Ideas for contributors

- More puzzles: Pyraminx, Megaminx, cuboids (2×2×3, 3×3×4…).
- A reduction solver for 4×4 and larger.
- Solve replays, a daily scramble, and keyboard controls for tablets and Chromebooks.
- Translations: all user-facing text is in `app/src/main/res/values/strings.xml`.

## Credits and license

The 3×3 solver implements [Herbert Kociemba's two-phase algorithm](https://kociemba.org/cube.htm).
UI icons are from [Material Design Icons](https://github.com/google/material-design-icons) by Google
([Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0)); the GitHub mark is from
[Octicons](https://github.com/primer/octicons) (MIT) and the X logo from
[Simple Icons](https://simpleicons.org) (CC0). Those logos are trademarks of their owners, used only
to link to the developer's profiles.

Everything else, including the launcher icon and sounds, is original and released under the
[MIT License](LICENSE).
