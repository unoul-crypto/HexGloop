# Hex Gloop for Minecraft 1.20.1 (Forge)

Unofficial Forge port of [Hex Gloop](https://github.com/SamsTheNerd/HexGloop)
by SamsTheNerd. See [NOTICE.md](NOTICE.md) for attribution and [PORTING.md](PORTING.md)
for test results and outstanding manual checks. This branch builds the Forge mod only.

## Installation

Use Java 17 and a Minecraft 1.20.1 Forge profile. Install the same mod set on the
client and on the server. Place `hexgloop-forge-1.20.1-0.2.1-port.6.jar` in each
`mods` directory. Only install one version of Hex Gloop. The test build and source
archive are for development.

The following versions were used in the isolated test profile.

| Mod | Version |
| --- | --- |
| Hex Casting | 0.11.4 |
| Hexal | 0.3.1 |
| MoreIotas | 0.1.2 |
| Architectury API | 9.2.14 |
| Kotlin for Forge | 4.11.0 |
| Patchouli | 1.20.1-84.1-FORGE |
| PAUCAL | 0.6.0 |
| Inline | 1.2.2 |
| Cloth Config | 11.1.136 |
| Caelus | 3.2.0 |
| Curios API | 5.14.1 |
| GeckoLib | 4.8.6 |

This is the tested combination including integrations. Use a disposable world to
check your full mod pack before opening an existing save. Back up existing worlds.

## Building

From the repository root with JDK 17, run `./gradlew clean build` on Linux or
`.\gradlew.bat clean build` on Windows. The runtime and sources JARs are written
to `build/libs`. The top-level build compiles the common and Forge sources.
The wheel implementation is included. There is no separate WNBOI dependency.

## Reproducing the casting checks

1. Build with `./gradlew clean remapJar -PportChecks` and install the resulting
   `hexgloop-checks` JAR instead of the regular Hex Gloop JAR in a disposable
   Forge 47.4.10 test server with the mods above.
2. Use a fresh world, set `server-ip=127.0.0.1` and add
   `-Dhexgloop.portcheck=true` to the server JVM options. The fixture creates a
   fake player, places blocks near (32, 90, 32) and exercises the casting VM.
3. Start the server and inspect the console for `PORTCHECK SUMMARY passed=17 failed=0`.
   Inspect the individual failure messages even if the server exits normally.
4. Stop the test server. Build again without the property for distribution.

## License

GNU LGPL version 3 only. See [LICENSE.txt](LICENSE.txt) and [COPYING](COPYING).
