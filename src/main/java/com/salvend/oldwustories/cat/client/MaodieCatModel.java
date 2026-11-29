package com.salvend.oldwustories.cat.client;

import com.google.common.collect.ImmutableList;
import com.salvend.oldwustories.OldWuStories;
import com.salvend.oldwustories.cat.CatData;
import com.salvend.oldwustories.cat.MaodieLogic;

import net.minecraft.client.model.CatModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Cat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 特殊个体「maodie」的专属模型。
 *
 * <p>骨架与普通猫完全不同（直立、双臂、长尾），因此不复用状态模型的公共骨架，
 * 只借用原版猫模型类的构造要求：根层补齐占位部件后，真正的骨架挂在 {@code bone} 下。
 *
 * <p>狂暴时整体轻微摇晃，攻击瞬间双臂挥下，动作由服务端同步过来的触发 tick 驱动。
 */
@OnlyIn(Dist.CLIENT)
public class MaodieCatModel extends CatModel<Cat> {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(OldWuStories.MOD_ID, "cat_maodie"), "main");

    private final ModelPart bone;
    private final ModelPart lowerBody;
    private final ModelPart handR;

    public MaodieCatModel(ModelPart root) {
        super(root);
        this.bone = root.getChild("bone");
        this.lowerBody = this.bone.getChild("bone2");
        this.handR = this.bone.getChild("handR");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CatParts.placeholders(root);

        PartDefinition bone = root.addOrReplaceChild("bone", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));

        bone.addOrReplaceChild("body_r1",
                CubeListBuilder.create().texOffs(16, 11).addBox(-3.0F, -10.0F, -1.0F, 4.0F, 10.0F, 4.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.0F, -1.0F, -4.0F, -0.4363F, 0.0F, 0.0F));

        bone.addOrReplaceChild("bone2",
                CubeListBuilder.create().texOffs(0, 25).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(-1.0F, 0.0F, 5.0F));

        PartDefinition legLeft = bone.addOrReplaceChild("leg_L",
                CubeListBuilder.create().texOffs(14, 12).addBox(-3.0F, -1.0F, -1.0F, 1.0F, 1.0F, 5.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        legLeft.addOrReplaceChild("leg_r1",
                CubeListBuilder.create().texOffs(20, 16).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.0F, 0.0F, -2.0F, -0.48F, 0.0F, 0.0F));

        PartDefinition legRight = bone.addOrReplaceChild("leg_R",
                CubeListBuilder.create().texOffs(0, 0).addBox(2.0F, -1.0F, -1.0F, 1.0F, 1.0F, 5.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        legRight.addOrReplaceChild("leg_r2",
                CubeListBuilder.create().texOffs(13, 11).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.0F, 0.0F, -2.0F, -0.48F, 0.0F, 0.0F));

        PartDefinition tail = bone.addOrReplaceChild("tail", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        tail.addOrReplaceChild("cube_r1",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -1.0F, -1.0F, 1.0F, 1.0F, 8.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-5.0F, 0.0F, -4.0F, 0.0F, 0.2182F, 0.0F));
        tail.addOrReplaceChild("cube_r2",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -1.0F, -1.0F, 1.0F, 1.0F, 6.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.0F, 0.0F, -5.0F, 0.0F, 1.8326F, 0.0F));
        tail.addOrReplaceChild("cube_r3",
                CubeListBuilder.create().texOffs(1, 0).addBox(0.0F, -1.0F, -1.0F, 1.0F, 1.0F, 4.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -1.0F, -6.0F, 0.6981F, 0.0F, 0.0F));

        PartDefinition handRight = bone.addOrReplaceChild("handR", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        handRight.addOrReplaceChild("cube_r4",
                CubeListBuilder.create().texOffs(14, 13).addBox(0.0F, -3.0F, -1.0F, 1.0F, 3.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-3.0F, -5.0F, 2.0F, 0.0F, 0.0F, 0.2182F));
        handRight.addOrReplaceChild("cube_r5",
                CubeListBuilder.create().texOffs(19, 22).addBox(0.0F, -5.0F, -1.0F, 1.0F, 5.0F, 1.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.0F, 0.0F, 4.0F, 0.3442F, 0.0594F, -0.1642F));

        PartDefinition handLeft = bone.addOrReplaceChild("handL", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        handLeft.addOrReplaceChild("cube_r6",
                CubeListBuilder.create().texOffs(20, 14).addBox(-1.0F, -3.0F, -1.0F, 1.0F, 3.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(3.0F, -5.0F, 2.0F, 0.0F, 0.0F, -0.2182F));
        handLeft.addOrReplaceChild("cube_r7",
                CubeListBuilder.create().texOffs(13, 20).addBox(0.0F, -5.0F, -1.0F, 1.0F, 5.0F, 1.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.0F, 0.0F, 4.0F, 0.3442F, -0.0594F, 0.1642F));

        bone.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(15, 24).addBox(-2.0F, -13.0F, 0.0F, 4.0F, 4.0F, 4.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of();
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.bone);
    }

    @Override
    public void setupAnim(Cat entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.bone.getAllParts().forEach(ModelPart::resetPose);

        if (MaodieLogic.isRaging(entity)) {
            animateOrbit(ageInTicks);
        }

        int animTick = CatData.getAnimTick(entity);
        float elapsed = (ageInTicks - animTick) / 20.0F;
        if (animTick > 0 && elapsed >= 0.0F && elapsed < 0.5F) {
            animateAttack(elapsed);
        }
    }

    private static final float[] ATTACK_TIMES = {0.0F, 0.125F, 0.4167F, 0.5F};
    private static final float[][] ARM_ROTATION = {
            {0.0F, 0.0F, 0.0F},
            {8.3954F, -33.3955F, 42.7544F},
            {81.1216F, -34.2638F, 8.5652F},
            {0.0F, 0.0F, 0.0F}
    };
    private static final float[][] ARM_OFFSET = {
            {0.0F, 0.0F, 0.0F},
            {-6.0F, 1.0F, 2.0F},
            {-5.0F, 5.0F, 9.0F},
            {0.0F, 0.0F, 0.0F}
    };
    private static final float[] ORBIT_X = {19.0F, 13.4F, 0.0F, -13.4F, -19.0F, -13.4F, 0.0F, 13.4F, 19.0F};
    private static final float[] ORBIT_Z = {0.0F, 13.4F, 19.0F, 13.4F, 0.0F, -13.4F, -19.0F, -13.4F, 0.0F};

    private void animateAttack(float elapsed) {
        int start = elapsed < ATTACK_TIMES[1] ? 0 : elapsed < ATTACK_TIMES[2] ? 1 : 2;
        int end = start + 1;
        float progress = (elapsed - ATTACK_TIMES[start]) / (ATTACK_TIMES[end] - ATTACK_TIMES[start]);
        float[] from = ARM_ROTATION[start];
        float[] to = ARM_ROTATION[end];
        this.handR.xRot += Mth.lerp(progress, from[0], to[0]) * Mth.DEG_TO_RAD;
        this.handR.yRot += Mth.lerp(progress, from[1], to[1]) * Mth.DEG_TO_RAD;
        this.handR.zRot += Mth.lerp(progress, from[2], to[2]) * Mth.DEG_TO_RAD;

        from = ARM_OFFSET[start];
        to = ARM_OFFSET[end];
        this.handR.x += Mth.lerp(progress, from[0], to[0]);
        this.handR.y -= Mth.lerp(progress, from[1], to[1]);
        this.handR.z += Mth.lerp(progress, from[2], to[2]);
    }

    private void animateOrbit(float ageInTicks) {
        float frame = (ageInTicks % 80.0F) / 10.0F;
        int start = (int) frame;
        float progress = frame - start;
        this.lowerBody.x += interpolateOrbit(ORBIT_X, start, progress);
        this.lowerBody.z += interpolateOrbit(ORBIT_Z, start, progress);
        this.lowerBody.yRot += frame * 45.0F * Mth.DEG_TO_RAD;
    }

    private static float interpolateOrbit(float[] frames, int start, float progress) {
        int end = start + 1;
        return Mth.catmullrom(progress, frames[Math.max(0, start - 1)], frames[start],
                frames[end], frames[Math.min(frames.length - 1, end + 1)]);
    }
}
