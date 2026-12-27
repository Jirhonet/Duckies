package net.jirho.duckies.init;

import java.util.function.BiConsumer;

import net.jirho.duckies.Duckies;
import net.jirho.duckies.common.block.DuckweedBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Touch this and the other classes with content only once their registry is open: that is when the content is made. */
public final class DuckiesBlocks {
    public static final Block DUCKWEED = new DuckweedBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.POPPED)
            .noCollision()
            .instabreak()
            .sound(BlockSoundSets.GRASS)
            .setId(Duckies.key(Registries.BLOCK, "duckweed")));

    private DuckiesBlocks() {
    }

    public static void register(BiConsumer<Identifier, Block> registry) {
        registry.accept(Duckies.id("duckweed"), DUCKWEED);
    }
}
