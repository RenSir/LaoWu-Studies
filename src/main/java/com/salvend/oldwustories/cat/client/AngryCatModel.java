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
 * 愤怒姿态：弓背压低、头部前伸下压、尾巴竖起。
 *
 * <p>姿态全部烘焙在几何里，不走逐帧动画，因此模型只有静帧外观。
 */
@OnlyIn(Dist.CLIENT)
public class AngryCatModel extends SalvendCatModel {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(OldWuStories.MOD_ID, "cat_angry"), "main");

    public AngryCatModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CatParts.placeholders(root);
        PartDefinition body = CatParts.body(root, 17.0F, 1.0F, 0.0F, false);
        CatParts.head(body, -2.0F, -10.0F, 0.4914F, -0.2117F, -0.3793F, false);
        CatParts.tail(body, -2.0F, 7.0F, 0.7854F);
        CatParts.legs(body);
        return LayerDefinition.create(mesh, 64, 32);
    }

}
