# Changelog

## v3.5.3

### Fixed
- Fixed startup crash on newer NeoForge 26.3 versions (26.3.0.58-beta+) caused by `BlockTransformer#transformBlock` overload

***

## v3.5.2

### Fixed
- Fixed mixin compatibility crash with Lithium when raycasting blocks on slabs

***

## v3.5.1

### Changed
- Improved on slab targeting raytracing performance and compatibility

### Fixed
- Player-placed gravel slabs now drop themselves when mined without Silk Touch
- Bonemealing grass slabs now grows grass, tall grass, and biome flowers matching vanilla grass blocks
- Bonemealing crimson and warped nylium slabs now grows nether vegetation (roots, fungi, nether sprouts, and twisting vines) matching vanilla nylium
- Tilling, flattening, decaying, or trampling terrain slabs (including farmland, path, grass, mycelium, and nylium slabs) now preserves slab type, waterlogged, and generated states
- Falling sand, red sand, and gravel slabs now emit dust particles with their matching vanilla colors and from the underside of top slabs
- Mycelium bottom slabs now spawn particles at the slab surface height instead of floating half a block above
- Added light blue, cyan, and black terracotta slabs to the `terrain_slabs:terracotta_slabs` block tag (allowing dry vegetation placement)

***

## v3.5.0

### Added
- New terrain slab variants for cinnabar and sulfur
- New config option (`Fluids Break Generated Slabs`, disabled by default) allowing flowing water and other fluids to break naturally generated bottom slabs

### Fixed
- Disabling snow on slabs now only prevents placing snow on slabs and no longer breaks the rendering and hitbox offset of already placed snow on slabs

***

## v3.4.6

### Fixed
- Snow side faces next to slabs no longer disappear when NeoContinuity is installed

***

## v3.4.5

### Changed
- Disabling snow on slabs now causes surface slabs in snowy biomes to generate as snow slabs instead of placing snow layers on top of slabs

***

## v3.4.4

### Fixed
- Grass Slab particles now match Grass Block particles when being broken
- Better Grass resource pack icon has been updated

***

## v3.4.3

### Fixed
- Logic for slab generation has been improved allowing for faster chunk generation

***

## v3.4.2

### Fixed
- Crash with Sodium caused by model shift 

***

## v3.4.1

### Fixed
- Slabs no longer replace powder snow
- Readded option to reduce slab ambient occlusion strength. Default 0.5

***

## v3.4.0

### Added
- New option to enable automatic slab matching. When playing with modded terrain and a slab variant for a block exists,
it will try to use it in the generation process.

### Fixed
- Slabs no longer generate next to lava in basalt deltas or next to water in modded overworld biomes.

***

## v3.3.6

### Fixed
- Top of grass slab textures is no longer transparent when "Better Grass Slabs" resource pack is enabled (by @nsacat)
- Non-full slabs (mud, farmland...) no longer occlude the view when crawling over them or ducking below  (by @nsacat)

***

## v3.3.5

### Fixed
- fix non-full-slabs allowing occlusion (causing grass to not turn into dirt) 
- fix specific generated slabs not dropping their block counterpart
- fix large spruce trees not turning grass slabs to podzol

***

## v3.3.4

### Changed
- Port Fabric and NeoForge to Minecraft 26.3.
- Update slab world generation and tool interactions for the 26.3 APIs.
- Migrate loot tables, recipe advancements and block tags to the 26.3 data format.
- Update the built-in resource pack format for Minecraft 26.3.
- Bundle MixinExtras 0.5.5 on NeoForge for compatibility with the updated Mixin annotations.

***

## v3.3.3

### Fixed
- fix crash caused by grass spreading 

***

## v3.3.2

### Fixed
- fix soil slabs not dropping dirt slabs when mined
- fix path slabs not turning to dirt with block above

***

## [3.3.1]

### Fixed 
- fix waterlogged slabs in basalt deltas 

## [3.3.0]

### Added
- add farmland slabs

### Fixed
- fix grass spreading between slabs and blocks
- fix fabric dedicated server crash

## [3.2.0]
Many internal improvements

### Fixed

- Snow can no longer generate on ice slabs

### Changed

- Default slab run length is now 2 blocks

## [3.1.0]
### Added
Following experimental options have been added to the config:
- add support for corner slabs
- add support for slab run length

## [3.0.5]
### Fixed
- fix blocks on slabs not rendering correctly + related crashes

### Fixed

## [3.0.4]
### Fixed
- fix random waterlogged slabs
- fix game freeze when playing with other world generation mods

## [3.0.3]
### Fixed
- fix trees generating on slabs
