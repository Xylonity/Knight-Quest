# 1.10.0
- Entity spawn biomes are now defined through biome tags, so datapacks and modpacks can add or remove biomes
- The Fallen Knight now spawns naturally on Fabric too
- Ghosties can now also spawn in dark forests and Lizzies in birch forests on Forge, matching Fabric
- The config now uses KnightLib's config system, so it can be edited in game from the mods menu (Mod Menu on Fabric) and the changes are applied without restarting
- The format of knightquest.toml has changed, so the config goes back to its default values. The old file is kept as knightquest.toml.old, in case you want to copy your changes over to the new one
- The config now works on Fabric without Forge Config API Port, which is no longer used
- Disabling a weapon's abilities in the config now disables its active ability as well, and the Great Chalice no longer wastes its charges on it
- The Khopesh's reflected damage is now dealt as thorns damage by the wielder, so mobs killed by it count as player kills
- Fixed the Tengu helmet and the Nail double jump not being able to be disabled separately on Forge
- Fixed the Uchigatana and Cleaver passives checking the health of the wielder instead of the target's on Fabric
- Fixed the Uchigatana's active ability applying darkness to the wielder instead of the target on Fabric
- Fixed the Khopesh not reflecting damage while wearing the Deepslate, Creeper or Squire sets on Fabric
- Fixed the steel sword and axe attacking much faster than vanilla ones on Fabric
- Fixed a crash when a minimum duration in the config was equal to or higher than its maximum
- Added a Vietnamese translation (thanks to godkyo98)

# 1.9.7
- Ratmen no longer drop a crossbow instead of their eye
- The Ratman eye now drops at the chance set in the config
- Entity drops are now properly defined in loot tables
- Fixed the Horn set's strength lasting less every time it was granted until it stopped working altogether. It's now granted every time the wearer gets hit by a hostile mob
- Fixed armor set effects sharing the same effect instance, which could make their durations shrink over time
- Fixed the Bamboo set pushing the wearer instead of the nearby entities when landing
- Fixed the Apple set not boosting golden apples. It now grants Regeneration II, Absorption II and Resistance, replacing the passive healing it had on Fabric

# 1.9.6
- Fixed a case where the knightlib's homunculus crafting recipe was available with knight quest present in the pack

# 1.9.5
- Added compat with knightlib 1.5.0
- Preparing the ground for a major update

# 1.9.4
- Fixed a bug where the boss music would play without attenuation due to a corrupted music file and a wrong music disc registration. This bug was particularly noticeable with mods like Sophisticated Backpacks.

# 1.9.3
- Added missing knightlib initializers

# 1.9.2
- Added compat with knightlib 1.4.0