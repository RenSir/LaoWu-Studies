package com.salvend.oldwustories.cat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.salvend.oldwustories.OldWuStories;
import com.salvend.oldwustories.cat.CatData;
import com.salvend.oldwustories.cat.CatState;
import com.salvend.oldwustories.cat.MaodieLogic;

import net.minecraft.client.model.CatModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * 猫的渲染器：按行为状态切换模型，其余时刻沿用原版模型与贴图。
 *
 * <p>四套普通状态模型都由同一份原版猫贴图驱动，因此切换时不需要换贴图；
 * 特殊个体「maodie」有自己的骨架与贴图，单独处理。
 *
 * <p>幼年猫仍走原版模型：状态模型的真实头部挂在 {@code body} 之下，而
 * {@code AgeableListModel} 的幼年渲染会把头部与身体分开缩放，走那条路径会让
 * 头部尺寸与整体位置都偏掉。幼年状态模型需先做几何层级重排才可用。
 */
@OnlyIn(Dist.CLIENT)
public class SalvendCatRenderer extends CatRenderer {

    private static final ResourceLocation MAODIE_TEXTURE =
            new ResourceLocation(OldWuStories.MOD_ID, "textures/entity/maodie.png");
    private static final ResourceLocation MAODIE_HAQI_TEXTURE =
            new ResourceLocation(OldWuStories.MOD_ID, "textures/entity/haqi.png");

    private final AngryCatModel angryModel;
    private final BattleCatModel battleModel;
    private final RecoveryCatModel recoveryModel;
    private final HitGroundCatModel hitGroundModel;
    private final MaodieCatModel maodieModel;

    public SalvendCatRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.angryModel = new AngryCatModel(context.bakeLayer(AngryCatModel.LAYER));
        this.battleModel = new BattleCatModel(context.bakeLayer(BattleCatModel.LAYER));
        this.recoveryModel = new RecoveryCatModel(context.bakeLayer(RecoveryCatModel.LAYER));
        this.hitGroundModel = new HitGroundCatModel(context.bakeLayer(HitGroundCatModel.LAYER));
        this.maodieModel = new MaodieCatModel(context.bakeLayer(MaodieCatModel.LAYER));
    }

    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(AngryCatModel.LAYER, AngryCatModel::createBodyLayer);
        event.registerLayerDefinition(BattleCatModel.LAYER, BattleCatModel::createBodyLayer);
        event.registerLayerDefinition(RecoveryCatModel.LAYER, RecoveryCatModel::createBodyLayer);
        event.registerLayerDefinition(HitGroundCatModel.LAYER, HitGroundCatModel::createBodyLayer);
        event.registerLayerDefinition(MaodieCatModel.LAYER, MaodieCatModel::createBodyLayer);
    }

    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityType.CAT, SalvendCatRenderer::new);
    }

    @Override
    public void render(Cat entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        CatModel<Cat> original = this.model;
        CatModel<Cat> replacement = modelFor(entity);
        if (replacement != null) {
            this.model = replacement;
        }
        try {
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        } finally {
            this.model = original;
        }
    }

    @Override
    public ResourceLocation getTextureLocation(Cat cat) {
        if (MaodieLogic.isMaodie(cat)) {
            return MaodieLogic.isHaqi(cat) ? MAODIE_HAQI_TEXTURE : MAODIE_TEXTURE;
        }
        return super.getTextureLocation(cat);
    }

    @Override
    protected void scale(Cat cat, PoseStack poseStack, float partialTick) {
        super.scale(cat, poseStack, partialTick);
        if (MaodieLogic.isMaodie(cat)) {
            poseStack.scale(MaodieLogic.VISUAL_SCALE, MaodieLogic.VISUAL_SCALE, MaodieLogic.VISUAL_SCALE);
        } else if (CatData.getState(cat) == CatState.FLAT) {
            poseStack.scale(1.15F, 0.20F, 1.15F);
        }
    }

    private CatModel<Cat> modelFor(Cat cat) {
        if (MaodieLogic.isMaodie(cat)) {
            return this.maodieModel;
        }
        if (cat.isBaby()) {
            return null;
        }
        return switch (CatData.getState(cat)) {
            case HISSING, ANGRY, PAIRING -> this.angryModel;
            case BATTLE -> this.battleModel;
            case RECOVERY -> this.recoveryModel;
            case HITGROUND -> this.hitGroundModel;
            default -> null;
        };
    }
}
