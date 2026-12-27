package net.jirho.duckies.client.renderer.model;

import java.util.Map;

import net.jirho.duckies.Duckies;
import net.jirho.duckies.client.renderer.DuckRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class DuckModel extends EntityModel<DuckRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Duckies.id("duck"), "main");
    public static final ModelLayerLocation BABY_LAYER_LOCATION = new ModelLayerLocation(
            Duckies.id("duck_baby"), "main");
    private static final float FALLING_FOOT_SWING_SPEED = 1.75F;

    public final ModelPart head;
    public final ModelPart heldItem;
    private final ModelPart body;
    private final ModelPart feet;
    private final ModelPart leftFoot;
    private final ModelPart rightFoot;

    public DuckModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.heldItem = root.getChild("held_item");
        this.body = root.getChild("body");
        this.feet = root.getChild("feet");
        this.leftFoot = this.feet.getChild("left_foot");
        this.rightFoot = this.feet.getChild("right_foot");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -4.0F, -2.5F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 0).addBox(-2.0F, -1.0F, -4.5F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 19.0F, -2.5F));
        partDefinition.addOrReplaceChild("held_item", CubeListBuilder.create(),
                PartPose.offset(0.0F, 5.5F, -5.0F));
        partDefinition.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 8).addBox(-2.5F, -2.0F, -3.0F, 5.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(16, 3).addBox(-1.5F, -3.0F, 2.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 21.0F, 0.0F));
        PartDefinition feet = partDefinition.addOrReplaceChild("feet", CubeListBuilder.create(),
                PartPose.offset(0.0F, 23.0F, 0.5F));
        feet.addOrReplaceChild("left_foot", CubeListBuilder.create()
                .texOffs(16, 5).addBox(0.0F, 0.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-2.0F, 0.0F, 0.0F));
        feet.addOrReplaceChild("right_foot", CubeListBuilder.create()
                .texOffs(16, 5).addBox(0.0F, 0.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(1.0F, 0.0F, 0.0F));
        return LayerDefinition.create(meshDefinition, 32, 32);
    }

    /** The adult at half its size, with a head that is larger for its body. */
    public static LayerDefinition createBabyBodyLayer() {
        return createBodyLayer().apply(adult -> {
            MeshDefinition baby = new MeshDefinition();
            for (Map.Entry<String, PartDefinition> part : adult.getRoot().getChildren()) {
                boolean onHead = part.getKey().equals("head") || part.getKey().equals("held_item");
                baby.getRoot().addOrReplaceChild(part.getKey(), part.getValue().transformed(pose -> onHead
                        ? pose.translated(0.0F, 9.7F, 1.0F).scaled(0.75F)
                        : pose.translated(0.0F, 24.0F, 0.0F).scaled(0.5F)));
            }
            return baby;
        });
    }

    @Override
    public void setupAnim(DuckRenderState state) {
        // resetPose restores baked adult/baby part poses; do not overwrite with adult coordinates.
        super.setupAnim(state);

        if (state.isSitting) {
            this.body.y += 1.0F;
            this.feet.y += 1.0F;
            this.head.y += 1.0F;
            this.heldItem.y -= 1.0F;
        }

        this.head.xRot = state.xRot * ((float) Math.PI / 180F);
        this.head.yRot = state.yRot * ((float) Math.PI / 180F);

        float footSwing;
        float footSwingAmount;
        if (!state.onGround && !state.isSitting) {
            footSwing = state.ageInTicks * FALLING_FOOT_SWING_SPEED;
            footSwingAmount = 1.0F;
        } else {
            footSwing = state.walkAnimationPos;
            footSwingAmount = state.walkAnimationSpeed;
        }

        this.leftFoot.xRot = Mth.cos(footSwing * 0.6662F) * 1.4F * footSwingAmount;
        this.rightFoot.xRot = Mth.cos(footSwing * 0.6662F + (float) Math.PI) * 1.4F * footSwingAmount;
    }
}
