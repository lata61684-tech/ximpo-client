# SILICON CLIENT

An original client-side Fabric HUD and visual customisation mod for Minecraft Java Edition. SILICON CLIENT has its own interface and branding; it does not use Prestige Client source code or artwork.

## Target platform
- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.1+
- Fabric API 0.141.1+1.21.11
- Java 21

## Current foundation
- Right Shift opens the SILICON CLIENT ClickGUI
- Dark interface with accent-colour cycling
- HUD switches for branding, FPS, coordinates, and facing direction
- Settings saved to `config/silicon-client.properties`
- Client-only Fabric entrypoint and GitHub Actions build workflow

## Scope
This is an independently implemented client-side utility and visual customisation mod. Prestige VIP is proprietary, so this project does not copy its code, artwork, or paid features. Combat automation such as aimbots, triggerbots, automated attacks, or weapon-use macros is not included.

## Build
Run `gradle build --no-daemon`. The mod JAR is generated under `build/libs/`. GitHub Actions uploads the JAR as a workflow artifact after a successful build.

## Installation
Use a Minecraft 1.21.11 Fabric profile with Java 21, then place the built `silicon-client-*.jar` in the instance's `mods` folder alongside Fabric API.

A JAR is only ready to download after the Actions build completes successfully.