package net.jirho.duckies.neoforge;

import net.jirho.duckies.Duckies;
import net.jirho.duckies.common.entity.Duck;
import net.jirho.duckies.common.worldgen.DuckweedFeature;
import net.jirho.duckies.init.DuckiesBlocks;
import net.jirho.duckies.init.DuckiesEntities;
import net.jirho.duckies.init.DuckiesItems;
import net.jirho.duckies.init.DuckiesSounds;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Where ducks and duckweed appear is in data/duckies/neoforge/biome_modifier. */
@Mod(Duckies.MOD_ID)
public final class DuckiesNeoForge {
    public DuckiesNeoForge(IEventBus bus) {
        bus.addListener(DuckiesNeoForge::register);
        bus.addListener(DuckiesNeoForge::attributes);
        bus.addListener(DuckiesNeoForge::spawnPlacements);
        bus.addListener(DuckiesNeoForge::creativeTabs);
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.SOUND_EVENT, registry -> DuckiesSounds.register(registry::register));
        event.register(Registries.BLOCK, registry -> DuckiesBlocks.register(registry::register));
        event.register(Registries.ENTITY_TYPE, registry -> DuckiesEntities.register(registry::register));
        event.register(Registries.ITEM, registry -> DuckiesItems.register(registry::register));
        event.register(Registries.FEATURE_TYPE, registry -> registry.register(Duckies.id("duckweed"), DuckweedFeature.CODEC));
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(DuckiesEntities.DUCK, Duck.createAttributes().build());
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(DuckiesEntities.DUCK, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Duck::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void creativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == DuckiesItems.NATURAL_BLOCKS) {
            event.accept(DuckiesItems.DUCKWEED);
        } else if (event.getTabKey() == DuckiesItems.SPAWN_EGGS) {
            event.accept(DuckiesItems.DUCK_SPAWN_EGG);
        }
    }
}
