A simple mod that adds tameable ducks to Minecraft.

![Ducks swimming between duckweed](art/gallery/swimming-ducks.png)

### Ducks

- Ducks are neutral mobs (they will attack when provoked).
- Ducks can pick up items and hold on to them.
- Ducks will drop any item they are holding to pick up duckweed.
- Ducks can eat duckweed, sea grass, seeds, melon slices and berries.
- Ducks will drink potions if they pick them up.
- They can be tamed and bred with duckweed.
- Tamed ducks will fight for you.
- Ducks can be found near river biomes (on land or swimming).
- Ducks prefer to be swimming in the water.
- They drop feathers and duckweed when killed.

### Duckweed

- Duckweed is a block that can be used to tame and breed ducks.
- It can be found in river biomes and swamps.
- It can be placed on water.
- It can be bonemealed to grow.

### Credits

- Base duck model by [mbanders](https://www.mineimatorforums.com/index.php?/topic/72029-rubber-duck-model/).
- Sounds by [D4XX](https://freesound.org/people/D4XX/sounds/607225/), [ermfilm](https://freesound.org/people/ermfilm/sounds/130013/) & [qubodup](https://freesound.org/people/qubodup/sounds/442820/).

### Development

The mod exists twice, in two languages, with one set of art:

| Folder | What is in it |
|---|---|
| `shared/` | Everything both versions use: textures, models, sounds, texts, the icon, tags, loot tables and most advancements. Change it once and both get it |
| `java/` | The Fabric and NeoForge version, in Java. `common/` has the mod and only uses Minecraft itself, `fabric/` and `neoforge/` register it with their loader |
| `marrow/` | The [Marrow](https://marrowmc.com) version, in Blood. How it works is in [marrow/DESIGN.md](marrow/DESIGN.md) |
| `art/` | The Blockbench project, and in `gallery/` the pictures that are on [Modrinth](https://modrinth.com/mod/duckies/gallery) |

What differs is not shared: the advancement for taming, the features of the world generation, and the item definitions in
`marrow/assets/`. The same file may not be in `shared/` and in one of the versions. Both versions have to be for the same Minecraft
version, because loot tables and advancements change between versions.

The name, description and icon that a loader shows are in `java/fabric/src/main/resources/fabric.mod.json`,
`java/neoforge/src/main/resources/META-INF/neoforge.mods.toml` and `marrow/marrow.blood`.

All textures of the duck are in `textures/item/`, not `textures/entity/`, because Marrow draws a duck with item models and those can
only use textures from there. The Java version does not mind.

**Java** needs Java 25, which Gradle downloads if it is not there. The versions of Minecraft and the loaders are in
`java/gradle.properties`.

```
cd java
./gradlew build copyReleaseJars        # jars in .output/
./gradlew :fabric:runClient            # or :neoforge:runClient
./gradlew :fabric:runClientGameTest    # plays the mod by itself, takes a minute. Pictures in fabric/build/run/clientGameTest/screenshots/
```

**Marrow** needs Marrow and Blood, in the versions at the top of `marrow/mod`. Works on Linux.

```
marrow/mod test       # logic tests, takes seconds
marrow/mod install    # play it: puts it in the PrismLauncher instance "Duckies Marrow"
marrow/mod pack       # release files in .output/
```

The version of the Marrow mod is in `marrow/marrow.blood`, that of the Java mod in `java/gradle.properties`. Keep them the same.
Files are named `duckies-<Minecraft>-<version>`, tags `<version>-<Minecraft>`.
