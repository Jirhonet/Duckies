package net.jirho.duckies.init;

import net.jirho.duckies.Duckies;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class DuckiesTags {
    public static final TagKey<Item> DUCK_EDIBLE = TagKey.create(Registries.ITEM,
            Duckies.id("duck_edible"));

    private DuckiesTags() {
    }
}
