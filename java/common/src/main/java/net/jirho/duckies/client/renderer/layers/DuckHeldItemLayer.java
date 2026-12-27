package net.jirho.duckies.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.jirho.duckies.client.renderer.DuckRenderState;
import net.jirho.duckies.client.renderer.model.DuckModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class DuckHeldItemLayer extends RenderLayer<DuckRenderState, DuckModel> {
    private static final float BLOCKBENCH_ENTITY_HEIGHT = 24.0F;

    public DuckHeldItemLayer(RenderLayerParent<DuckRenderState, DuckModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, DuckRenderState state, float yRot, float xRot) {
        ItemStackRenderState heldItem = state.heldItem;
        if (heldItem.isEmpty()) {
            return;
        }

        poseStack.pushPose();

        DuckModel model = this.getParentModel();
        float heldItemY = BLOCKBENCH_ENTITY_HEIGHT - model.heldItem.y;
        model.head.translateAndRotate(poseStack);
        poseStack.translate(
                (model.heldItem.x - model.head.x) / 16.0F,
                (heldItemY - model.head.y) / 16.0F,
                (model.heldItem.z - model.head.z) / 16.0F);
        poseStack.rotateDegrees(Axis.XP, 90.0F);
        poseStack.rotateDegrees(Axis.ZP, 180.0F);

        heldItem.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
