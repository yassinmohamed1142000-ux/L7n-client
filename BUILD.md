# Building Reaper Client

This package contains the complete source and two Gradle builds: the repository root builds the mod for **Minecraft
26.1.x**, the folder `mc-1.21.11/` builds it for **Minecraft 1.21.11**. Both have been built and started on GitHub's
servers (section 1b); you can also build them yourself (section 1). Please also read "What was and was not checked" at
the end.

## 1. Get the jars (the short version)

You need **JDK 25** (for example Eclipse Temurin 25) and an internet connection. Nothing else: the Gradle wrapper
downloads Gradle 9.8.2, Fabric Loom 1.19-SNAPSHOT (it resolves to 1.19.7), Minecraft with its libraries, Fabric Loader
0.20.1 and Fabric API by itself. JDK 25 is needed to *run Gradle* in both builds (Loom 1.19 requires it); the 1.21.11 jar
is still compiled for Java 21 (`--release 21`) and runs on Java 21 or newer.

Check that `java -version` says 25 (if not, install JDK 25 and set `JAVA_HOME` to it). Then, in a terminal:

```
Windows (Command Prompt or PowerShell)        macOS / Linux
  gradlew.bat build                             ./gradlew build                   <- Minecraft 26.1.x
  cd mc-1.21.11                                 cd mc-1.21.11
  gradlew.bat build                             ./gradlew build                   <- Minecraft 1.21.11
```

| Build | Folder | Jar | Needs on the player's side |
|---|---|---|---|
| 26.1.x | project root | `build/libs/reaper-client-mc26.1-2.0.1.jar` | Fabric Loader 0.18.4+, Fabric API 0.145.1+, Java 25 |
| 1.21.11 | `mc-1.21.11/` | `mc-1.21.11/build/libs/reaper-client-mc1.21.11-2.0.1.jar` | Fabric Loader 0.18.4+, Fabric API 0.141.7+, Java 21+ |

Copy the jar for your version into the `mods` folder of a Fabric profile for that Minecraft version. The other file,
`-sources.jar`, is for developers and does not belong in `mods`. Minecraft 26.1 is not obfuscated, so there is no
remapping step for it. 1.21.11 is obfuscated: Loom remaps that jar to Fabric's intermediary names (`remapJar`), and the
file in `build/libs` is the remapped, finished one.

`mc-1.21.11/` does not hold a copy of the shared code: its build copies `src/main/java/com/reaper/client/core` and the
assets from the parent folder (tasks `syncSharedJava` and `syncSharedAssets`). Build it inside the full repository, not
from a copy of that folder alone.

## 1b. Get the jars without installing anything (GitHub builds them)

GitHub's servers have JDK 25 and network access. Two workflows in `.github/workflows/` run for you, for both versions:

* **build**: `./gradlew build` for the root and for `mc-1.21.11`, plus the 3,947 Minecraft-free checks. It has been run
  and is green.
* **boot-test**: starts the real game with the finished mod loaded and drives it (section 5). It has been run and is
  green for both versions.

1. Put the project in a GitHub repository: either the unpacked folder (so that `build.gradle` is in the root of the
   repository) or just the ZIP `Reaper-Client-2.0.1.zip` in the root, next to `.github/workflows/`. The `build`
   workflow unpacks the newest `Reaper-Client-*.zip` if there is no `build.gradle` in the root.
2. Open the repository on github.com, tab **Actions**. The workflows start by themselves on every push; or press
   **Run workflow**. The first run takes several minutes (Minecraft is downloaded and prepared).
3. When the run is green, open it and download **reaper-client-jar-mc26.1** and **reaper-client-jar-mc1.21.11** at the
   bottom of the page. Each is a ZIP holding the jar.
4. The jars and the complete logs are also copied to the branches **ci-output** (26.1) and **ci-output-1.21.11**
   (`build-log.txt`, `core-tests-log.txt`, `api-dump.txt`, rewritten on every run), and the boot-test evidence
   (screenshots, `latest.log`, `mixin-export.txt`, `STATUS.txt`) to **ci-boot** and **ci-boot-1.21.11**. If a run is red,
   `build-log.txt` there starts with the Java and Gradle versions and contains the compiler's first error (section 4).

The workflows give the token only what they need (`contents: write`, to write those branches), check the Gradle wrapper
against Gradle's list of official wrappers, and build exactly what is in the repository. Downloads that fail with a
network error (for example "429 Too Many Requests" from Maven Central) are tried again up to three times; a compile
error or a failing test is never retried. The boot test also runs again when the integrated server needs more than a
minute to prepare the world on the two-CPU runner (`STATUS.txt` says how many attempts it took).

