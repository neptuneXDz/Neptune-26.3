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

## Licence

Neptunia is distributed under the GNU General Public License v3.0 (GPL-3.0-only). See [LICENSE](LICENSE).

Neptunia is based on OyVey Ported. Portions derived from OyVey Ported retain the original MIT copyright and licence notices; the upstream MIT licence is preserved at [LICENSES/OYVEY-MIT.txt](LICENSES/OYVEY-MIT.txt). Other third-party components retain their respective notices and licence terms.

Modified versions must be identified as modified, and the corresponding source must be provided as required by GPL-3.0.
