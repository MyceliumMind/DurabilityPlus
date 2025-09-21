# DurabilityPlus v1.0.0

DurabilityPlus is a lightweight Spigot/Paper plugin that gives full control over item durability.
You can make tools, weapons, armor, and Elytra break faster, slower, or never break at all. 
Supports global multipliers, per-item overrides (with wildcards), per-world settings, and donor perks via permissions.

## Features
- Global durability multiplier (`globalMultiplier`).
- Per-item multipliers with wildcards (e.g., `DIAMOND_*`).
- Per-world multipliers.
- Donor/permission bonuses (`durabilityplus.bonus.*`).
- Elytra-specific multiplier and repairable toggle (block anvil/mending).
- Optional armor inclusion (`includeArmor`).
- Optional durability display in lore (number or percent).
- Commands to directly modify the durability of the item in your hand.

## Installation
1. Place `durabilityplus-1.0.0.jar` in your server’s `plugins/` folder.
2. Start the server to generate `config.yml`.
3. Edit `config.yml` to configure multipliers and options.
4. Use `/dp` commands to manage multipliers and item durability.

## Configuration
See `config.yml` for full documentation. Supports:
- Global multiplier (vanilla = 1.0).
- Per-item overrides (exact names or `MATERIAL_*` wildcards).
- Elytra-specific durability control.
- Per-world multipliers.
- Donor multipliers tied to permissions.
- Lore display for durability values.

## Commands
- `/dp setmultiplier <value>` — Set global durability multiplier (default 1.0).
- `/dp add <amount>` — Add durability to item in hand.
- `/dp take <amount>` — Remove durability from item in hand.
- `/dp set <remaining>` — Set remaining durability of item in hand.
- `/dp reload` — Reload configuration.

## Permissions
- `durabilityplus.use` — Base permission for commands (default: OP).
- `durabilityplus.edit` — Edit multipliers and reload config (default: OP).
- `durabilityplus.modify` — Modify item durability in-hand (default: OP).
- `durabilityplus.bonus.*` — Donor multipliers (configured in `config.yml`).
