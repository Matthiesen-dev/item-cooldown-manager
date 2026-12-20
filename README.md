# item-cooldown-manager

<div>
  <img src="https://mods.matthiesen.dev/badges/matthiesenCore.svg" alt="Matthiesen Core">
</div>

Server-side multi-loader (Fabric + NeoForge) mod for managing configurable item cooldowns.

## Features

- Config-backed cooldowns (`common.toml`) in `item_definition=seconds` format (supports item components/NBT)
- LuckPerms meta integration for per-player overrides and multipliers
- In-game server GUI for browsing, adding, removing, and editing cooldown entries
- Commands:
  - `/set-cooldowns <item> <seconds>`
  - `/get-cooldowns <item>`
  - `/reset-cooldowns <item|all>`
  - `/item-cooldowns` (opens GUI for players with admin permission)
  - `/item-cooldowns reload`

## Requirements

- [Matthiesen Core](https://modrinth.com/mod/matthiesen-core)
- [Fabric API](https://modrinth.com/mod/fabric-api) (Fabric only)
- [Forge Config API Port](https://modrinth.com/mod/forge-config-api-port) (Fabric only)

### Optional Dependencies

- [LuckPerms](https://modrinth.com/mod/luckperms)

## Docs

Documentation for this mod can be found at [mods.matthiesen.dev](https://mods.matthiesen.dev/item-cooldown-manager/)

## Version Compatibility

| Minecraft Version | Matthiesen Core Version | Mod Version |
|-------------------|-------------------------|-------------|
| 1.21.1            | 2.0.0+                  | 1.x.x       |

## FastStats Metrics

This mod uses [FastStats](https://faststats.dev) to collect anonymous usage statistics. This helps the developer understand
how this mod is being used and improve it over time. You can learn more about the data collected and how it is used by visiting
[FastStats: Information](https://faststats.dev/info).

You can also view the data collected by this mod on the [FastStats: Item Cooldown Manager](https://faststats.dev/project/item-cooldown-manager) page.

To opt out of this data collection, set the `enabled` property to `false` in the `<game_directory>/config/faststats/config.properties` file.

## License

MIT - see `LICENSE`.
