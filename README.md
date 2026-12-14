# XIMPO CLIENT

An original client-side Fabric HUD and visual customisation mod for Minecraft Java Edition. XIMPO has its own dark interface and branding; it does not use Prestige Client source or artwork.

## Target platform

- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.1+
- Fabric API 0.141.1+1.21.11
- Java 21

## Included in the current foundation

- Right Shift opens the XIMPO ClickGUI
- Dark custom interface with accent-colour cycling
- HUD switches for branding, FPS, coordinates, and facing direction
- Settings saved to `config/ximpo.properties`
- Client-only Fabric entrypoint and Gradle build workflow

## Scope

XIMPO focuses on visual customisation and non-combat client utilities. It does not include automated attacks, weapon-use automation, aimbots, or combat automation.

## Build

Run:

```bash
gradle build --no-daemon
```

The mod JAR is generated under `build/libs/`. GitHub Actions uploads the build output as an artifact after a successful workflow run.

## Installation

Use a Minecraft 1.21.11 Fabric profile with Java 21, then place the built `ximpo-client-*.jar` in the instance's `mods` folder alongside Fabric API.

## Build verification

A JAR is not considered ready until the GitHub Actions build completes successfully. Check the Actions tab for the latest run and its artifact.
