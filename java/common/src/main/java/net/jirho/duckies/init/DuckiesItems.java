package net.jirho.duckies.init;

import java.util.function.BiConsumer;

import net.jirho.duckies.Duckies;
import net.jirho.duckies.common.item.DuckweedBlockItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class DuckiesItems {
    public static final Item DUCKWEED = new DuckweedBlockItem(DuckiesBlocks.DUCKWEED, new Item.Properties()
            .useBlockDescriptionPrefix()
            .setId(Duckies.key(Registries.ITEM, "duckweed")));
    public static final Item DUCK_SPAWN_EGG = new SpawnEggItem(new Item.Properties()
            .spawns(DuckiesEntities.DUCK)
            .setId(Duckies.key(Registries.ITEM, "duck_spawn_egg")));

    /** The tabs of Minecraft that the items are in. */
    public static final ResourceKey<CreativeModeTab> NATURAL_BLOCKS = tab("natural_blocks");
    public static final ResourceKey<CreativeModeTab> SPAWN_EGGS = tab("spawn_eggs");

    private DuckiesItems() {
    }

    public static void register(BiConsumer<Identifier, Item> registry) {
        registry.accept(Duckies.id("duckweed"), DUCKWEED);
        registry.accept(Duckies.id("duck_spawn_egg"), DUCK_SPAWN_EGG);
    }

    private static ResourceKey<CreativeModeTab> tab(String name) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace(name));
    }
}
