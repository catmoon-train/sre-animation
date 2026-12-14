package com.sreanimation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import com.sreanimation.client.arm.VanillaArmRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.List;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.util.RenderUtil;

/**
 * 鸡尾酒第一人称渲染器。
 *
 * <p>手臂骨骼只作为锚点捕获矩阵，模型 pass 后由 {@link VanillaArmRenderer} 用玩家皮肤绘制原版手臂；
 * 杯身使用由原物品图标改编的模型贴图。第一人称定位沿用 realisticdining 的饮用动画参数。
 */
public class CocktailRenderer extends GeoObjectRenderer<CocktailAnimatable> {

    private static final Vector3f XP = new Vector3f(1, 0, 0);
    private static final Vector3f YP = new Vector3f(0, 1, 0);

    private final ResourceLocation texture;
    private final List<VanillaArmRenderer.CapturedArm> capturedArms = new ArrayList<>();

    public CocktailRenderer(GeoModel<CocktailAnimatable> model, ResourceLocation texture) {
        super(model);
        this.texture = texture;
    }

    @Override
    public long getInstanceId(CocktailAnimatable animatable) {
        return 0L;
    }

    public void renderDrink(PoseStack poseStack, CocktailAnimatable animatable,
                            MultiBufferSource bufferSource, int packedLight, float partialTick) {
        this.animatable = animatable;
        this.capturedArms.clear();
        defaultRender(poseStack, animatable, bufferSource, null, null, 0, partialTick, packedLight);
        VanillaArmRenderer.renderCapturedArms(this.capturedArms, bufferSource, packedLight);
        this.capturedArms.clear();
    }

    @Override
    public void renderRecursively(PoseStack poseStack, CocktailAnimatable animatable, GeoBone bone,
                                  RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                                  boolean isReRender, float partialTick, int packedLight, int packedOverlay,
                                  int colour) {
        poseStack.pushPose();
        RenderUtil.prepMatrixForBone(poseStack, bone);

        if (VanillaArmRenderer.isArmBone(bone)) {
            if (!isReRender) {
                VanillaArmRenderer.CapturedArm captured = VanillaArmRenderer.captureArmPose(poseStack, bone);
                if (captured != null) {
                    this.capturedArms.add(captured);
                }
            }
        } else {
            VertexConsumer boneBuffer = buffer;
            if (bufferSource != null) {
                boneBuffer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.texture));
            }
            renderCubesOfBone(poseStack, bone, boneBuffer, packedLight, packedOverlay, colour);
        }

        renderChildBones(poseStack, animatable, bone, renderType, bufferSource, buffer,
                isReRender, partialTick, packedLight, packedOverlay, colour);
        poseStack.popPose();
    }

    @Override
    public void preRender(PoseStack poseStack, CocktailAnimatable animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay, int colour) {
        if (!isReRender) {
            applyFirstPersonTransforms(poseStack, partialTick);
        }
        this.objectRenderTranslations = new Matrix4f(poseStack.last().pose());
        scaleModelForRender(this.scaleWidth, this.scaleHeight, poseStack, animatable, model,
                isReRender, partialTick, packedLight, packedOverlay);
    }

    private void applyFirstPersonTransforms(PoseStack poseStack, float partialTick) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        float swing = player.getAttackAnim(partialTick);
        poseStack.translate(0.0F, -0.30F, -0.72F);
        if (swing > 0.0F) {
            float angle = Mth.sin(Mth.sqrt(swing) * (float) Math.PI);
            poseStack.mulPose(new Quaternionf().rotationAxis(angle * -20.0F * Mth.DEG_TO_RAD, XP));
        }
        poseStack.mulPose(new Quaternionf().rotationAxis(-85.0F * Mth.DEG_TO_RAD, XP));
        poseStack.mulPose(new Quaternionf().rotationAxis(0.0F * Mth.DEG_TO_RAD, YP));
        poseStack.mulPose(new Quaternionf().rotationAxis(90.0F * Mth.DEG_TO_RAD, XP));
        poseStack.scale(0.8F, 0.8F, 0.8F);
    }

    @Override
    public RenderType getRenderType(CocktailAnimatable animatable, ResourceLocation texture,
                                    MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }

    public static int lightAtPlayer() {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) {
            return 15728880;
        }
        BlockPos pos = new BlockPos((int) Math.floor(player.getX()),
                (int) Math.floor(player.getEyeY()), (int) Math.floor(player.getZ()));
        return LevelRenderer.getLightColor(mc.level, pos);
    }
}
