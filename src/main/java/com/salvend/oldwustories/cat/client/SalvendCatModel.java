package com.salvend.oldwustories.cat.client;

import net.minecraft.client.model.CatModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Cat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 状态模型的公共骨架。
 *
 * <p>真正的几何挂在 {@code body} 之下，而原版猫模型构造器按名字索取的
 * {@code head}／{@code tail1}／四条腿在根层用空部件占位。这样既满足父类构造，
 * 又让状态姿态可以整体挂在 {@code body} 上统一倾斜。
 *
 * <p>每帧开头把姿态复位到烘焙时的初始值，再叠加动态；否则姿态会在帧间累加。
 */
@OnlyIn(Dist.CLIENT)
public abstract class SalvendCatModel extends CatModel<Cat> {

    protected final ModelPart poseRoot;
    protected final ModelPart poseHead;
    protected final ModelPart poseTail1;
    protected final ModelPart poseTail2;
    protected final ModelPart legBackL;
    protected final ModelPart legBackR;
    protected final ModelPart legFrontL;
    protected final ModelPart legFrontR;

    protected SalvendCatModel(ModelPart root) {
        super(root);
        this.poseRoot = root.getChild("body");
        this.poseHead = this.poseRoot.getChild("head");
        this.poseTail1 = this.poseRoot.getChild("tail1");
        this.poseTail2 = this.poseTail1.getChild("tail2");
        this.legBackL = this.poseRoot.getChild("backLegL");
        this.legBackR = this.poseRoot.getChild("backLegR");
        this.legFrontL = this.poseRoot.getChild("frontLegL");
        this.legFrontR = this.poseRoot.getChild("frontLegR");
    }

    protected void resetPose() {
        this.poseRoot.loadPose(this.poseRoot.getInitialPose());
        this.poseHead.loadPose(this.poseHead.getInitialPose());
        this.poseTail1.loadPose(this.poseTail1.getInitialPose());
        this.poseTail2.loadPose(this.poseTail2.getInitialPose());
        this.legBackL.loadPose(this.legBackL.getInitialPose());
        this.legBackR.loadPose(this.legBackR.getInitialPose());
        this.legFrontL.loadPose(this.legFrontL.getInitialPose());
        this.legFrontR.loadPose(this.legFrontR.getInitialPose());
    }

    @Override
    public void setupAnim(Cat entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        resetPose();
    }

    /** 尾巴的左右摆动，几个状态共用。 */
    protected void swayTail(float ageInTicks, float amplitude, float speed) {
        this.poseTail1.zRot += Mth.sin(ageInTicks * speed) * amplitude;
        this.poseTail2.zRot += Mth.sin(ageInTicks * speed + 0.5F) * amplitude;
    }

    /** 四腿的细碎踩踏，用于表现站不稳的对峙感。 */
    protected void shuffleLegs(float ageInTicks, float amplitude) {
        this.legFrontL.xRot += Mth.sin(ageInTicks * 0.3F) * amplitude;
        this.legFrontR.xRot += Mth.sin(ageInTicks * 0.3F + (float) Math.PI) * amplitude;
        this.legBackL.xRot += Mth.sin(ageInTicks * 0.3F + (float) Math.PI) * amplitude;
        this.legBackR.xRot += Mth.sin(ageInTicks * 0.3F) * amplitude;
    }
}
