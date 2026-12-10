# Null Orbital (Fabric addon)

A separate addon for Fabric 1.21.11 that calls VexBot 3.1.15's existing private `VexBotCommand.nullPortalSpawn` implementation through a narrowly scoped Mixin invoker. It does not copy the Null spawning algorithm and does not bundle VexBot into the produced addon JAR.

## Dependency

- Minecraft 1.21.11
- Fabric Loader 0.19.3+
- Fabric API
- Java 21
- VexBot 3.1.15+mc1.21.11

The VexBot JAR is included in `libs/` as a compile-only dependency so the GitHub Actions build can resolve its `BotSettings` fields. It is not included inside Null Orbital's output JAR. Install VexBot separately in the game's `mods` folder.

## Build

Push the extracted contents of this ZIP to the root of a GitHub repository. Keep `.github/workflows/build.yml` and the `libs/` directory. Run **Actions → Build Null Orbital** and download the `Null-Orbital-*` artifact.

## In game

- `/nullorbital give @p` gives the custom `nullorbital:null_rod` item (operator permission required).
- `/nullorbital config` prints the active settings.
- `/nullorbital reload` reloads `config/nullorbital.json` (operator permission required).
- Hold the rod and use it while aiming at a block. On a successful VexBot spawn, a single-use rod is consumed.

## Configuration

The file is created at `.minecraft/config/nullorbital.json` (or the server config directory):

```json
{
  "spawnCount": 10,
  "commanderChance": 50.0,
  "specialChance": 30.0,
  "jamatopChance": 20.0,
  "breakPortalAfterSpawn": true,
  "singleUse": true,
  "maxUseRange": 48,
  "soldierKit": "",
  "commanderKit": "",
  "specialKit": "",
  "spokeKit": "",
  "leader": "jamatop",
  "joinTeam": false,
  "team": ""
}
```

The chance fields are percentages (0–100), matching VexBot's own `rollPercent` implementation. `spawnCount` is clamped to VexBot's own command limit of 1–50. Empty kit values preserve VexBot's built-in default kits. `leader` accepts `jamatop` or `spoke`.

The addon temporarily applies these values to VexBot's public `BotSettings` fields for the duration of the existing spawn call, then restores the previous values. It does not overwrite VexBot's saved global configuration. Settings are read on each successful item-use attempt; after editing the JSON, run `/nullorbital reload`.

## Implementation facts verified from the supplied VexBot JAR

- Mod id: `vexbot`; version: `3.1.15+mc1.21.11`.
- `vexbot.command.VexBotCommand.nullPortalSpawn(ServerCommandSource, Vec3d, int, String)` is a private static method.
- That method creates the Nether portal, decodes the optional soldier kit, uses VexBot's existing Null spawn routines and chance settings, optionally adds spawned Nulls to a configured VexBot team, schedules portal removal when `nullPortalBreakAfterSpawn` is true, and returns the number actually spawned.
- VexBot's existing command accepts a count from 1 to 50.
- The public `vexbot.BotSettings` class exposes the Null Portal chance, kit, leader, team and break-after-spawn settings used by that method.

## Important verification status

This source package has been assembled from the supplied JAR's bytecode/API inspection, but it has **not** been compiled or launched in Minecraft in this environment. The first GitHub Actions run is the compile verification. If it reports a mapping/API error, send the complete build log before changing the implementation. Runtime behavior, item appearance and Mixin application still require an in-game test.


## v0.1.1 build compatibility update

This patch updates the command permission check to Minecraft 1.21.11's `PermissionPredicate` API and obtains the server through `ServerPlayerEntity#getCommandSource().getServer()`. It does not change the Null Portal invocation logic. A successful compile still does not prove the VexBot invoker works at runtime; test with the exact VexBot 3.1.15 JAR.
