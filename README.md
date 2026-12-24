<div align="center">

# Neptunia
A Fabric client project targeting Minecraft 26.3.

Based on [OyVey Ported](https://github.com/mioclient/oyvey-ported) by [@cattyngmd](https://github.com/cattyngmd), with original OyVey contributors credited below.

<img src="images/ui.png" width="90%" />

</div>

## Project status

Neptunia targets Minecraft 26.3 on Fabric. The current branch builds successfully, and the ClickGUI, configuration-directory migration, HUD editor, and configuration save/load changes have been tested in-game. This is an active development build, not a stable release. Desktop GPU and driver combinations have not all been tested; rendering compatibility and performance work is ongoing.

## Build

- Minecraft: 26.3
- Fabric Loader: 0.19.5
- Fabric API: 0.161.0+26.3
- Java: 25
- Gradle wrapper: 9.6.0

Run:

```bash
./gradlew --no-daemon build
```

The distributable JAR will be written to `build/libs/` after a successful build.

## Credits and licence

Neptunia contains code derived from OyVey Ported. The upstream project is licensed under the MIT License. The original copyright and licence notice is preserved in [LICENSE](LICENSE).

Original contributors:
- 3arthqu4ke
- alpha432
- cattyn