## 2. Other commands

| Command | What it does |
|---|---|
| `./gradlew runClient` | Starts a development game with the mod loaded (a standard Loom task). |
| `./gradlew runClientGameTest` | The automatic boot test of section 5. Needs a screen; on Linux with `xvfb-run` installed Loom starts it on a virtual one by itself. `-PmixinExport` also writes the classes Mixin changed to `build/run/clientGameTest/.mixin.out`. |
| `./gradlew coreTests` | Runs the 3,947 automated checks of everything that is not Minecraft (root build only). No game needed, takes seconds. It is deliberately not part of `build`, so a test can never stop you from getting the jar. |
| `./gradlew coreTests --args="Gui Wiring"` | Only some suites (names are in `src/test/java/.../AllTests.java`). |
| `./gradlew build -PallErrors` | Makes javac list every error (up to 500) instead of stopping early. Used while porting. |
| `tools/run-core-tests.sh` | The same tests without Gradle, for a plain JDK. Set `GSON=/path/to/gson.jar` first (the default path is the one of the workspace this was written in). |
| `tools/check-adapters.sh` | Type-checks the 26.1 game layer against hand-written stand-ins for the game's classes (`tools/api-stubs`). Only for developers; since the real build works it is no longer needed, and it does not cover `mc-1.21.11`. |
| `tools/api-dump.py` | Lists the members of the real game and Fabric API classes with `javap`; the workflow runs it and keeps `api-dump.txt` on the `ci-output*` branches. |

In IntelliJ IDEA: *Open* the folder as a Gradle project, choose JDK 25 as the Gradle JVM, and run the `runClient`
configuration that Loom creates. Open `mc-1.21.11/` as a separate Gradle project for the other version.

## 3. Versions

26.1 build, `gradle.properties` in the root:

```
minecraft_version=26.1.2
loader_version=0.20.1
fabric_api_version=0.155.3+26.1.2
loom_version=1.19-SNAPSHOT
mod_version=2.0.1
archives_base_name=reaper-client-mc26.1
```

1.21.11 build, `mc-1.21.11/gradle.properties`:

```
minecraft_version=1.21.11
loader_version=0.20.1
fabric_api_version=0.141.7+1.21.11
loom_version=1.19-SNAPSHOT
mod_version=2.0.1
archives_base_name=reaper-client-mc1.21.11
```

Two different things, not to be mixed up:

* **What the jar is built with** (the files above, plus Gradle 9.8.2 in each `gradle/wrapper`). These are the values of
  the matching branches of Fabric's own example mod. They only matter on the build machine.
* **What the finished mod needs** (`fabric.mod.json` of each build). 26.1: `fabricloader >=0.18.4`,
  `fabric-api >=0.145.1`, `minecraft ~26.1`, `java >=25`. 1.21.11: `fabricloader >=0.18.4`, `fabric-api >=0.141.7`,
  `minecraft 1.21.11`, `java >=21`. The jars do not contain the loader, so the same file is meant to load on Fabric
  Loader 0.18.4, 0.19.5 and 0.20.1. Only **0.20.1 was run**; the other two were checked by reading source
  (`docs/API-AUDIT.md`, section 4.5). You can try another loader for the development game with
  `./gradlew runClient -Ploader_version=0.19.5`.

Fabric API 0.145.1+26.1 is the newest build for plain Minecraft 26.1; for plain 26.1 use `minecraft_version=26.1` and
`fabric_api_version=0.145.1+26.1`. For another 26.1.x patch pick the matching Fabric API build on
<https://modrinth.com/mod/fabric-api/versions>. Only 26.1.2 was used as the reference. Minecraft versions after 26.1 are
not supported: the game's internals change between them (one mixin is known to differ on 26.3, see
`docs/API-AUDIT.md`). Minecraft versions between 1.21.11 and 26.1, and before 1.21.11, are not supported either.

The licence text is packed into each jar by `build.gradle`; the version number comes from `mod_version`. `Version.java`
(the number shown in the menu) has to be changed together with it, in both builds.

## 4. If the build fails

The most likely place is the game layer, `src/main/java/com/reaper/client/mc` and `.../mixin` (and the same folders in
`mc-1.21.11/`). The compiler names the file and line.

1. Run it again with the output saved:
   `./gradlew build -PallErrors > build-log.txt 2>&1` (Windows: `gradlew.bat build -PallErrors > build-log.txt 2>&1`).
