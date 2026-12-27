package net.jirho.duckies.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.jirho.duckies.Duckies;
import net.jirho.duckies.client.renderer.DuckRenderState;
import net.jirho.duckies.client.renderer.model.DuckModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;

public class DuckColorLayer extends RenderLayer<DuckRenderState, DuckModel> {
    private static final Identifier COLOR_TEXTURE = Duckies.id("textures/item/duck_color.png");

    public DuckColorLayer(RenderLayerParent<DuckRenderState, DuckModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, DuckRenderState state, float yRot, float xRot) {
        if (state.isInvisible || !state.isTame) {
            return;
        }

        int color = CommonColors.TEXTURE_TINT_COLORS.pick(state.collarColor);
        renderColoredCutoutModel(this.getParentModel(), COLOR_TEXTURE, poseStack, collector, light, state, color, 1);
    }
}
