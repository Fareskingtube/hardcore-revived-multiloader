package io.github.fareskingtube.hardcore_revived.mixin;

import io.github.fareskingtube.hardcore_revived.item.custom.HeartExtractorItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class MixinHumanoidModel {
    @Shadow
    @Final
    public ModelPart rightArm;

    @Shadow
    @Final
    public ModelPart leftArm;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void setupAnimMixin(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!entity.isUsingItem()) return;
        if (!(entity.getUseItem().getItem() instanceof HeartExtractorItem)) return;

        HumanoidArm arm = entity.getUsedItemHand() == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();

        ModelPart part = arm == HumanoidArm.RIGHT ? this.rightArm : this.leftArm;
        float ticks = entity.getTicksUsingItem();
        float raise = Math.min(ticks / 10.0F, 1.0F);

        float target = -110.0F * Mth.DEG_TO_RAD;

        part.xRot = Mth.lerp(raise, part.xRot, target);
        part.yRot = Mth.lerp(raise, part.yRot, 0.0F);
        part.zRot = Mth.lerp(raise, part.zRot, 0.0F);
    }
}