2. Open `docs/API-AUDIT.md`: section 4 lists the spots that were reached by reflection or could behave differently, and
   section 7 the differences between the 26.1 and 1.21.11 game APIs.
3. If it is something else, paste the lines from the first `error:` onwards into the chat where you got this package.
   The core (`com.reaper.client.core`, about 80 % of the code) does not touch the game, so such an error is a small,
   local fix.

If Gradle itself fails before compiling (download or plugin errors), check that the JDK is 25 and that nothing blocks
`maven.fabricmc.net`, `libraries.minecraft.net` and `piston-meta.mojang.com`. A first run needs the network.

## 5. The automatic boot test (what it does and does not show)

`src/gametest/` (and `mc-1.21.11/src/gametest/`) holds a test for Fabric API's client gametest framework. It starts the
real client with Reaper loaded and: waits for the title screen; creates a singleplayer world; takes a screenshot of the
HUD; presses Right Shift and checks that the screen that opens belongs to Reaper (`com.reaper.client.mc.*`); presses Esc;
holds Z, takes a screenshot and turns the mouse wheel (the hotbar slot must **not** change while Z is held, and **must**
change after it is released); clicks; types `/reaper status`; takes more screenshots. Any failed check or exception makes
the run red. The result of the last run is in `docs/screenshots/` and on the branches `ci-boot*`.

It shows that the mod loads, its mixins apply (`mixin-export.txt`: which game classes contain Reaper code), the menu and
HUD draw and respond to the keys, and nothing crashes. It runs in Loom's development setup with Mojang's names, headless
(virtual screen, software rendering, no sound, no account, no server), so it cannot show performance, feel, other
launchers or servers, or a real obfuscated 1.21.11 installation.

## 6. Play-test checklist (what the boot test does not cover)

Do this once with the jar you built. The boot test of section 5 already covered the items marked (automated, on 0.20.1); everything else in the README is the intended behaviour until you have seen it. In the game:

**Start**
- [ ] The game starts. `logs/latest.log` contains `Reaper 2.0.1 is ready (profile "Default", 21 modules)` (automated).
- [ ] Type `/reaper status` in a world. It should say `Reaper 2.0.1 on Minecraft 26.1.x` (or `1.21.11`; automated, up to the "chat not yet"), and once you have been in the
      world a few seconds, clicked a mouse button and seen a chat message, `Hooks seen working: zoom camera yes, mouse
      yes, chat yes`. A `NOT SEEN` names a mixin that did not apply (the log says which); only the feature behind it
      is lost.
- [ ] Options > Controls has a heading "Reaper Client" with four keys.

**Menu and HUD**
- [ ] Right Shift opens the menu (automated). Drag a window, resize it, collapse it, use the search box, switch a module on and off.
- [ ] Interface settings: change the theme, the accent, the scale (also try a scale other than 1.0 and check that the
      lists inside the windows are cut at the right edge: this is the scissor point in the audit), animations off/on.
- [ ] FPS, Coordinates, Direction and Armor Status show by default. Switch the other HUD elements on one by one.
- [ ] HUD editor (`/reaper hud`): drag elements, close, restart the game, and check that the positions were kept.
- [ ] Give a module a key; test Toggle and Hold.
- [ ] Profiles: create, copy, rename, delete, export, import (paste text) and load. Close the game and start it again:
      the active profile and window positions are as you left them (`config/reaper/` has the files).

**Visual**
- [ ] Custom Crosshair: switch on, try the four styles, check it sits in the middle (it may be 1 px off: see the audit),
      switch off and see the vanilla crosshair again.
- [ ] Zoom: hold Z. The picture zooms and the wheel does not move the hotbar (both automated); scrolling changes the
      factor, mouse sensitivity is lower while zoomed, and it returns to normal on release.
- [ ] Fullbright (singleplayer): switch on, dark places are bright. Switch off: your previous brightness is back, also
      as shown in Options > Video Settings. `/reaper status` says whether it can go beyond the slider.

**Utility**
- [ ] Waypoints: add one (window, `/reaper waypoint add home`, or the key). Marker, name and distance appear; the
      Nearby Waypoints element lists it; a different world has its own list; dying leaves a death waypoint.
- [ ] Screenshots: take a few with F2, open the manager (button in the menu or `/reaper screenshots`): thumbnails
      appear, preview, rename, copy path, delete, open folder.
- [ ] Inventory Sorter: the Sort button appears in the inventory and in a chest; the result is tidy; Esc stops it.
- [ ] Chat: time stamps in front of messages; write your own name in the chat of a server or LAN game to see the mention
      notification; "Clear chat history" works.

