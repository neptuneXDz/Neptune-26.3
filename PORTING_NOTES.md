# Neptunia 26.3 port notes

## Branch

Work is being done on `neptunia-26.3-port`. The upstream-derived `master` branch is left unchanged.

## Build target

- Minecraft 26.3
- Fabric Loader 0.19.5
- Fabric API 0.161.0+26.3
- Java 25
- Gradle 9.6.0
- Fabric Loom 1.17-SNAPSHOT

## Porting work completed so far

- Updated Gradle, Loom, Java, Fabric Loader and Fabric API configuration.
- Updated mod metadata and retained both Fabric common and client initializers.
- Updated the ClickGUI and HUD editor to `GuiGraphicsExtractor`, `extractRenderState`, and `extractBackground`.
- Updated GUI widgets to the 26.3 text and scissor APIs.
- Migrated key handling and mouse-button mapping from GLFW values to SDL-backed `InputConstants`.
- Replaced direct mouse polling with state tracked from mouse input events.
- Migrated the 2D render event to `GuiGraphicsExtractor`.
- Moved the world render hook to `LevelRenderer.submitFeatures` and the block-outline hook to `submitBlockOutline`.
- Updated the block highlight module to submit geometry through `SubmitNodeCollector`.
- Updated the custom line shader with explicit varying/input locations for the 26.3 render backend.
- Preserved the upstream MIT licence and contributor attribution.

## CI check

GitHub Actions is enabled for the repository. A fresh push to this branch will run the configured Gradle build workflow.

## Latest compile pass

The first Gradle compile exposed legacy Minecraft API references. A follow-up pass migrated inventory input to ContainerInput, updated swing animations, simplified client-side notifications for the new chat component, and removed direct access to fields made private in LocalPlayer.

## Additional compile fixes

- Updated 26.3 attack packets, swing animations, chat message API, character events, color formatting, and camera accessors.
- Removed the obsolete chat-history mixin and added an accessor for the private item-use delay field.

## Not yet verified

No successful Gradle build or in-game launch has been confirmed. The GitHub Actions workflow is configured for Java 25, but this fork currently has no Actions runs. Enable Actions from the repository's **Actions** tab so the branch build can run.

After CI is enabled, fix compiler errors first, then validate mixin targets and rendering in-game. The custom GUI theme and Neptunia-specific five-panel layout are still future work; the current GUI is the migrated upstream layout.
