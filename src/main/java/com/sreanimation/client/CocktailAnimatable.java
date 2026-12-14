package com.sreanimation.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 单款鸡尾酒的饮用动画实例。
 *
 * <p>每款酒一个实例，控制器名互不相同；动画时长与 {@code CocktailItem#getUseDuration()} 一致，
 * 均为 40 tick（2 秒）。动画只播放一次，播完回到默认姿态。
 */
public class CocktailAnimatable implements SingletonGeoAnimatable {

    private static final long INSTANCE_ID = 0L;
    private static final String TRIGGER = "drink";
    private static final String RAW_ANIMATION = "animation.cocktail.drink";

    private final String controllerName;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this, true);
    private AnimationController<CocktailAnimatable> controller;

    public CocktailAnimatable(String id) {
        this.controllerName = "cocktail_" + id;
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        this.controller = new AnimationController<>(this, this.controllerName, 0, state -> PlayState.CONTINUE);
        this.controller.triggerableAnim(TRIGGER, RawAnimation.begin().thenPlay(RAW_ANIMATION));
        controllers.add(this.controller);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public double getTick(Object object) {
        if (object instanceof Entity entity) {
            return entity.tickCount;
        }
        return Minecraft.getInstance().level != null ? Minecraft.getInstance().level.getGameTime() : 0;
    }

    /** 从头播放饮用动画。 */
    public void trigger() {
        AnimatableManager<?> manager = this.cache.getManagerForId(INSTANCE_ID);
        if (this.controller != null) {
            this.controller.forceAnimationReset();
            this.controller.stop();
        }
        if (manager != null) {
            manager.tryTriggerAnimation(this.controllerName, TRIGGER);
        }
    }

    /** 提前结束饮用时清理控制器状态，避免残留姿态。 */
    public void reset() {
        if (this.controller != null) {
            this.controller.forceAnimationReset();
            this.controller.stop();
        }
    }
}
