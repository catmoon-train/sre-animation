package com.sreanimation.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sreanimation.client.CocktailClientState;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 鸡尾酒饮用期间接管第一人称主手渲染。 */
@Mixin(value = ItemInHandRenderer.class, priority = 600)
public class ItemInHandRendererMixin {

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void sreAnimation$renderCocktail(AbstractClientPlayer player, float partialTick, float pitch,
                                             InteractionHand hand, float swingProgress, ItemStack stack,
                                             float equippedProgress, PoseStack poseStack,
                                             MultiBufferSource bufferSource, int packedLight,
                                             CallbackInfo ci) {
        if (hand != InteractionHand.MAIN_HAND || !CocktailClientState.shouldRender()) {
            return;
        }
        CocktailClientState.render(poseStack, bufferSource, packedLight, partialTick);
        ci.cancel();
    }
}
