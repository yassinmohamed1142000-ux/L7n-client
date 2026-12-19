# Changelog

Versions are the mod version in `gradle.properties`. Dates are the day the change was made.

## 2.0.1 (2026-12-18)

The first release that was compiled and started against the real game, and the first with a jar. It also adds a second
build for **Minecraft 1.21.11**. For 26.1 the game layer differs from 2.0.0 in one line (a wrong import, below); for
1.21.11 it was ported (below). The features, modules, settings and the fair-play rules are the same in both.

### Added

* **Reaper Client for Minecraft 1.21.11** (`mc-1.21.11/`, jar `reaper-client-mc1.21.11-2.0.1.jar`): a second Gradle build
  with its own wrapper. It copies the shared code (`com.reaper.client.core` and the assets) from the repository root at build
  time and has its own game layer. 1.21.11 is obfuscated, so it uses Loom's remapping variant
  (`net.fabricmc.fabric-loom-remap`, Mojang's official names while developing, intermediary names in the jar), Java 21
  (`--release 21`) and `modImplementation`. `fabric.mod.json`: `minecraft 1.21.11`, `java >=21`, `fabric-api >=0.141.7`,
  `fabricloader >=0.18.4`. What differs from the 26.1 game layer:
  * names: `GuiGraphics` (26.1: `GuiGraphicsExtractor`) with `render`/`renderBackground`/`drawString`/`renderItem`; the
    `net.fabricmc.fabric.api.client.keybinding.v1` key API; `ClickType` and `MultiPlayerGameMode.handleInventoryMouseClick`
    for the sorter; `GuiMessageTag` and a three-argument `ChatComponent.addMessage`; chat output through
    `mc.gui.getChat().addMessage`; `Level.getDayTime()`; the gametest's `getClientWorld()`;
  * **zoom field of view**: 26.1 has `Camera.calculateFov`; 1.21.11 has the private `GameRenderer.getFov(Camera, float,
    boolean)`. New `GameRendererMixin` (instead of `CameraMixin`) changes its return value;
  * four members that the 26.1 layer finds by name at run time (system clipboard, player-list latency, the server's
    reduced-debug flag, freeing a texture) are **called directly** in the 1.21.11 layer, so the compiler checks them. A
    lookup by Mojang name would find nothing in the obfuscated game.
* **Boot test** (`src/gametest/`, `mc-1.21.11/src/gametest/`, Gradle task `runClientGameTest`, Fabric API client
  gametest): starts the real client with Reaper, creates a world, opens the menu with Right Shift, holds Z for the zoom, checks
  that the mouse wheel does not move the hotbar while zooming and does afterwards, runs `/reaper status`, and takes
  screenshots. `-PmixinExport` makes Mixin write the game classes it changed.
* **GitHub workflows**: `build.yml` builds both versions (matrix) and runs the Minecraft-free tests; `boot-test.yml` runs the
  boot test for both. Results go to the branches `ci-output`, `ci-output-1.21.11`, `ci-boot` and `ci-boot-1.21.11` and
  to run artifacts. Downloads that fail with a network error are retried up to three times (compile and test
  failures never); the boot test is also run again after a world-load timeout and says how many attempts it needed.
* `tools/api-dump.py` and `tools/api-dump-extra.txt`: list the members of the real game and Fabric API classes (javap)
  in the workflow, used for the 1.21.11 port.
* `docs/screenshots/`: real pictures from the boot test, both versions (854 x 480, software rendering).
* **Gradle wrapper** (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`, Gradle 9.8.2, the official wrapper jar) and
  `.gitattributes` (keeps `gradlew` on LF line endings).
* `docs/API-AUDIT.md` section 4.5 (what was read to judge Fabric Loader 0.18.4, 0.19.5 and 0.20.1) and section 8 (26.1 and
  1.21.11 compared).

### Changed

* **Build tool chain** moved to the stack of Fabric's own example mod: Fabric Loader 0.20.1, Fabric Loom 1.19-SNAPSHOT
  (it resolved to 1.19.7), Gradle 9.8.2 (wrapper), Fabric API 0.155.3+26.1.2 for 26.1 and 0.141.7+1.21.11 for 1.21.11
  (2.0.0 used 0.18.4 / 1.15.5 / 9.4.0 / 0.145.4). These are build-time values only. Gradle needs JDK 25 for both builds.
* **`fabric.mod.json` (26.1)**: `fabric-api` minimum lowered from `>=0.145.4` to `>=0.145.1`, so that plain Minecraft 26.1
  (whose newest Fabric API is 0.145.1+26.1) is not excluded. `fabricloader >=0.18.4`, `minecraft ~26.1` and
  `java >=25` are unchanged. The 13 Fabric API classes Reaper uses are byte-identical in 0.145.1+26.1, 0.145.4+26.1.2
  and 0.155.3+26.1.2.
* **Mod version** 2.0.0 -> 2.0.1 (`mod_version`, `Version.java`). The jars are named after the Minecraft version they
  are for: `reaper-client-mc26.1-2.0.1.jar` and `reaper-client-mc1.21.11-2.0.1.jar` (a first build of 2.0.1 was called
  `reaper-client-2.0.1.jar`).
* The version comment in `Version.java` no longer claims that the build writes the number; it is kept by hand in
  places (root, `mc-1.21.11`).

### Fixed

* **Build error in the 26.1 game layer.** `mc/Game.java` imported `net.minecraft.Util`; in 26.1 the class is
  `net.minecraft.util.Util`. It was the only compile error of the first real build (two reports of the same line).

### Verified (and how)

* Both builds compile and produce a jar on GitHub's servers (JDK 25, Gradle 9.8.2, Loom 1.19.7, Minecraft 26.1.2 and
  1.21.11); 3,947 core checks pass in the same workflow.
* The boot test passes for both versions on Fabric Loader 0.20.1 (Mixin 0.17.5, MixinExtras 0.5.5): `Reaper 2.0.1 is
  ready`, menu opens and closes, zoom changes the picture, the wheel leaves the hotbar alone while zooming and moves it
  afterwards, `/reaper status` answers. Mixin's export shows Reaper code in `MouseHandler`, `OptionInstance`,
  `ChatComponent`, `AbstractContainerScreen` (+ accessor) and `Camera` (26.1) or `GameRenderer` (1.21.11).
* The 1.21.11 jar was opened: every mixin target is written with intermediary names (for example the zoom hook at
  `class_757.method_3196`), there is no refmap because Loom rewrites the annotations in the class files, and nothing in
  the jar looks up a game member by name.

### Not verified

* Fabric Loader 0.19.5 and 0.18.4: **source reading only** (see `docs/API-AUDIT.md` 4.5). Loader 0.18.4 reports the
  highest Mixin level `JAVA_22`; by the Mixin 0.17.0 source a 26.1 config asking for `JAVA_25` only gets a log warning
  there. The Mixin diff 0.17.0 to 0.17.5 (55 files) was not read in full.
* The remapped 1.21.11 jar was never started (the boot test runs the development setup).
* Fullbright, the crosshair, waypoints, the screenshot manager, the inventory sorter, profiles, the HUD editor, the chat hook
  and the other HUD elements were not exercised in the game. Performance and feel were not measured.
* Launchers (Mojo Launcher and others), other mods, servers and the real Baritone mod.
* The boot test on 1.21.11 was stopped by something other than a failed check in 3 of 7 runs in which the game started
  (twice the integrated server stayed at "Preparing spawn area: 16%" for a minute on the two-CPU runner, once the game
  stopped logging during start-up after the textures were built); on 26.1 it never happened in 9 runs. The cause was not
  found. Nothing points at Reaper, but that is not ruled out. The workflow now runs the test again after such a stop and
  keeps thread dumps of a hang.

## 2.0.0 "Reaper Client" (2026-11-21)

A complete rebuild of L7N Client (1.1.0 for Minecraft 26.1; 1.0.0 for 1.21.11) under a new name, as a fair-play client.
The previous code was replaced rather than patched, and all 48 of its modules were reviewed against the fair-play rules
(see "Removed"). The result is 107 main source files (11,431 lines) and 25 test files (7,088 lines).

**Verification status of this release, in one place.** The logic is tested (14 suites, 3,947 checks, all pass). The code
that talks to the game was type-checked against stand-ins and compared with other mods' source, but **was never compiled
against the real game and never ran in it**. No `.jar` is included, because the real build could not be run in the
workspace this was made in. Read "Not verified" at the end before relying on anything.

### Renamed: L7N Client is now Reaper Client

| | Before (L7N 1.1.0) | Now |
|---|---|---|
| Name in the menu, pause-screen button, chat, log | L7N CLIENT, "L7N", `[L7N]` | REAPER CLIENT, "Reaper", `[Reaper]` |
| Mod id and assets namespace | `l7n` | `reaper` |
| Java packages | `com.l7n.client` | `com.reaper.client.{core,mc,mixin}` |
| Entry class | `L7NClient` | `ReaperClient` (plus `ReaperCore`, `ReaperScreen`, `ReaperCommands`, new in 2.0.0) |
| Resources | `assets/l7n/{lang,textures/gui/logo.png}` | `assets/reaper/{icon.png, lang/en_us.json, textures/gui/logo.png}`, `reaper.mixins.json` |
| Key names and category | `key.l7n.gui`, `key.l7n.panic`, category `l7n:main` | `key.reaper.{menu,zoom,hud_editor,waypoint}`, category `reaper:main` ("Reaper Client") |
| Commands | chat messages starting with `.` (`.help`, `.toggle`, ...) | `/reaper ...` (a client command, never sent to the server) |
| Settings location | `config/l7n-client.json` | `config/reaper/` (`client.json`, `profiles/`, `waypoints.json`) |
| Profile share text | none | `REAPER1:` |
| Jar, archive and project names | `l7n-client-*.jar` | `reaper-client-2.0.0.jar`, `Reaper-Client-2.0.0.zip` |
| Fabric metadata | name "L7N CLIENT", id `l7n` | name "Reaper Client", id `reaper`, `GPL-3.0-or-later` |
| Look | the old L7N logo | a new default theme "Reaper" (near-black with a red accent), a new original logo and icon |

Old L7N settings are not read (the format changed with the rebuild); `config/l7n-client.json` can be deleted. The source
code and resources contain no `l7n`; only the documents mention it, as the former name.

### Compatibility

* Minecraft Java **26.1.x** (built against 26.1.2), Fabric Loader **>= 0.18.4**, Fabric API **>= 0.145.4**, Java **25**.
  Declared in `fabric.mod.json` (`minecraft ~26.1`, `fabricloader >=0.18.4`, `fabric-api >=0.145.4`, `java >=25`).
* Client-side only (`"environment": "client"`): servers need nothing installed. Reaper builds no packets of its own; the
  one thing it makes the game send is the ordinary inventory click of the sorter, and Baritone, if you use it, does
  what Baritone does.
* No launcher-specific code, so Mojo Launcher and other launchers that run Fabric 26.1 should load it. **Not tested.**
* Baritone is an optional extra (`suggests`), reached by reflection; there is no build dependency.

### Removed: the cheat-style features (fair play)

The previous version had 48 modules, some of which sent forged packets. These are gone, with their code:

| Group | Removed |
|---|---|
| Combat | Kill Aura, Trigger Bot, Crystal Aura, Anchor Aura, **Criticals** and **Mace** (both sent forged position packets), Auto Totem, Legit Totem (swapped by packet after a random delay "to look human") |
| Movement | Flight, Speed, Step, **No Fall** (sent forged on-ground packets), Spider, Glide, Elytra Target, Elytra Boost, Freecam, High Jump, Fast Fall, Jesus, Parkour, and the always-on Sprint |
| Seeing more than the game shows | ESP, Nametags (name, hearts, armor, totem), Radar (nearby player list), Base Finder, Chest Finder, Spawner ESP, Storage ESP, Shulker Finder, Block ESP |
| Staff detection and server-specific tools | Staff List and Anti Vanish (look for staff, including vanished ones and admins watching you), Inspector (CoreProtect lookups), Anti AFK (small movements so you are not kicked) |
| Automation | Scaffold, Limitless Builder, Auto Jump, Auto Sneak, Auto Respawn |
| Replaced by the Baritone bridge | Auto Walk, Auto Mine |
| Commands and keys | `.tp` and `.vclip` (moved the player by setting its position), `.lookat`, `.staff`, `.blockesp`, `.friend`, `.say` and the rest of the dot commands; the panic key (switched every module off and stopped Baritone), whose job is now done by "Disable all modules" in the menu and the bridge's Stop button |

A search of the current source for these names and for packet-sending code finds nothing.

Features that were kept were rewritten: **Fullbright** (now gated by the server rules; it remembers your own brightness
and restores it), **Coordinates** (was Coords; honours the server's reduced-debug-info setting, and has the old
Speedometer as a "Speed" option), **Keystrokes**, **Module List** (was ArrayList), **Sprint Indicator** (shows the
state; it no longer sprints for you). The Watermark module became the name in the menu's top bar.

### Added: the fair-play framework

* **Server rules** chosen by the player, per server address: Standard (default; automation off), Strict (Fullbright,
  Zoom, waypoint markers, inventory sorting and automation off) and Open (all). Singleplayer and LAN-hosting are always
  Open. A notice appears when you join a Strict server; the menu's top bar shows the mode;
  `/reaper server standard|strict|open`.
* Nothing is detected, hidden or spoofed: Reaper does not try to recognise a server's software or anti-cheat, and says
  so in the README. It is not described anywhere as undetectable.
* Modules that the rules switch off show as blocked, with a tooltip saying why, instead of silently doing nothing.
* The HUD and waypoints honour a server that hides coordinates (reduced debug info); if that cannot be read on
  multiplayer, they are treated as hidden.
* The Baritone bridge (below) is off by default, only works in Open mode, and its Stop button always works.

### Added and changed: menu (ClickGUI)

* Rebuilt on a Minecraft-free model: draggable, resizable, collapsible, scrollable windows per category, plus Profiles
  and Waypoints windows; window positions are saved.
* Search over every module and setting; tooltips; compact rows option.
* Eight colour themes (Reaper, Midnight, Ocean, Rose, Forest, Ember, Mono, Daylight) and a custom accent colour; GUI
  scale; animations that can be switched off.
* Setting controls: switches, sliders (right click to type a value), choices, colour picker, text fields, key capture
  with Toggle or Hold per module, action buttons. Settings can show or hide depending on others.
* Key capture: click, then press a key; Esc cancels, Backspace clears.
* "Disable all modules" and a two-click "Reset all settings".

### Added and changed: HUD

* 13 elements: FPS, CPS, Coordinates, Direction (compass strip or text), Armor Status, Durability (with low-durability
  warnings), Ping, Keystrokes, Sprint Indicator, World Info, Module List, Notifications, Nearby Waypoints.
* Each element: text colour, shadow, background and its colour, size 0.5x to 3x, screen anchor and offsets, reset position.
* HUD editor (`/reaper hud` or its key): drag elements, with snapping to the screen edges and centre; positions are
  stored in the profile.
* Notification toasts (info, success, warning, error), used by profiles, durability, chat mentions and server rules.
* World Info can show the server address, but this is off by default so that streams do not leak it.

### Added: quality-of-life features

* **Custom crosshair**: cross, cross with dot, dot, ring; size, thickness, gap, colour, outline, optional opening while
  moving.
* **Zoom**: hold a key (Z), scroll to change, smooth zoom, lower sensitivity while zoomed. The field of view of the world
  changes; the hand does not.
* **Fullbright**: brightness well beyond the slider, remembering your own value and restoring it when you switch it off,
  leave the world or quit, and at the next start after a crash. Without its mixin it is limited to the slider's maximum.
* **Waypoints**: per world and server, on-screen markers with names and distance, death waypoints (the last 3 by
  default), a Waypoints window, the "Nearby Waypoints" HUD list, commands and a key.
* **Screenshot manager**: thumbnail grid, preview, rename, copy path, delete, open folder. At most 32 thumbnails
  (about 2.6 MB) exist whatever the folder holds; pictures over 48 MB are not decoded.
* **Inventory sorter**: Sort button in the inventory and chest screens; merges stacks and orders them by type, name or
  stack size, with ordinary container clicks (one per tick by default, at most four). It stops on the first
  inconsistency or when the screen closes. Off on Strict servers.
* **Chat tools**: time stamps (24 or 12-hour, optional seconds, colour), mention alerts (your name and extra words, with
  a minimum gap), "Clear chat history". Display only.
* **Profiles**: create, copy, rename, delete, load, save; export to and import from the clipboard (`REAPER1:` text,
  size-limited and validated on import). Every module, key, setting and HUD position is part of a profile.
* **Commands**: `/reaper` with help, gui, hud, screenshots, modules, toggle, profile, server, waypoint, baritone, status;
  tab completion; a pause-screen "Reaper" button.
* **Baritone bridge** (optional, off by default): "Start mining" and "Stop everything" buttons and
  `/reaper baritone goto|mine|stop`. It hands the command text to Baritone's own command handler, through reflection on
  Baritone's public API, and does nothing else; the Baritone mod itself is installed separately. Only in Open mode.

### Changed: performance

* The menu and HUD models are plain Java and cache what they draw (lists, fitted texts, measured widths). The HUD
  allocates **0.0 bytes per frame** in a steady state (about 870 bytes per frame while the player moves), measured by a
  unit test with every element on and a canvas that draws nothing. The game's own drawing is not in that figure.
* Saving is debounced (1.5 s after the last change, 10 s at the latest) and atomic, with a `.bak` of the previous file;
  nothing is written per slider step.
* No background threads, except one thumbnail reader that lives only while the screenshot manager is open.
* The HUD is registered with Fabric's `HudElementRegistry`; elements that are off are skipped.
* A failure in a HUD element or screen is caught and logged once, and after repeated failures that part is switched off
  instead of crashing the game. The mod entry point catches everything: if Reaper cannot start, the game starts without it.

No frame-time measurement was possible, so none is claimed.

### Changed: code quality and architecture

* Split into a Minecraft-free **core** (86 files, 9,259 lines, about 80 % of the main code) and a thin **game layer**
  (`mc`, `mixin`, `ReaperClient`: 21 files, 2,172 lines). Only the game layer touches Minecraft, Fabric API, Mixin or LWJGL.
* Duplicate and unused code of the old version removed; the old `Gfx`, `Data`, `Util`, `Config`, `ModuleManager`,
  `CommandManager` and the rest replaced by `core` classes with one job each (`Module`, `ModuleRegistry`, `Settings`,
  `ClientConfig`, `ProfileStore`, `ServerPolicy`, `CommandCenter`, ...).
* Fabric API where it exists: `HudElementRegistry` / `VanillaHudElements`, `KeyMappingHelper`,
  `ClientCommandRegistrationCallback`, `ClientTickEvents`, `ClientLifecycleEvents`, `ClientPlayConnectionEvents`,
  `ClientReceiveMessageEvents`, `ScreenEvents`, `Screens`.
* Five mixin classes, all optional (`"required": false`, `defaultRequire: 0`): zoom field of view, mouse sensitivity /
  buttons / scroll, chat time stamps, brightness override, container screen accessor. If one fails to apply, only its
  feature is lost, and `/reaper status` says which hooks were seen working.
* Exceptions: config and file access never throw into the game (reads return nothing and log; writes return false);
  reflection failures fall back to a safe behaviour; every game callback is guarded.
* No new dependencies. Gson, SLF4J and Brigadier come with the game.
* GPL-3.0-or-later kept: the licence text is in the repository and inside the jar, and `fabric.mod.json` declares it.
  The brightness override and the sensitivity hook follow techniques known from Wurst and Meteor, and say so in the
  code and in the README.

### Changed: build

* New `build.gradle` for Fabric Loom 1.15.5 (`net.fabricmc.fabric-loom`): no `mappings`, no remapping (26.1 is not
  obfuscated), Java 25, sources jar, licence in the jar, version injected into `fabric.mod.json`.
* Gradle wrapper 9.4.0 (scripts and wrapper jar included), versions pinned in `gradle.properties`.
* `./gradlew coreTests` runs the Minecraft-free tests. Gradle's own `test` and `compileTestJava` are switched off, so
  `build` cannot fail because of a test.
* Output: `build/libs/reaper-client-2.0.0.jar`.

### Added: tests and tools

* `src/test`: 14 suites, 3,947 checks (core, GUI, HUD, HUD editor, features, waypoints, panels, sorter, screenshots,
  chat, adapter logic, Baritone, commands, wiring), run with a plain JDK on a headless raster canvas; the GUI and HUD
  tests also write PNG previews. No test framework is needed.
* `tools/run-core-tests.sh` and `tools/check-adapters.sh` (type-check of the game layer against 115 hand-written
  stand-ins in `tools/api-stubs`: 107 files, no errors, no warnings).
* `docs/API-AUDIT.md`: for each of the 191 game members that are used, the evidence (189 seen in 26.1.x projects, 2 in
  a 26.3 project) and the list of what is not confirmed, with the fix for each.
* `README.md`, `BUILD.md` (build steps and a play-test checklist) and this file.

### Known limitations

* A custom crosshair also replaces the vanilla attack-strength indicator; it is drawn in first person only.
* Zoom does not change the field of view of the held item.
* A renamed singleplayer world starts a new, empty waypoint list (worlds are told apart by name).
* The brightness override is written for the 26.1.x version of the game's option class; on a later game version that
  mixin is skipped and Fullbright is limited to the slider's maximum.
* English only.

### Not verified (please do the play-test in `BUILD.md`)

* **`./gradlew build` has never been run.** Loom, Minecraft 26.1.2 and Fabric API could not be downloaded in the
  workspace. A compile error in the game layer is possible; `docs/API-AUDIT.md` section 4.1 has the one known
  candidate and its fix.
* **Nothing has run inside the game**: no screen has been seen, no key pressed, no mixin applied. This includes menu
  drawing and clipping at other GUI scales, HUD draw order, crosshair centring, zoom, Fullbright, the sorter's clicks on
  a real container, screenshots and the clipboard.
* Three things are reached by name with no confirmation: the clipboard read, the player's latency, and the server's
  reduced-debug-info flag. Each has a safe fallback (own paste buffer; no Ping element; hidden coordinates).
* Mojo Launcher and combinations with other mods are untested.
* The Baritone bridge was tested against a stand-in with Baritone's API shape, not against the real Baritone for 26.1.

## 1.1.0 and earlier: L7N Client

1.1.0 ported the 1.0.0 client from Minecraft 1.21.11 to Fabric 26.1 with the same 48 modules. 1.0.0 targeted 1.21.11.
