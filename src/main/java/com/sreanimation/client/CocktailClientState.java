package com.sreanimation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 客户端动画状态：跟随原版长按使用动作，不新增按键、不发包。
 *
 * <p>鸡尾酒饮用时长为 40 tick，原版本身会同步使用状态；这里只在本地驱动视觉动画。
 */
public final class CocktailClientState {

    private static final Set<String> IDS = Set.of(
            "old_fashioned", "mojito", "martini", "cosmopolitan", "champagne");
    private static final Set<String> NAMESPACES = Set.of("trainmurdermystery", "wathe");

    private static final Map<String, CocktailAnimatable> ANIMATABLES = new LinkedHashMap<>();
    private static final Map<String, CocktailRenderer> RENDERERS = new LinkedHashMap<>();

    private static String activeId;

    private CocktailClientState() {
    }

    public static void init() {
        for (String id : IDS) {
            CocktailAnimatable animatable = new CocktailAnimatable(id);
            CocktailModel model = new CocktailModel(id);
            ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(
                    "sre_animation", "textures/item/" + id + "_model.png");
            ANIMATABLES.put(id, animatable);
            RENDERERS.put(id, new CocktailRenderer(model, texture));
        }
    }

    public static void onClientTick(Minecraft mc) {
        Level level = mc.level;
        var player = mc.player;
        if (level == null || player == null || !mc.options.getCameraType().isFirstPerson()
                || !player.isUsingItem()) {
            clear();
            return;
        }

        ItemStack stack = player.getUseItem();
        String id = idOf(stack);
        if (id == null || player.getUseItemRemainingTicks() <= 0) {
            clear();
            return;
        }

        if (!id.equals(activeId)) {
            clear();
            activeId = id;
            CocktailAnimatable animatable = ANIMATABLES.get(id);
            if (animatable != null) {
                animatable.trigger();
            }
        }
    }

    private static String idOf(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (key == null || !NAMESPACES.contains(key.getNamespace())) {
            return null;
        }
        return IDS.contains(key.getPath()) ? key.getPath() : null;
    }

    private static void clear() {
        if (activeId == null) {
            return;
        }
        CocktailAnimatable animatable = ANIMATABLES.get(activeId);
        if (animatable != null) {
            animatable.reset();
        }
        activeId = null;
    }

    public static boolean shouldRender() {
        return activeId != null;
    }

    public static void render(PoseStack poseStack, MultiBufferSource bufferSource,
                              int packedLight, float partialTick) {
        if (activeId == null) {
            return;
        }
        CocktailAnimatable animatable = ANIMATABLES.get(activeId);
        CocktailRenderer renderer = RENDERERS.get(activeId);
        if (animatable == null || renderer == null) {
            return;
        }
        renderer.renderDrink(poseStack, animatable, bufferSource,
                CocktailRenderer.lightAtPlayer(), partialTick);
    }
}
