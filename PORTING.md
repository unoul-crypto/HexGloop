# Forge 1.20.1 port

Current build: `1.20.1-0.2.1-port.6`. See [README.md](README.md) for installation,
dependencies and test commands. Earlier checkpoints below are historical.

## Main checks for port.6

* 67 of 67 action IDs, angle signatures and start directions match upstream
  c2b5819. PatternRegistryManifest resolved all 67 to the expected registry
  keys on the dedicated server with MoreIotas and Hexal installed.
* 17 of 17 integration groups passed on Forge 47.4.10. The optional
  `portchecks/java` fixture runs after Hex Casting processes its registry.
  It uses a fake player and calls the real CastingVM. It checks dimensions,
  range, no-op stack preservation, orchard values, successful and failing
  guarded evaluation, assertions, hotbar changes, packaged iota storage,
  empty Curios slots, reflected item lookup and replacement, two focus
  pages after NBT round-trip, a closed wave/accelerator circuit including
  media expenditure and cleanup, slate read/write, MoreIotas tag queries
  and redstone creation.
* The mirrored player data ID is now allocated in the PlayerEntity mixin.
  The previous SynchedEntityData warning disappeared in the fixture run.
* A clean build without the test property produced the runtime JAR and
  sources JAR. The runtime excludes the fixture. The distributable ZIP
  contains sources, the test fixture, the build scripts and the wrapper.

## Release build verification

Runtime SHA-256 for the tested JAR:
`fd8fb5ea6071f241cd694fe1d04a580c804c90fa3e025284439c99cbda736fa3`

The Forge 47.4.6 client joined a Forge 47.4.10 dedicated server and Mohist
3a134d42 (Forge 47.4.6) with byte-identical copies of the release JAR.
The mod set in README.md included stock Hexal 0.3.1. On both servers the
player received a Syncetrix, the recipe was revoked and unlocked again,
and a command placed and removed the block. The servers shut down while
the client was connected and saved all dimensions. The four final client
and server logs contained no ERROR-level messages. These local runs used
offline authentication, isolated worlds and no other server plugins.

## Suggested manual checks

* Draw a selection of patterns with a staff and the casting ring. Inspect
  inline pattern hover text, Patchouli links, wheel controls and recipes.
* Try the individual tools, potions, bound mirrors, occupied Curios slots,
  remote circles and interactions with the rest of the mod pack.
* Check a copy of an existing world before deployment. Tests used isolated
  worlds and a minimal mod set. Individual behavior of all 67 spells, other
  plugin combinations and migration of 1.19.2 saves were not exhaustively tested.


## Target and provenance

* Original baseline SamsTheNerd/HexGloop c2b5819, including features added after the 0.2.0 release.
* Starting point JordanPlayz158/HexGloop 3aff083. The upstream commits are in its history.
* Java 17, Forge 47.4.10, Hex Casting 0.11.4, Hexal 0.3.1, MoreIotas 0.1.2.
* The server used for compatibility testing must be an isolated copy with a fresh world.
* See NOTICE.md for attribution and licensing.

## 2026-12-31 - first migration pass

The root Gradle project targets the common and Forge source sets. Gradle 8.8 and
Architectury Loom use Yarn 1.20.1 build 10. Run ./gradlew build using Java 17.
Fabric is outside the port target. The original 1.19.2 WNBOI library has no
1.20.1 release, so its wheel code is being adapted within the mod.

Migrated spell results, media cost types, stack and ravenmind operations,
recipe signatures and item type integration. Actions use a Forge deferred
register under hexgloop. A source comparison against c2b5819 verified the IDs,
angle signatures and starting directions of all 67 patterns.

Partial javac diagnostics against locally Yarn-remapped Forge and installed mod
JARs (annotation processing off) fell from 642 errors to 205 before the registry
change. This is diagnostic only. The Gradle build, refmaps and runtime behavior
remain unverified. Local scratch scripts and logs are under .gradle/port.

## Original verification plan

1. Repeat the Gradle build after fixes and validate both archives.
2. Review each mixin against the new targets, including Inline text, circles,
   mirrors, mishaps, spellcasting, recipes, book interaction and Curios.
3. Validate data, recipes, tags, assets, translations and Patchouli pages.
4. Start isolated Forge client, Forge dedicated server and Mohist. Test server
   connections and check the feature set against the original mod.
5. Record reproducible test results and provide a JAR with matching sources.

## 2026-12-31 — item and circle migration

* Moved six circle blocks to the 0.11 control flow API. Added a per-impetus
  tracker, remote exit handling, provider access and iterative accelerator ticks.
  These changes still need live circle tests, including reload and loop cases.
