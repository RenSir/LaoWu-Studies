package com.salvend.oldwustories.cat.client;

import com.salvend.oldwustories.OldWuStories;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 力竭姿态：仍弓背，但头抬起、尾巴垂下，与愤怒姿态一眼可分。
 *
 * <p>姿态全部烘焙在几何里，不走逐帧动画，因此模型只有静帧外观。
 */
@OnlyIn(Dist.CLIENT)
public class RecoveryCatModel extends SalvendCatModel {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(OldWuStories.MOD_ID, "cat_recovery"), "main");

    public RecoveryCatModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CatParts.placeholders(root);
        PartDefinition body = CatParts.body(root, 17.0F, 1.0F, 0.0F, false);
        // 头抬起：俯仰角由愤怒姿态的 0.49 减到 0.08
        CatParts.head(body, -2.0F, -10.0F, 0.08F, -0.15F, -0.12F, false);
        CatParts.tail(body, -2.0F, 7.0F, 0.35F);
        CatParts.legs(body);
        return LayerDefinition.create(mesh, 64, 32);
    }
}
