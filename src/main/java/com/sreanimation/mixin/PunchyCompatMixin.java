package com.sreanimation.mixin;

import com.sreanimation.anim.Motion;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Punchy（mod id: {@code punchy}）兼容：把五款酒注入它的物品黑名单判断。
 *
 * <p>Punchy 会在第一人称接管手臂与物品渲染（自己的手臂动画 + 取消原版 {@code renderArmWithItem}）。
 * 五款酒的手臂与杯身模型由本模组接管，如果两边都接管就会出现双右臂 / 模型互相覆盖。
 * Punchy 命中黑名单的手会放行原版渲染链，因此这里让 {@code isItemBlacklisted} 对五款酒返回 true，
 * 使本模组的渲染成为唯一实现，无需玩家手动往 punchy 的 itemBlacklist 配置里逐个添加。
 *
 * <p>{@code @Pseudo} + {@code require = 0}：未安装 Punchy（或方法签名变化）时本 Mixin 静默失效，
 * 不构成硬依赖。Punchy 自带的 {@code isItemBlacklistDualHanded} 保持原样，
 * 另一只手持其他物品时 Punchy 仍照常为该手播放动画。
 */
@Pseudo
@Mixin(targets = "punchy.config.PunchyConfig", remap = false)
public class PunchyCompatMixin {

    @Inject(method = "isItemBlacklisted", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void sre$blacklistDrinks(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (Motion.id(stack) >= 0) {
            cir.setReturnValue(true);
        }
    }
}
