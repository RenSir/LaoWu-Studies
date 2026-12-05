package com.salvend.oldwustories.cat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.salvend.oldwustories.OldWuStories;
import com.salvend.oldwustories.cat.FamousCatVariants;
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
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cat;
import net.minecraftforge.client.event.EntityRenderersEvent;

final class FamousCatAccessoryLayer extends RenderLayer<Cat, CatModel<Cat>> {
    private static final ModelLayerLocation COLLAR_LAYER = layer("chouju_collar");
    private static final ModelLayerLocation HAT_LAYER = layer("dakaimen_hat");
    private static final ResourceLocation COLLAR_TEXTURE = texture("chouju");
    private static final ResourceLocation HAT_TEXTURE = texture("dakaimen");

    private final SalvendCatRenderer renderer;
    private final ModelPart collar;
    private final ModelPart hat;

    FamousCatAccessoryLayer(SalvendCatRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.renderer = renderer;
        this.collar = context.bakeLayer(COLLAR_LAYER);
        this.hat = context.bakeLayer(HAT_LAYER);
    }

    static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(COLLAR_LAYER, FamousCatAccessoryLayer::createCollar);
        event.registerLayerDefinition(HAT_LAYER, FamousCatAccessoryLayer::createHat);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, Cat cat, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        if (cat.isInvisible() || MaodieLogic.isMaodie(cat)) {
            return;
        }
        ModelPart accessory;
        ResourceLocation texture;
        if (cat.getVariant() == FamousCatVariants.CHOUJU.get()) {
            accessory = collar;
            texture = COLLAR_TEXTURE;
        } else if (cat.getVariant() == FamousCatVariants.DAKAIMEN.get()) {
            accessory = hat;
            texture = HAT_TEXTURE;
        } else {
            return;
        }
        pose.pushPose();
        renderer.applyHeadTransform(pose);
        accessory.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light,
                OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    private static LayerDefinition createCollar() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        box(root, "bottom", 0, -2.65F, 1.95F, 1.05F, 5.30F, 0.50F, 0.75F);
        box(root, "right", 12, -2.65F, -1.78F, 1.05F, 0.37F, 3.73F, 0.75F);
        box(root, "left", 16, 2.28F, -1.78F, 1.05F, 0.37F, 3.73F, 0.75F);
        box(root, "top", 20, -2.65F, -2.18F, 1.05F, 5.30F, 0.40F, 0.75F);
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static LayerDefinition createHat() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        box(root, "crown", 0, -2.36F, -3.52F, -2.54F, 4.72F, 1.18F, 4.40F);
        box(root, "band", 18, -2.63F, -2.65F, -2.87F, 5.26F, 0.96F, 4.97F);
        box(root, "right_flap", 38, -2.76F, -1.75F, -1.70F, 0.72F, 2.40F, 2.75F);
        box(root, "left_flap", 46, 2.04F, -1.75F, -1.70F, 0.72F, 2.40F, 2.75F);
        box(root, "right_tie", 54, -2.61F, 0.61F, -0.92F, 0.29F, 1.15F, 0.45F);
        box(root, "left_tie", 58, 2.32F, 0.61F, -0.92F, 0.29F, 1.15F, 0.45F);
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static void box(PartDefinition root, String name, int u, float x, float y, float z,
                            float width, float height, float depth) {
        int w = Math.max(1, Math.round(width));
        int h = Math.max(1, Math.round(height));
        int d = Math.max(1, Math.round(depth));
        float dx = (width - w) / 2;
        float dy = (height - h) / 2;
        float dz = (depth - d) / 2;
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, 0)
                .addBox(x + dx, y + dy, z + dz, w, h, d, new CubeDeformation(dx, dy, dz)), PartPose.ZERO);
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(new ResourceLocation(OldWuStories.MOD_ID, name), "main");
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(OldWuStories.MOD_ID, "textures/entity/cat/" + name + "_accessory.png");
    }
}
