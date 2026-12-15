package com.sreanimation.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.sreanimation.anim.Grip;
import com.sreanimation.anim.Motion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
abstract class Arms {

    @Shadow
    @Final
    public ModelPart rightArm;

    @Shadow
    @Final
    public ModelPart leftArm;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void sre$raise(LivingEntity p, float swing, float amp, float age, float yaw, float head, CallbackInfo ci) {
        if (!(p instanceof Player) || p.getUseItemRemainingTicks() <= 0 || Grip.active()) {
            return;
        }
        int k = Motion.id(p.getUseItem());
        if (k < 0) {
            return;
        }
        Motion.log("Third-person drink active");
        boolean right = (p.getMainArm() == HumanoidArm.RIGHT) == (p.getUsedItemHand() == InteractionHand.MAIN_HAND);
        ModelPart arm = right ? rightArm : leftArm;
        float t = Motion.time(p, age - (float) Math.floor(age));
        float power = Math.min(1f, Math.min(t * 4, (2 - t) * 4));
        float s = right ? 1 : -1;
        arm.xRot = Motion.arm(k, t, 0) + power * Math.clamp(head, -30f, 30f) * .009f + arm.xRot * (1 - power);
        arm.yRot = s * Motion.arm(k, t, 1) + arm.yRot * (1 - power);
        arm.zRot = s * Motion.arm(k, t, 2) + arm.zRot * (1 - power);
    }
}
