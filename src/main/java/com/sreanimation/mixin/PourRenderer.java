package com.sreanimation.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.sreanimation.anim.Pour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemRenderer.class)
abstract class PourRenderer {

    @Inject(method = "getModel(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)Lnet/minecraft/client/resources/model/BakedModel;",
            at = @At("RETURN"), cancellable = true)
    private void sre$entity(ItemStack s, Level world, LivingEntity p, int seed, CallbackInfoReturnable<BakedModel> cir) {
        if (p == null || p.getUseItemRemainingTicks() <= 0) {
            return;
        }
        BakedModel before = cir.getReturnValue();
        BakedModel after = Pour.choose(before, s, p, false);
        if (before != after) {
            cir.setReturnValue(after);
        }
    }

    @ModifyVariable(method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private BakedModel sre$hand(BakedModel original, ItemStack s, ItemDisplayContext mode, boolean left,
                                     PoseStack matrices, MultiBufferSource consumers, int light, int overlay,
                                     BakedModel incoming) {
        return Pour.hand(original, s, mode);
    }
}
