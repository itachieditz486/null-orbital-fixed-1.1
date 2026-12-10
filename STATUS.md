# Status

- Source project created: yes.
- Actual VexBot 3.1.15 JAR inspected: yes.
- Calls the existing VexBot `nullPortalSpawn` method through a Mixin invoker: implemented in source.
- Custom single-use rod and commands: implemented in source.
- JSON config and reload command: implemented in source.
- GitHub Actions Java 21 workflow: included.
- Local Gradle build: not run (no claim of compilation).
- Minecraft runtime test: not run.


## v0.1.1
- Fixed 1.21.11 permission API compilation errors using `Permission.Level(PermissionLevel.GAMEMASTERS)`.
- Fixed server lookup by using `player.getCommandSource().getServer()`.
- Runtime mixin/invoker compatibility with VexBot remains unverified until an in-game test.
