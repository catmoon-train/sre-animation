package com.sreanimation.anim;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

/** The held item matrix already contains equip, swing, camera bob and the drink or inspect pose. */
public final class Grip {
    private static final ThreadLocal<Boolean> drawing = new ThreadLocal<>();
    private static final float[] X = {.028f, .027f, .027f, .085f, .115f,
            0.02700f, 0.11020f, 0.07830f, 0.06699f, 0.02700f, 0.07163f, 0.02700f, 0.02700f, 0.02700f,
            0.07685f, 0.08004f, 0.07598f, 0.10179f, 0.02700f, 0.08323f, 0.06177f, 0.02700f, 0.02700f,
            0.06438f, 0.02700f, 0.05600f, 0.02700f, 0.07018f, 0.07743f, 0.16000f, 0.16000f, 0.09500f,
            0.14600f, 0.13300f, 0.13800f, 0.15000f, 0.07100f, 0.09300f, 0.10000f, 0.09000f, 0.14200f, 0.14500f, 0.09100f};
    private static final float[] Y = {4.38f, 4.83f, 4.83f, 3.58f, 3.65f,
            3.60000f, 4.65258f, 4.24270f, 4.57226f, 4.46000f, 4.48264f, 4.21500f, 4.09500f, 4.30000f,
            4.35598f, 4.37740f, 4.27010f, 4.45480f, 3.77000f, 4.35512f, 4.94700f, 3.93500f, 4.79500f,
            4.61966f, 4.12000f, 3.85000f, 3.74500f, 4.26076f, 3.57448f, 5.75938f, 5.44663f, 4.54000f,
            5.74000f, 5.76000f, 5.22000f, 5.78000f, 4.08000f, 4.59000f, 6.89000f, 4.38000f, 5.72000f, 5.46000f, 4.28000f};
    private static final float[] Z = {.004f, .004f, .004f, .052f, .066f,
            0.00400f, 0.06460f, 0.04590f, 0.03927f, 0.00400f, 0.04199f, 0.00400f, 0.00400f, 0.00400f,
            0.04505f, 0.04692f, 0.04454f, 0.05967f, 0.00400f, 0.04879f, 0.03621f, 0.00400f, 0.00400f,
            0.03774f, 0.00400f, 0.04600f, 0.00400f, 0.04114f, 0.04539f, 0.03000f, 0.03000f, 0.05400f,
            0.03400f, 0.03100f, 0.03300f, 0.03100f, 0.06000f, 0.03900f, 0.04500f, 0.05800f, 0.03400f, 0.03600f, 0.04200f};

    public static boolean active() {
        return drawing.get() == Boolean.TRUE;
    }

    public static void draw(LivingEntity actor, ItemStack stack, ItemDisplayContext view,
                            PoseStack m, MultiBufferSource buffers, int light) {
        if (view != ItemDisplayContext.FIRST_PERSON_LEFT_HAND && view != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (!(actor instanceof AbstractClientPlayer p) || p != client.player || p.isInvisible()) {
            return;
        }
        int k = Motion.id(stack);
        if (k < 0 || active()) {
            return;
        }
        if (!(client.getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer renderer)) {
            return;
        }
        boolean right = view == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        boolean slim = p.getSkin().model() == PlayerSkin.Model.SLIM;
        float s = right ? 1f : -1f;
        m.pushPose();
        drawing.set(Boolean.TRUE);
        try {
            // The item display transform is applied by the item renderer after this hook.
            // Convert each glass's grip point into the common pre-display coordinates.
            m.translate(s * (-2.61f / 16 + X[k]), 3.38f / 16 + (Y[k] - 8f) * .60f / 16, -.77f / 16 + Z[k]);
            m.mulPose(new Quaternionf().rotationYXZ(s * .69f, -.98f, -s * .08f));
            m.scale(.896f, .896f, .896f);
            // Offset from the vanilla shoulder origin to the end of the hand.
            m.translate(s * (slim ? 6.22f : 6.72f) / 16f, -(slim ? 12.38f : 11.88f) / 16f, 0f);
            if (right) {
                renderer.renderRightHand(m, buffers, light, p);
            } else {
                renderer.renderLeftHand(m, buffers, light, p);
            }
            Motion.log(right ? "Right skin arm drawn" : "Left skin arm drawn");
        } finally {
            drawing.remove();
            m.popPose();
        }
    }
}
