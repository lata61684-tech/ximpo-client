# PRESTIGE CLIENT

An original client-side Fabric utility and visual customisation mod for Minecraft Java Edition. This is an independent project and does not copy proprietary client source code or artwork.

## Target platform
- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.1+
- Fabric API 0.141.1+1.21.11
- Java 21

## Functional features in this build
- Right Shift opens the PRESTIGE CLIENT ClickGUI
- Dark interface with selectable accent themes
- HUD toggles for branding, FPS, coordinates, and facing direction
- Settings saved to `config/prestige-client.properties`
- Client-only Fabric entrypoint
- GitHub Actions build workflow that uploads the compiled JAR

## Compatibility and scope
This build contains client-side display and configuration utilities. Combat automation, aim assistance, automated attacks, reach manipulation, backtracking, X-ray/base-finding, and PvP macros are not implemented.

## Build
Run `gradle build --no-daemon`. The mod JAR is generated under `build/libs/`. GitHub Actions uploads the JAR as a workflow artifact after a successful build.

## Installation
Use a Minecraft 1.21.11 Fabric profile with Java 21, then place the built `prestige-client-*.jar` in the instance's `mods` folder alongside Fabric API.

A JAR is ready only after the Actions build completes successfully.