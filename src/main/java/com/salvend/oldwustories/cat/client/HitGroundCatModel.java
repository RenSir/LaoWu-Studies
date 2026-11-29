package com.salvend.oldwustories.cat.client;

import com.salvend.oldwustories.OldWuStories;
import com.salvend.oldwustories.cat.CatBehavior;
import com.salvend.oldwustories.cat.CatData;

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
 * 撼地掌姿态：躯干拉长伏低、前爪前探，出场时是一记自上而下的拍击。
 *
 * <p>动作由一个一次性时间轴驱动：先抬身蓄力，再猛地压下去出掌，最后收回。
 * 时间轴起点取自实体同步过来的触发 tick，因此服务端出手的瞬间客户端就会开始播。
 */
@OnlyIn(Dist.CLIENT)
public class HitGroundCatModel extends SalvendCatModel {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(OldWuStories.MOD_ID, "cat_hitground"), "main");

    /** 蓄力占整段动作的比例。 */
    private static final float WINDUP_PART = 0.30F;
    /** 出掌占整段动作的比例。 */
    private static final float STRIKE_PART = 0.55F;

    public HitGroundCatModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CatParts.placeholders(root);
        PartDefinition body = CatParts.body(root, 17.0F, 1.0F, 0.0F, true);
        CatParts.head(body, 0.0F, -10.0F, 0.0F, 0.0F, 0.0F, true);
        CatParts.tail(body, -2.0F, 7.0F, 2.6616F);
        CatParts.legsCrouched(body);
        return LayerDefinition.create(mesh, 64, 32);
    }


    @Override
    public void setupAnim(Cat entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        float elapsed = ageInTicks - CatData.getAnimTick(entity);
        if (elapsed < 0.0F || elapsed > CatBehavior.PALM_TICKS) {
            return;
        }
        float progress = elapsed / CatBehavior.PALM_TICKS;

        // 抬身蓄力 → 猛压出掌 → 收回，合成为一条 -1.2 ~ 1.0 的抬降曲线
        float lift;
        if (progress < WINDUP_PART) {
            lift = Mth.sin(progress / WINDUP_PART * Mth.HALF_PI);
        } else if (progress < STRIKE_PART) {
            lift = 1.0F - (progress - WINDUP_PART) / (STRIKE_PART - WINDUP_PART) * 2.2F;
        } else {
            lift = -1.2F + (progress - STRIKE_PART) / (1.0F - STRIKE_PART) * 1.2F;
        }

        this.poseRoot.y -= lift * 1.1F;
        this.poseRoot.xRot += lift * 0.22F;
        this.poseHead.xRot -= lift * 0.30F;
        this.legFrontL.xRot -= lift * 0.85F;
        this.legFrontR.xRot -= lift * 0.85F;
        this.legBackL.xRot += lift * 0.35F;
        this.legBackR.xRot += lift * 0.35F;
    }
}
