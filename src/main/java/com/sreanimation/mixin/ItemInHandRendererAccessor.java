package com.sreanimation.mixin;

import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * First-person Model 兼容用的访问器：替换 {@code ItemInHandRenderer.mainHandItem}，
 * 触发一次假的 reequip 动画，让临时关闭 First-person Model 时手臂过渡自然。
 */
@Mixin(ItemInHandRenderer.class)
public interface ItemInHandRendererAccessor {

    @Accessor("mainHandItem")
    void sre$setMainHandItem(ItemStack stack);
}