* Updated packaged item environments, initial stacks, pigment providers,
  media amounts, iota holders, extra equipment discovery and creative entries.
* The same preliminary javac check now reports 85 errors in 31 files. Loom
  has patched Minecraft and started resolving the pinned Forge mods. It has
  not yet validated mixin targets or produced an installable build.

## 2026-12-31 - first Forge build (port.3, d4057fc)

* Java 17 and Gradle 8.8 completed the full build, including remapJar and
  remapSourcesJar. Both archives opened, the runtime manifest lists both
  mixin configs and both point to the packaged refmap. MixinExtras 0.4.1
  is present as a nested Forge JAR. The Gradle test task has no test sources.
* Updated wheel rendering, mirrors, spellbook pattern lookup, loot, Patchouli
  components, the built-in staff pack, vibration registration and item flaying.
  A registered continuation now handles catch boundaries in the casting VM.
* The first build still uses the port.1 artifact version. It is not a release.
  The annotation processor reported missing method targets in 16 mixin classes.
  Check all injections, including remap=false targets, at runtime. Start with a
  fresh, local-only Forge server with Caelus and GeckoLib in addition to the
  build dependencies, then test the client and Mohist separately.

## 2026-12-31 - isolated server startup (port.4)

* Dedicated Forge 47.4.10 reached Done twice with Hex Casting 0.11.4,
  the unmodified Hexal 0.3.1 and MoreIotas 0.1.2. Mohist 3a134d42
  (Forge 47.4.6) reached Done twice as well. Both were restricted to
  loopback on separate ports, with isolated worlds and no live plugins.
  These startup tests ran list and stop, without a player connection.
* Moved mirrors to the shared player stack lookup and replacement API.
  StaffCastEnv now processes patterns and inventory media without the
  old staff check. The ring still needs an in-game check. Packaged item
  casts get their actual source stack for frog and inventory casts.
* Migrated truename locks, item handling, scroll packets and flaying hooks.
  For unique Hex Casting calls use owner and method name, since the Yarn
  types in remap=false descriptors are not translated for production.
* First launches reported errors for the removed Patchouli extension API,
  optional Spectrum recipes and the renamed empty directrix. Moved all
  45 entries and two templates into the Hex Casting resource namespace, gated
  Spectrum recipes and corrected the ingredient. Mohist reached Done on
  the new layout. Repeat Forge on that revision and check client book links.
* First isolated Forge 47.4.6 client launch encountered an outdated
  ModelTransformation mode descriptor in MixinClientTPHandRender.
  Fix this before testing client startup and multiplayer. Other pending
  checks include gameplay and the locally patched Hexal build.

## 2026-12-31 - client startup and asset checks

* Forge 47.4.6 reached the title screen with the 0.11.4 / 0.3.1 / 0.1.2
  mod set after updating the third-person model transform and text visitor
  targets. The first client startup log reported late registration for five
  key mappings and missing slate chest sprites. Moved key registration to
  RegisterKeyMappingsEvent and added both sprites to the blocks atlas.
* The full offline build completed. The latest isolated Forge 47.4.10
  and Mohist 3a134d42 launches reached Done without ERROR-level entries
  during startup. The 45 book entries parsed and direct Hex Gloop and
  Hex Casting recipe references resolved in the test mod set.
* One Forge login attempt disconnected during the handshake. Confirm login,
  player interaction and book loading before treating multiplayer as tested.
  The tests use throwaway worlds. No live server settings or files changed.

## 2026-12-31 - multiplayer checkpoints (port.4 and port.5)

* A Forge 47.4.6 test client successfully joined both the Forge 47.4.10
  dedicated server and Mohist 3a134d42. Local test commands gave the
  player hexgloop:syncetrix, unlocked the recipe and placed and removed
  the block. The test did not craft the item or evaluate a spell circle.
* With official Hexal 0.3.1 the first Mohist shutdown with a connected
  player threw an NPE in PlayerLinkstoreEventHandler.serverTick after
  logout. Forge shut down cleanly. On port.5 the optional Forge mixin
  guards checkLinks only when the linkstore has already been removed.
  Repeated login and shutdown on Mohist with official Hexal 0.3.1 saved all
  dimensions with no ERROR log entries. Forge startup and shutdown with
  the local patched Hexal 0.3.1 also passed, without a player in that run.
* Corrected the dark oak staff icon in the book. The previous missing icon,
  key mapping and chest sprite warnings were absent in the final client run.
  A warning about the owner of the mirrored stack tracked data remains.
* Open checks include executing the 67 patterns, item and circle behaviors,
  mirrored inventory and media operations, GUI and Patchouli interactions,
  saving/reloading custom data, and compatibility beyond the minimal mod set.
  Startup and a command-based interaction are not evidence of full parity.
