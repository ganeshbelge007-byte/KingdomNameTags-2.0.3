# KingdomNametags 2.0.3
An original, lightweight Paper plugin inspired by the configurable nametag concept of the supplied reference. It does not reuse the reference plugin's source code or assets.

## Included in this first working build
- Permission-based prefix/suffix groups with priority ordering
- Legacy colors and hex colors (`&#RRGGBB`)
- PlaceholderAPI support when installed (LuckPerms prefix/suffix placeholders are available through PAPI)
- Player name, display name, health, max health and world placeholders
- Disabled-world list, timed refresh, `/kingdomtags reload`, `/kingdomtags toggle`
- No hard dependency on PlaceholderAPI

## Build
Requires JDK 21 and Maven 3.9+.

```bash
mvn clean package
```
Output: `target/KingdomNametags-2.0.3.jar`

## Install
1. Build the JAR using the command above.
2. Put it in the Paper server's `plugins` folder.
3. Restart the server; edit `plugins/KingdomNametags/config.yml` and run `/kingdomtags reload`.

## Compatibility note
The project targets the Paper 1.21.5 API and Java 21. It has not been compiled or tested against every later server release in this environment. Compatibility with 26.x must be verified on the actual Paper build; do not assume it from the version label alone.

## Important limitation
This starter uses Bukkit scoreboard teams, so another plugin that also owns/manages the main scoreboard may conflict. It currently implements one prefix and suffix row, not the full multi-row TEXT/ITEM/BLOCK display engine of the reference plugin. Those features need separate implementation and testing.
