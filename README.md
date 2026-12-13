# XIMPO CLIENT

A client-side Fabric mod starter for Minecraft Java Edition. The project uses an original compact PvP-style HUD layout rather than copying Prestige Client's proprietary artwork or source.

## Status

This is an initial source scaffold, **not a finished hacked client or ready-to-download JAR**. Advanced combat automation, targeting, server-specific utilities, and compatibility testing still need implementation and review.

## Target

- Minecraft Java Edition: 1.21.11 (target; verify Fabric mappings/loader versions before building)
- Mod loader: Fabric
- Launcher: TLauncher can launch a compatible Fabric profile, but use a legitimate Minecraft installation/account and follow each server's rules.

## Included in this starter

- XIMPO branding and client-side entry point
- Module categories and a module registry
- A simple toggleable HUD screen scaffold
- Module catalogue covering the requested feature groups

## Planned module catalogue

### Crystal PvP
AutoCrystal, Auto Hit Crystal, Crystal Optimizer, Auto Totem, Anchor Macro, Double Anchor, Safe Anchor, Breach Swap, Auto Drain.

### Sword PvP & General Combat
Triggerbot, Aim Assist, Aimbot, Silent Aim, Kill Aura, W-Tap, Hitflick.

### Mace, Spear & Cart PvP
Auto Mace, Auto Pearl Catch, Pearl Catch, Shield Drain, Wind Charge Macro, Elytra Wind Charge, Short Wind Charge, Ebounce, Auto Cart, Auto Cart Bow, Cart Aura, Xbow Cart, Cart Refill, Instant Lunge, Extended Reach, Spear D-Tap.

### UHC, Nethpot & Player Utilities
AutoPot, Potion Refill, Velocity, Sprint, Auto Tool, Fast Place, chunk/base finder, player finder, amethyst finder.

### Visual & Misc
ESP, Storage ESP, Trajectories, Target Renderer, HUD, Hit Effect, Themes, Anti Bot, Configs, Self Destruct.

## Build

The Gradle wrapper and exact dependency versions will be added after confirming the current Fabric toolchain for the target Minecraft version. Do not treat this starter as a compiled release.

## Disclaimer

Use only in single-player worlds or multiplayer servers where the server owner explicitly permits the relevant modifications. Some listed features may violate server rules and result in moderation.
