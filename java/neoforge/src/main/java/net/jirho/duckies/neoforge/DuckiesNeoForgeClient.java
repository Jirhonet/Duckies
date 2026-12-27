package net.jirho.duckies.neoforge;

import java.util.List;

import net.jirho.duckies.Duckies;
import net.jirho.duckies.client.renderer.DuckRenderer;
import net.jirho.duckies.client.renderer.model.DuckModel;
import net.jirho.duckies.common.entity.Duck;
import net.jirho.duckies.init.DuckiesBlocks;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = Duckies.MOD_ID, dist = Dist.CLIENT)
public final class DuckiesNeoForgeClient {
    public DuckiesNeoForgeClient(IEventBus bus) {
        bus.addListener(DuckiesNeoForgeClient::renderers);
        bus.addListener(DuckiesNeoForgeClient::models);
        bus.addListener(DuckiesNeoForgeClient::blockColors);
    }

    private static void renderers(RegisterEvent event) {
        EntityRendererProvider<Duck> duck = DuckRenderer::new;
        event.register(ClientRegistries.ENTITY_RENDERER, registry -> registry.register(Duckies.id("duck"), duck));
    }

    private static void models(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DuckModel.LAYER_LOCATION, DuckModel::createBodyLayer);
        event.registerLayerDefinition(DuckModel.BABY_LAYER_LOCATION, DuckModel::createBabyBodyLayer);
    }

    private static void blockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(BlockTintSources.foliage()), DuckiesBlocks.DUCKWEED);
    }
}
