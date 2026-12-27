package net.jirho.duckies.fabric;

import java.util.function.BiConsumer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.jirho.duckies.Duckies;
import net.jirho.duckies.common.entity.Duck;
import net.jirho.duckies.common.worldgen.DuckweedFeature;
import net.jirho.duckies.init.DuckiesBlocks;
import net.jirho.duckies.init.DuckiesEntities;
import net.jirho.duckies.init.DuckiesItems;
import net.jirho.duckies.init.DuckiesSounds;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;

public final class DuckiesFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        DuckiesSounds.register(into(BuiltInRegistries.SOUND_EVENT));
        DuckiesBlocks.register(into(BuiltInRegistries.BLOCK));
        DuckiesEntities.register(into(BuiltInRegistries.ENTITY_TYPE));
        DuckiesItems.register(into(BuiltInRegistries.ITEM));
        Registry.register(BuiltInRegistries.FEATURE_TYPE, Duckies.id("duckweed"), DuckweedFeature.CODEC);

        FabricDefaultAttributeRegistry.register(DuckiesEntities.DUCK, Duck.createAttributes());
        SpawnPlacements.register(DuckiesEntities.DUCK, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Duck::canSpawn);

        CreativeModeTabEvents.modifyOutputEvent(DuckiesItems.NATURAL_BLOCKS).register(tab -> tab.accept(DuckiesItems.DUCKWEED));
        CreativeModeTabEvents.modifyOutputEvent(DuckiesItems.SPAWN_EGGS).register(tab -> tab.accept(DuckiesItems.DUCK_SPAWN_EGG));

        // NeoForge reads the same from data/duckies/neoforge/biome_modifier.
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.RIVER), MobCategory.CREATURE, DuckiesEntities.DUCK, 20, 2, 7);
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.RIVER), GenerationStep.Decoration.VEGETAL_DECORATION,
                Duckies.key(Registries.PLACED_FEATURE, "duckweed_river"));
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP),
                GenerationStep.Decoration.VEGETAL_DECORATION, Duckies.key(Registries.PLACED_FEATURE, "duckweed_swamp"));
    }

    private static <T> BiConsumer<Identifier, T> into(Registry<T> registry) {
        return (id, value) -> Registry.register(registry, id, value);
    }
}
