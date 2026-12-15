package com.sreanimation.anim;

import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public final class Pour {

    private static final String NAMESPACE = "sre_animation";
    private static final String[] NAMES = {"champagne", "cosmopolitan", "martini", "mojito", "old_fashioned"};
    private static final int STEPS = 19;
    /** 19 个饮用阶段，索引 k * STEPS + (j - 1)。 */
    private static final ResourceLocation[] IDS = new ResourceLocation[NAMES.length * STEPS];
    /** 未饮用时的满杯立体模型，每个模型自带 GUI / 手持显示变换。 */
    private static final ResourceLocation[] FULL = new ResourceLocation[NAMES.length];

    public static void install() {
        for (int i = 0; i < IDS.length; i++) {
            String path = String.format(Locale.ROOT, "item/pour12/%s/stage_%02d", NAMES[i / STEPS], 1 + i % STEPS);
            IDS[i] = ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
        }
        for (int i = 0; i < FULL.length; i++) {
            FULL[i] = ResourceLocation.fromNamespaceAndPath(NAMESPACE, "item/pour12/" + NAMES[i] + "/full");
        }
        ResourceLocation[] all = new ResourceLocation[IDS.length + FULL.length];
        System.arraycopy(IDS, 0, all, 0, IDS.length);
        System.arraycopy(FULL, 0, all, IDS.length, FULL.length);
        ModelLoadingPlugin.register(context -> {
            context.addModels(all.clone());
            Motion.log("Requested " + all.length + " drink models");
        });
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
        if (k < 0) {
            return original;
        }
        var p = Minecraft.getInstance().player;
        if (p == null) {
            return original;
        }
        if (p.getUseItemRemainingTicks() > 0) {
            boolean right = (p.getMainArm() == HumanoidArm.RIGHT) == (p.getUsedItemHand() == InteractionHand.MAIN_HAND);
            if ((view == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) == right) {
                BakedModel stage = choose(original, s, p, true);
                if (stage != original) {
                    return stage;
                }
            }
        }
        // 没有在喝这一杯（含饮用中另一只手的酒）：第一人称手持直接显示满杯立体模型。
        BakedModel full = baked(FULL[k]);
        if (full != null) {
            Motion.log("Hand full cup " + NAMES[k]);
            return full;
        }
        return original;
    }

    public static BakedModel choose(BakedModel original, ItemStack s, LivingEntity p, boolean first) {
        int j = phase(p);
        if (j == 0) {
            return original;
        }
        int k = Motion.id(s);
        if (k < 0 || Motion.id(p.getUseItem()) != k) {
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
