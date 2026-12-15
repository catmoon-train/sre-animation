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
    private static final float[] X = {.028f, .027f, .027f, .085f, .115f};
    private static final float[] Y = {4.38f, 4.83f, 4.83f, 3.58f, 3.65f};
    private static final float[] Z = {.004f, .004f, .004f, .052f, .066f};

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
