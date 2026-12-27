package net.jirho.duckies.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.jirho.duckies.Duckies;
import net.jirho.duckies.client.renderer.DuckRenderState;
import net.jirho.duckies.client.renderer.model.DuckModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class DuckAngryLayer extends RenderLayer<DuckRenderState, DuckModel> {
    private static final Identifier ANGRY_TEXTURE = Duckies.id("textures/item/duck_angry.png");

    public DuckAngryLayer(RenderLayerParent<DuckRenderState, DuckModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, DuckRenderState state, float yRot, float xRot) {
        if (state.isInvisible || state.isTame || !state.isAngry) {
            return;
        }

        renderColoredCutoutModel(this.getParentModel(), ANGRY_TEXTURE, poseStack, collector, light, state, -1, 1);
    }
}
