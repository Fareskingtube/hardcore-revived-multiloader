# Hardcore Revived

[//]: # (TODO: Uncomment when mod is approved after review)

[//]: # ([![CurseForge Downloads]&#40;https://img.shields.io/curseforge/dt/PROJECT_ID?logo=curseforge&label=CurseForge&#41;]&#40;https://www.curseforge.com/minecraft/mc-mods/1903760&#41;)

[//]: # ([![CurseForge Versions]&#40;https://img.shields.io/curseforge/game-versions/PROJECT_ID?label=For%20MC&#41;]&#40;https://www.curseforge.com/minecraft/mc-mods/1903760&#41;)

[//]: # ()
[//]: # ([![Modrinth Downloads]&#40;https://img.shields.io/modrinth/dt/chest-transporter?logo=modrinth&label=Modrinth&#41;]&#40;https://modrinth.com/mod/hardcore-revived&#41;)

[//]: # ([![Modrinth Versions]&#40;https://img.shields.io/modrinth/game-versions/chest-transporter?label=For%20MC&#41;]&#40;https://modrinth.com/mod/hardcore-revived&#41;)

This is a minecraft mod that tries to enhance the multiplayer hardcore experience by allowing you to revive your
dead
friends in a **Revival Altar** by **sacrificing** one of your **hearts**.

# What the mod adds

This mod allows you to revive your friends in hardcore by building a multiblock **(Revival Altar)** and placing your
heart in it.

## The Revival Altar

The Revival Altar is the centerpiece of this mod it has 2 main functions:

1. It passively gives you regeneration while within its range.
2. Allows you to revive your friends by placing a heart in it then getting your dead friend by selecting them with the hardcore heart.

###### The Revival Altar also spawns in caves below y-0.

## The Altar

https://github.com/user-attachments/assets/4d155965-f716-427c-8af3-7927e33f57e3

## Revival

https://github.com/user-attachments/assets/74193836-9006-4522-9c2f-1c08d5c16ea9

## Hardcore Heart

This item is the physical manifestation of your heart in your hand.
It can be obtained via **heart extractor** *(Or in ancient city chests)*.
Once you have a heart it can be reinjected via **Heart Injector**,
gifted to a friend or thrown into lava.

https://github.com/user-attachments/assets/f6c362a6-edc1-451b-9d52-cf05931b5bcc

To select a player using the **Hardcore Heart** Hold _[Right-Click]_ to open the dead player selection screen then select the player you want to revive. The **Hardcore Heart** will show the selected player's name if a player is selected.

To reset the selected player put the **Hardcore Heart** in a crafting table.

## Resuscitatio Mortuorum

This is the in game guide book that shows you what each item does how to get it.
Also shows you a framework on how to build the [Altar Multiblock](#the-revival-altar) as shown in
the [provided video](#the-altar).

You should spawn with it when making a new world, but you can also craft it with a **book** and a **blood block**.

## Butcher's Knife

The **Butcher's Knife** is the survival way of obtaining **Blood** to create **Blood Blocks** for the [Revival Altar](#the-altar).
To obtain **Blood** you have to kill a passive mob with a **Butcher's Knife**.

## The Dead Man Switch & Binding Tablet

![Dead Man Switch Photo](https://i.ibb.co/gkgX9pP/Screenshot-2026-11-27-155435.png)

The **Dead Man Switch** is a functional block that pulses a redstone signal once a select player has **died**.
To use the **Dead Man Switch** you give a **Binding Tablet** to the player you want to receive a signal upon their death. Then you have them use _[Shift + Right-Click]_ it. Once the **Binding Tablet** has been **Bound**, you put the **Bound tablet** in
the **Dead Man Switch
Block**. Once the person the tablet is **Bound** to dies you'll receive a redstone pulse.

# Requirements

## Version

Currently Hardcore Revived only works on version 1.21.1 of minecraft.

## Mod Loaders

1. Hardcore Revived supports the [Fabric Mod Loader](https://fabricmc.net/) and
   requires [Fabric API](https://github.com/FabricMC/fabric-api).
2. Hardcore Revived supports the [NeoForge Mod Loader](https://neoforged.net/).

## Dependencies

These are mods you must have in your `mods/` folder for the mod to work correctly:

* [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api/)
  Version [0.116.19+1.21.1](https://www.curseforge.com/minecraft/mc-mods/fabric-api/files/10034317) or higher. **(Fabric)**
* [Patchouli](https://modrinth.com/mod/patchouli/versions)
  Version [1.21.1-93](https://www.curseforge.com/minecraft/mc-mods/patchouli-fabric/files/7730941) or higher.
* [YACL](https://modrinth.com/mod/yacl)
  Version [3.8.2](https://www.curseforge.com/minecraft/mc-mods/yacl/files/7437855) or higher.
* [Geckolib](https://modrinth.com/mod/geckolib) Version [4.9.6](https://modrinth.com/mod/geckolib/version/4.9.6) or higher
* [Cascade](https://modrinth.com/mod/cascademc) Version [1.0.0+1.21.1](https://modrinth.com/mod/cascademc/version/fabric_1.0.0+1.21.1) or higher

## Integration

* [Mod Menu](https://www.curseforge.com/minecraft/mc-mods/modmenu) Adds a mods list screen and a screen to edit the
  config in game.

## Incompatibility

This mod is incompatible with some mod that modifies your `MAX_HEALTH` player attribute.

Known incompatibilities:

* [Apotheosis](https://www.curseforge.com/minecraft/mc-mods/apotheosis)

Any mod that allows you to increase then increase your `MAX_HEALTH` player attribute at will allows for farming hearts
for infinite health.
Any mod that **only** allows you to only increase or **only** decrease your `MAX_HEALTH` player attribute **should** be
fine.

# Installation

To install the mod you just need to put the corresponding `.jar` file in your
`YOUR_MINECRAFT_INSTANCE/mods/` folder with the [Dependency Mods](#dependencies) on a [Fabric](https://fabricmc.net/) or [NeoForge](https://neoforged.net/)
installation.

# AI usage

AI was usage was mostly limited to debugging and explaining some concepts/finding documentation since up-to-date
documentation for mod development is fairly limited.

The **known** places where generative was used to write code:

1. Spawning particle methods at `RevivalAltarBlockentity.java`
2. Fetching and Caching offline player skins at
   `PlayerProfileTextureCache.java`
3. Small help with styling (Centering a div) at `PlayerSelectorScreen.java`

**Note:** Any "borrowed" code has its source above it.

# Credits

## Authors

1. **[![](https://minotar.net/helm/d6313fc2-7814-4de1-8326-a468c509d038/15)](https://namemc.com/profile/d6313fc2-7814-4de1-8326-a468c509d038)[Fareskingtube](https://github.com/Fareskingtube) (Main & Only Dev, Main Artist, 3D Artist, Builder, etc.)**

2. [![](https://minotar.net/helm/ec20c236-b99c-4d42-a633-dedcc41c4f94/15)](https://namemc.com/profile/ec20c236-b99c-4d42-a633-dedcc41c4f94)
   [Itsbluefire_](https://namemc.com/profile/ec20c236-b99c-4d42-a633-dedcc41c4f94) (Builder)
3. [![](https://minotar.net/helm/33e2ca4f-ba29-4dd3-b9f2-092a8a13ba21/15)](https://namemc.com/profile/33e2ca4f-ba29-4dd3-b9f2-092a8a13ba21)
   [Oddsyy](https://namemc.com/profile/33e2ca4f-ba29-4dd3-b9f2-092a8a13ba21) (Builder)
4. [![](https://minotar.net/helm/04d46d6a-854f-41e4-b9bb-6e74406d7051/15)](https://namemc.com/profile/kopae.4)
   [Kopae](https://namemc.com/profile/kopae.4) (Actor for [videos](#the-altar))
5. [![](https://minotar.net/helm/5b27bded-7d64-450f-a9c6-465c19c29fbf/15)](https://namemc.com/profile/BlindedKun.1)
   [Blindedkun](https://namemc.com/profile/BlindedKun.1) (Did nothing but had FOMO)

## Assets

### Textures

* **Blood Block** texture was taken and scaled up
  from [unused-textures](https://github.com/malcolmriley/unused-textures/blob/master/blocks/cheese_waxed_bottom.png)
  under the [CC-BY-4.0 License](https://github.com/malcolmriley/unused-textures/blob/master/LICENSE) (Also used for
  the altar)

### Sounds

* **Bass** sound was taken and cropped from [
  waveplaySFX](https://freesound.org/people/waveplaySFX/sounds/243034/) under the [CC0-1.0 License](https://creativecommons.org/publicdomain/zero/1.0/)
* **Bind** sound was taken and cropped from [mikiko850](https://freesound.org/people/mikiko850/sounds/848208/) under the [CC-BY-4.0 License](https://creativecommons.org/licenses/by/4.0/)
* **Heart Beat** sound was taken from [deleted_user_389799](https://freesound.org/people/deleted_user_389799/sounds/64080/) under the [CC-BY-3.0 License](https://creativecommons.org/licenses/by/3.0/)
* **Laser** sound was taken and cropped from [CAT-FOX_ALEX](https://freesound.org/people/CAT-FOX_ALEX/sounds/871781/) under the [CC0-1.0 License](https://creativecommons.org/publicdomain/zero/1.0/)
* **Punch** sound was taken from [
  EminYILDIRIM](https://freesound.org/people/EminYILDIRIM/sounds/541478/) under the [CC-BY-4.0
  License](https://creativecommons.org/licenses/by/4.0/)

Most other assets were made entirely by the [authors](#authors).

# Modpack Policy

**You're allowed to use this mod in your modpack. You don't have to ask permission.**

Although I would be interested in knowing what you're making. Take a look at the [discord](https://discord.gg/ax77CExRx2) if you need my help or
want to show your projects.