**Server rules**
- [ ] On a server or a LAN game joined from a second client: `/reaper server strict`. Fullbright, Zoom, waypoint markers
      and the Sort button are off. `/reaper server standard` brings them back. Automation stays off in both.
- [ ] Join a server you have set to Strict: a notice appears.

**Baritone (only if you installed the Baritone mod for your version)**
- [ ] Switch on Baritone Bridge in a singleplayer world. "Start mining" / `/reaper baritone mine diamond_ore` and
      `/reaper baritone stop` do what Baritone's own `#mine` / `#stop` do. Without Baritone installed, the buttons say
      so and nothing else happens.

**Afterwards**
- [ ] `logs/latest.log` has no `[Reaper]` warnings. (The 26.1 build still looks up four game members by name and logs a
      warning, once, if one is missing: clipboard, ping, reduced-debug flag, texture release. The 1.21.11 build calls
      them directly. Details in `docs/API-AUDIT.md` section 4.2.)

If a step fails, send back: the step, the lines of `logs/latest.log` that contain `Reaper` or `Mixin`, the output of
`/reaper status`, and your Minecraft, Fabric Loader and Fabric API versions.

## 7. Mojo Launcher and other launchers

Reaper contains nothing that depends on a launcher. Any launcher that starts a Fabric profile for 26.1.x or 1.21.11 with Fabric
Loader 0.18.4 or newer (0.19.5 and 0.20.1 included) and Java 25 (26.1) or 21 (1.21.11) is expected to load it. That is an expectation:
**it has not been tested with Mojo Launcher.** If it does not load there, the log from the launcher's own game folder (`logs/latest.log`) will say why.

## What was and was not checked

| Checked | How |
|---|---|
| Logic: modules, settings, config, profiles, menu and HUD models drawn on a headless canvas, waypoints, sorter, screenshots, chat, commands, server rules, Baritone bridge, and the wiring of all of it | 14 suites, 3,947 checks, all pass: `tools/run-core-tests.sh` here, and `./gradlew coreTests` on GitHub in every `build` run |
| `./gradlew build` with Loom 1.19.7, Gradle 9.8.2 and the real game, **both versions** | GitHub's servers, JDK 25: Minecraft 26.1.2 and 1.21.11; both green, both jars produced |
| The finished jars | Opened and inspected: valid zip, expanded `fabric.mod.json` (version 2.0.1), `reaper.mixins.json` with the five mixin classes, LICENSE, icon; class files for Java 25 (26.1) and Java 21 (1.21.11); the 1.21.11 jar remapped (mixin targets have intermediary names such as `class_757` / `method_3196`) |
| Starting the real game with the mod, **both versions** | The boot test (section 5), Fabric Loader 0.20.1, Mixin 0.17.5, MixinExtras 0.5.5; screenshots in `docs/screenshots/`. |
| The mixins apply | `mixin-export.txt` of each boot run: the game classes Mixin wrote, and the Reaper code in them |
| Each game call exists | The compiler, now against the real 26.1.2 and 1.21.11 jars. Before that: the source of Wurst, Sodium, Mod Menu, malilib, Fabric API, Baritone and Zoomify (`docs/API-AUDIT.md`) |
| The 13 Fabric API classes Reaper uses, in 0.145.1+26.1, 0.145.4+26.1.2 and 0.155.3+26.1.2 | Compared byte for byte in the tagged sources: identical (`docs/API-AUDIT.md` section 6) |
| Metadata and mixin config on Fabric Loader 0.18.4 and 0.19.5 | Source reading only: the loaders' metadata parser and public API, and the Mixin and MixinExtras versions they bundle (`docs/API-AUDIT.md` 4.5) |

| **Not** checked | Why |
|---|---|
| Fabric Loader 0.18.4 and 0.19.5 at run time | Only 0.20.1 was run |
| The remapped 1.21.11 jar as a real, obfuscated installation | The boot test runs in the development setup (Mojang names); the remapped jar was only inspected |
| Fullbright, Custom Crosshair, waypoints, the screenshot manager, the inventory sorter, profiles, the HUD editor and the other HUD elements **at work in the game** | Not part of the automatic test; see the checklist (section 6) |
| Performance, how it feels, long sessions, other machines | No measurements were made |
| Mojo Launcher, other launchers, other mods, servers, real Baritone | Not available |
| Minecraft 26.2 / 26.3 or any version other than 26.1.x and 1.21.11 | Not supported |
