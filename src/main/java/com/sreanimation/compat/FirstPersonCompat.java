package com.sreanimation.compat;

import com.sreanimation.anim.Motion;
import com.sreanimation.mixin.ItemInHandRendererAccessor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * First-person Model 兼容处理（做法与 realisticdining 相同）。
 *
 * <p>五款酒的第一人称手臂与杯身是按原版第一人称渲染链定位的，First-person Model 会把第一人称
 * 换成玩家身体渲染，两者叠加会出现多余手臂 / 错位。因此在“第一人称 + 手持或正在喝这几款酒”时
 * 临时调用 {@code FirstPersonAPI.setEnabled(false)} 走原版第一人称，其余情况恢复原状态。
 *
 * <p>从开启切到关闭时，通过 {@link ItemInHandRendererAccessor} 给主手物品做一次假的 reequip，
 * 让手臂上抬动画自然过渡，而不是瞬间跳变。
 */
public final class FirstPersonCompat {

    private static boolean forcedVanilla;
    private static boolean previousEnabled;

    private FirstPersonCompat() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(FirstPersonCompat::onClientTick);
        ClientPlayConnectionEvents.DISCONNECT.register((listener, minecraft) -> restore());
    }

    private static void onClientTick(Minecraft mc) {
        if (mc.player == null || mc.level == null || !mc.options.getCameraType().isFirstPerson()) {
            restore();
            return;
        }
        if (!FirstPersonModApi.findApi()) {
            return;
        }
        if (holdsDrink(mc.player)) {
            forceVanilla(mc);
        } else {
            restore();
        }
    }

    /** 主手 / 副手 / 正在饮用中的物品是否为五款酒之一。 */
    private static boolean holdsDrink(Player player) {
        if (Motion.id(player.getMainHandItem()) >= 0) {
            return true;
        }
        if (Motion.id(player.getOffhandItem()) >= 0) {
            return true;
        }
        return player.getUseItemRemainingTicks() > 0 && Motion.id(player.getUseItem()) >= 0;
    }

    private static void forceVanilla(Minecraft mc) {
        if (!forcedVanilla) {
            previousEnabled = FirstPersonModApi.isEnabled();
            forcedVanilla = true;
            if (previousEnabled) {
                playFakeReequip(mc);
                Motion.log("First-person Model temporarily disabled (drink in hand)");
            }
        }
        FirstPersonModApi.setEnabled(false);
    }

    private static void restore() {
        if (!forcedVanilla) {
            return;
        }
        forcedVanilla = false;
        if (FirstPersonModApi.findApi()) {
            FirstPersonModApi.setEnabled(previousEnabled);
        }
        Motion.log("First-person Model restored");
    }

    /** 给主手物品换一个数量 +1 的副本，触发一次原版装备上抬动画。 */
    private static void playFakeReequip(Minecraft mc) {
        if (mc.player == null) {
            return;
        }
        ItemStack stack = mc.player.getMainHandItem();
        if (stack.isEmpty()) {
            return;
        }
        ItemStack fake = stack.copy();
        fake.setCount(stack.getCount() + 1);
        ((ItemInHandRendererAccessor) mc.gameRenderer.itemInHandRenderer).sre$setMainHandItem(fake);
    }
}
