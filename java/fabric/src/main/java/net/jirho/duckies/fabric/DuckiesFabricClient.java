package net.jirho.duckies.fabric;

import java.util.List;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.jirho.duckies.client.renderer.DuckRenderer;
import net.jirho.duckies.client.renderer.model.DuckModel;
import net.jirho.duckies.init.DuckiesBlocks;
import net.jirho.duckies.init.DuckiesEntities;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;

public final class DuckiesFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(DuckModel.LAYER_LOCATION, DuckModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(DuckModel.BABY_LAYER_LOCATION, DuckModel::createBabyBodyLayer);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, DuckiesEntities.DUCK, DuckRenderer::new);
        BlockColorRegistry.register(List.of(BlockTintSources.foliage()), DuckiesBlocks.DUCKWEED);
    }
}
