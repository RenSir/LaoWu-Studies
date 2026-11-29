package com.salvend.oldwustories.cat.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * 各状态模型共用的几何拼装。
 *
 * <p>坐标以「身体不旋转、直接挂在根下」为基准，姿态差异由各模型传入的身体
 * 位移与倾角决定。所有立方体共用 64×32 的原版猫贴图布局，因此不需要额外贴图。
 */
final class CatParts {

    /**
     * 补齐原版猫模型要求存在、但状态模型里不直接使用的占位部件。
     *
     * <p>原版猫模型的构造器会按名字取 {@code head}、{@code body}、{@code tail1}、
     * {@code tail2} 与四条腿，缺一个就会抛异常；状态模型把这些名字先占位补上，
     * 真正的几何挂在 {@code body} 之下，与占用名的空部件互不干扰。
     */
    static void placeholders(PartDefinition root) {
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 15.0F, -9.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 12.0F, -10.0F, 1.5708F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail1", CubeListBuilder.create(), PartPose.offset(0.0F, 15.0F, 8.0F));
        root.addOrReplaceChild("tail2", CubeListBuilder.create(), PartPose.offset(0.0F, 20.0F, 14.0F));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create(), PartPose.offset(1.1F, 18.0F, 5.0F));
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create(), PartPose.offset(-1.1F, 18.0F, 5.0F));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create(), PartPose.offset(1.2F, 14.1F, -5.0F));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create(), PartPose.offset(-1.2F, 14.1F, -5.0F));
    }

    /**
     * 躯干：由三段立方体拼出的弓背轮廓。
     *
     * @param longBack {@code true} 时用拉长的单段躯干，用于撼地掌的伏身姿态
     */
    static PartDefinition body(PartDefinition root, float y, float z, float zRot, boolean longBack) {
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, y, z, 0.0F, 0.0F, zRot));

        if (longBack) {
            PartDefinition belly = body.addOrReplaceChild("belly", CubeListBuilder.create(),
                    PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
            belly.addOrReplaceChild("body_r1",
                    CubeListBuilder.create().texOffs(20, 0).addBox(-2.0F, -15.0F, -2.0F, 4.0F, 16.0F, 6.0F,
                            new CubeDeformation(0.0F)),
                    PartPose.offsetAndRotation(0.0F, 7.0F, -1.0F, 0.2182F, 0.0F, 0.0F));
            return body;
        }

        PartDefinition belly = body.addOrReplaceChild("belly",
                CubeListBuilder.create().texOffs(20, 5).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 6.0F, 6.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
        belly.addOrReplaceChild("body3_r1",
                CubeListBuilder.create().texOffs(20, 11).addBox(-3.0F, -5.0F, -1.0F, 4.0F, 5.0F, 6.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.0F, 6.0F, -1.0F, -0.4363F, 0.0F, 0.0F));
        belly.addOrReplaceChild("body1_r1",
                CubeListBuilder.create().texOffs(20, 0).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 7.0F, 6.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -2.0F, 2.0F, 0.3054F, 0.0F, 0.0F));
        return body;
    }

    /** 头：带耳朵与鼻梁；{@code lowNose} 用于伏身姿态的更薄鼻梁。 */
    static PartDefinition head(PartDefinition body, float y, float z, float xRot, float yRot, float zRot,
                               boolean lowNose) {
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, -2.0F, -3.0F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 24).addBox(-1.5F, -0.0156F, -4.0F, 3.0F, lowNose ? 1.0F : 2.0F, 2.0F,
                                new CubeDeformation(0.0F))
                        .texOffs(0, 10).addBox(-2.0F, -3.0F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(6, 10).addBox(1.0F, -3.0F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, y, z, xRot, yRot, zRot));
        if (lowNose) {
            head.addOrReplaceChild("head_r1",
                    CubeListBuilder.create().texOffs(0, 25).addBox(-1.5F, -0.5F, -1.0F, 3.0F, 1.0F, 2.0F,
                            new CubeDeformation(0.0F)),
                    PartPose.offsetAndRotation(0.0F, 1.4844F, -3.0F, 0.5236F, 0.0F, 0.0F));
        }
        return head;
    }

    /** 两段式尾巴，{@code xRot} 控制整体抬起的角度。 */
    static void tail(PartDefinition body, float y, float z, float xRot) {
        PartDefinition tail1 = body.addOrReplaceChild("tail1",
                CubeListBuilder.create().texOffs(0, 15).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, y, z, xRot, 0.0F, 0.0F));
        tail1.addOrReplaceChild("tail2",
                CubeListBuilder.create().texOffs(4, 15).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
    }

    /** 直立支撑的四条腿，用于站立与弓背姿态。 */
    static void legs(PartDefinition body) {
        body.addOrReplaceChild("backLegL",
                CubeListBuilder.create().texOffs(8, 13).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(1.1F, 1.0F, 5.0F));
        body.addOrReplaceChild("backLegR",
                CubeListBuilder.create().texOffs(8, 13).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(-1.1F, 1.0F, 5.0F));
        body.addOrReplaceChild("frontLegL",
                CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 10.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(1.2F, -3.0F, -5.0F));
        body.addOrReplaceChild("frontLegR",
                CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 10.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(-1.2F, -3.0F, -5.0F));
    }

    /** 伏身出掌姿态的四条腿：前爪抬起前探，后腿蹬地。 */
    static void legsCrouched(PartDefinition body) {
        PartDefinition backLegL = body.addOrReplaceChild("backLegL", CubeListBuilder.create(),
                PartPose.offset(1.1F, 1.0F, 6.0F));
        backLegL.addOrReplaceChild("backLegL_r1",
                CubeListBuilder.create().texOffs(8, 13).addBox(0.1F, -6.0F, 6.0F, 2.0F, 6.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.9F, 8.0F, -3.0F, 0.1983F, 0.0916F, -0.4272F));

        PartDefinition backLegR = body.addOrReplaceChild("backLegR", CubeListBuilder.create(),
                PartPose.offset(-1.1F, 1.0F, 6.0F));
        backLegR.addOrReplaceChild("backLegR_r1",
                CubeListBuilder.create().texOffs(8, 13).addBox(-2.1F, -6.0F, 6.0F, 2.0F, 6.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-1.9F, 8.0F, -3.0F, 0.1983F, -0.0916F, 0.4272F));

        PartDefinition frontLegL = body.addOrReplaceChild("frontLegL", CubeListBuilder.create(),
                PartPose.offset(1.2F, -3.0F, -5.0F));
        frontLegL.addOrReplaceChild("frontLegL_r1",
                CubeListBuilder.create().texOffs(40, 0).addBox(0.2F, -10.2F, -5.0F, 2.0F, 10.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.8F, 13.0F, -8.0F, -1.0036F, 0.0F, -0.6109F));

        PartDefinition frontLegR = body.addOrReplaceChild("frontLegR", CubeListBuilder.create(),
                PartPose.offset(-1.2F, -3.0F, -5.0F));
        frontLegR.addOrReplaceChild("frontLegR_r1",
                CubeListBuilder.create().texOffs(40, 0).addBox(-2.2F, -10.2F, -5.0F, 2.0F, 10.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.8F, 13.0F, -8.0F, -1.0036F, 0.0F, 0.6109F));
    }

    private CatParts() {}
}
