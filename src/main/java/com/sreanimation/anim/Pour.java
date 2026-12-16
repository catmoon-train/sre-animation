package com.sreanimation.anim;

import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Pour {

    private static final String NAMESPACE = "sre_animation";
    /** 顺序必须与 motion.csv（每款 110 行）一致。 */
    private static final String[] NAMES = {
            "champagne", "cosmopolitan", "martini", "mojito", "old_fashioned",
            "cotton_candy_shake", "galaxy_fizz", "honey_lemonade", "mint_ocean", "neon_splash",
            "pride_punch", "sunset_prism", "the_amethyst", "velvet_ace",
            "milk_glass", "choccy_milk_glass", "strawberry_milk_glass", "blended_berry_blast",
            "cotton_swizzle", "no_berry_lemon_sour", "salted_seafruit", "sapphic_sunset",
            "the_all_in", "the_chromatic", "mixed_mocktail", "tequila_shot", "whiskey_sour",
            "water_glass", "moonshine", "beer_pint", "hot_chocolate"};
    private static final int STEPS = 19;
    /** 基础五杯：wathe / starrailexpress / trainmurdermystery。 */
    private static final int BASE_DRINKS = 5;
    /** 槽位 5..13 来自 watheextended，14..30 来自 wathextras。 */
    private static final int EXTENDED_END = 14;

    /** 19 个饮用阶段，索引 k * STEPS + (j - 1)。 */
    private static final ResourceLocation[] IDS = new ResourceLocation[NAMES.length * STEPS];
    /** 未饮用时的满杯立体模型，每个模型自带 GUI / 手持显示变换。 */
    private static final ResourceLocation[] FULL = new ResourceLocation[NAMES.length];
    /** 对应扩展模组存在时才加载 / 使用该款的模型。 */
    private static final boolean[] AVAILABLE = new boolean[NAMES.length];

    public static void install() {
        for (int i = 0; i < IDS.length; i++) {
            String path = String.format(Locale.ROOT, "item/pour12/%s/stage_%02d", NAMES[i / STEPS], 1 + i % STEPS);
            IDS[i] = ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
        }
        for (int i = 0; i < FULL.length; i++) {
            FULL[i] = ResourceLocation.fromNamespaceAndPath(NAMESPACE, "item/pour12/" + NAMES[i] + "/full");
        }

        FabricLoader fabric = FabricLoader.getInstance();
        boolean extended = fabric.isModLoaded("sre-watheextended") || fabric.isModLoaded("watheextended");
        boolean extras = fabric.isModLoaded("sre-wathextras") || fabric.isModLoaded("wathextras");
        for (int k = 0; k < NAMES.length; k++) {
            AVAILABLE[k] = k < BASE_DRINKS || (k < EXTENDED_END ? extended : extras);
        }

        List<ResourceLocation> models = new ArrayList<>();
        for (int k = 0; k < NAMES.length; k++) {
            if (!AVAILABLE[k]) {
                continue;
            }
            models.add(FULL[k]);
            for (int j = 0; j < STEPS; j++) {
                models.add(IDS[k * STEPS + j]);
            }
        }
        ResourceLocation[] requested = models.toArray(new ResourceLocation[0]);
        ModelLoadingPlugin.register(context -> {
            context.addModels(requested.clone());
            Motion.log("Requested " + requested.length + " drink models");
        });
        Motion.log("Drink sets: base " + BASE_DRINKS
                + (extended ? " + watheextended 9" : "")
                + (extras ? " + wathextras 17" : ""));
    }

    public static int phase(LivingEntity p) {
        return p == null || p.getUseItemRemainingTicks() <= 0 ? 0 : Math.min(STEPS, Math.round(Motion.time(p, 0f) * 10f));
    }

    /** 取所需的烘焙模型；缺失时返回 null，由调用方保留原模型。 */
    private static BakedModel baked(ResourceLocation id) {
        if (id == null) {
            return null;
        }
        ModelManager manager = Minecraft.getInstance().getModelManager();
        BakedModel model = ((FabricBakedModelManager) (Object) manager).getModel(id);
        return model == null || model == manager.getMissingModel() ? null : model;
    }

    // Match the actual hand even when another mod makes a copy of the stack.
    public static BakedModel hand(BakedModel original, ItemStack s, ItemDisplayContext view) {
        if (view != ItemDisplayContext.FIRST_PERSON_LEFT_HAND && view != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return original;
        }
        int k = Motion.id(s);
        if (k < 0 || !AVAILABLE[k]) {
            return original;
        }
        var p = Minecraft.getInstance().player;
        if (p == null) {
            return original;
        }
        // 正在喝这只手里的这一杯 -> 液面阶段模型；否则（含饮用中另一只手拿着的酒）-> 满杯立体模型。
        // 注意：不能用“返回值是否等于 original”来判断，getModel 注入可能已经把 original 换成阶段模型了。
        int j = 0;
        if (p.getUseItemRemainingTicks() > 0 && Motion.id(p.getUseItem()) == k) {
            boolean right = (p.getMainArm() == HumanoidArm.RIGHT) == (p.getUsedItemHand() == InteractionHand.MAIN_HAND);
            if ((view == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) == right) {
                j = phase(p);
            }
        }
        ResourceLocation id;
        if (j > 0) {
            id = IDS[k * STEPS + j - 1];
            if (j == 1 || j == 10 || j == 19) {
                Motion.log("Hand liquid " + NAMES[k] + " " + j + "/19");
            }
        } else {
            id = FULL[k];
        }
        BakedModel selected = baked(id);
        if (selected == null) {
            Motion.log("Missing model " + id);
            return original;
        }
        return selected;
    }

    public static BakedModel choose(BakedModel original, ItemStack s, LivingEntity p, boolean first) {
        int j = phase(p);
        if (j == 0) {
            return original;
        }
        int k = Motion.id(s);
        if (k < 0 || !AVAILABLE[k] || Motion.id(p.getUseItem()) != k) {
            return original;
        }
        if (!first && s != p.getUseItem()) {
            ItemStack opposite = p.getUsedItemHand() == InteractionHand.MAIN_HAND ? p.getOffhandItem() : p.getMainHandItem();
            if (s == opposite || Motion.id(opposite) == k) {
                return original;
            }
        }
        BakedModel selected = baked(IDS[k * STEPS + j - 1]);
        if (selected == null) {
            Motion.log("Missing model " + IDS[k * STEPS + j - 1]);
            return original;
        }
        if (j == 1 || j == 10 || j == 19) {
            Motion.log((first ? "Hand" : "Entity") + " liquid " + NAMES[k] + " " + j + "/19");
        }
        return selected;
    }
}
