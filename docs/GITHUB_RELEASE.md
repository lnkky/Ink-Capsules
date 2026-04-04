# GitHub Release Draft

## Ink's PokeCapsules 0.2.0

Ink's PokeCapsules is now properly positioned as a Cobblemon/Pokémon-centered addon, with a full polish pass across naming, visuals, effects, stacking behavior, and stored Pokémon handling.

### Added
- Subtle particles for storing Pokémon in capsules
- Subtle particles for releasing Pokémon from capsules
- Fitting sound feedback for both capture and release

### Changed
- Rebranded the mod to **Ink's PokeCapsules**
- Updated in-game item naming to **Poke Capsule**
- Empty capsules now stack to **64**
- Filled capsules now stack to **1** only
- Updated capsule texture usage and overall item presentation
- Improved tooltip and item feel so the mod reads more like a finished product

### Fixed
- Capsules now serialize Pokémon after they have been properly recalled and removed from the party
- Stored Pokémon are normalized before being restored, helping them transfer cleanly into the current player's party instead of behaving like they still belong to the original sender

### Vendor Note
For **Create: Numismatics** compatibility, the intended vending item is the **empty Poke Capsule**. Filled capsules still carry unique Pokémon data and should not be treated as generic stock.

### Target Versions
- Minecraft 1.21.1
- NeoForge
- Cobblemon 1.7.3
