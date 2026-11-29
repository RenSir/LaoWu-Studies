package com.salvend.oldwustories.cat.client;

import com.salvend.oldwustories.OldWuStories;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Cat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 缠斗姿态：整个身体侧翻倾倒，表现两只猫滚作一团的扭打。
 *
 * <p>倾斜角烘焙在身体上，动态只做四肢乱蹬与尾巴甩动。
 */
@OnlyIn(Dist.CLIENT)
public class BattleCatModel extends SalvendCatModel {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(OldWuStories.MOD_ID, "cat_battle"), "main");

    public BattleCatModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CatParts.placeholders(root);
        PartDefinition body = CatParts.body(root, 21.0F, 1.0F, -1.4399F, false);
        CatParts.head(body, -2.0F, -10.0F, 0.4914F, -0.2117F, -0.3793F, false);
        CatParts.tail(body, -2.0F, 7.0F, 0.7854F);
        CatParts.legs(body);
        return LayerDefinition.create(mesh, 64, 32);
    }


    @Override
    public void setupAnim(Cat entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        // 翻滚中持续扭动，幅度比其它状态大
        this.poseRoot.zRot += Mth.sin(ageInTicks * 0.5F) * 0.28F;
        this.poseRoot.xRot += Mth.sin(ageInTicks * 0.7F + 1.0F) * 0.16F;
        this.poseHead.xRot += Mth.sin(ageInTicks * 0.9F) * 0.18F;
        this.poseHead.yRot += Mth.sin(ageInTicks * 0.6F) * 0.14F;
        swayTail(ageInTicks, 0.22F, 0.9F);
        shuffleLegs(ageInTicks, 0.35F);
    }
}
