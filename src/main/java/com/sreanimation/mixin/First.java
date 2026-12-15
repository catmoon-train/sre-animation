package com.sreanimation.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import com.sreanimation.anim.Grip;
import com.sreanimation.anim.Motion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
abstract class First {

    @Inject(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void sre$grip(LivingEntity player, ItemStack item, ItemDisplayContext mode, boolean left,
                               PoseStack matrices, MultiBufferSource consumers, int light, CallbackInfo ci) {
        Grip.draw(player, item, mode, matrices, consumers, light);
    }

    @Unique
    private long sre$start;
    @Unique
    private boolean sre$held;
    @Unique
    private int sre$last = -1;

    @Inject(method = "applyEatTransform(Lcom/mojang/blaze3d/vertex/PoseStack;FLnet/minecraft/world/entity/HumanoidArm;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)V",
            at = @At("HEAD"), cancellable = true)
    private void sre$drink(PoseStack m, float delta, HumanoidArm arm, ItemStack item, Player player, CallbackInfo ci) {
        int k = Motion.id(item);
        if (k < 0 || player.getUseItemRemainingTicks() <= 0 || Motion.id(player.getUseItem()) != k) {
            return;
        }
        Motion.first(k, false, Motion.time(player, delta), arm == HumanoidArm.RIGHT, m);
        ci.cancel();
    }

    @Inject(method = "renderArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0,
                    shift = At.Shift.AFTER))
    private void sre$look(AbstractClientPlayer p, float delta, float pitch, InteractionHand hand, float swing,
                               ItemStack item, float equip, PoseStack m, MultiBufferSource c, int light, CallbackInfo ci) {
        int k = Motion.id(item);
        if (k >= 0) {
            m.translate(0f, .10f, -.020f);
        }
        if (hand != InteractionHand.MAIN_HAND) {
            return;
        }
        if (k >= 0) {
            Motion.log("First-person hand active");
        }
        boolean held = p.isShiftKeyDown();
        long now = System.nanoTime();
        if (k < 0 || p.getUseItemRemainingTicks() > 0) {
            sre$start = 0;
        } else if (held && (!sre$held || sre$last != k)) {
            sre$start = now;
        } else if (sre$last != k) {
            sre$start = 0;
        }
        sre$held = held;
        sre$last = k;
        if (k < 0 || sre$start == 0) {
            return;
        }
        float time = (now - sre$start) * 1e-9f;
        if (time >= 1.6f) {
            sre$start = 0;
            return;
        }
        Motion.first(k, true, time, p.getMainArm() == HumanoidArm.RIGHT, m);
    }
}
