package com.sreanimation.client.arm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;

/**
 * 原版手臂渲染器（参照 realisticdining / TaCZ 方案，MC 1.21.1）。
 *
 * <p>不渲染自定义手臂 cube，而是把 GeckoLib 手臂骨骼当作锚点，
 * 捕获骨骼世界矩阵后调用 {@link PlayerRenderer#renderRightHand} 用玩家皮肤绘制手臂。
 */
public final class VanillaArmRenderer {

    private static final float PIXEL = 1.0F / 16.0F;

    private VanillaArmRenderer() {
    }

    public record CapturedArm(HumanoidArm arm, Matrix4f pose, Matrix3f normal) {
    }

    public static boolean isArmBone(GeoBone bone) {
        return getArm(bone) != null && !hasDedicatedAnchorChild(bone);
    }

    @Nullable
    public static CapturedArm captureArmPose(PoseStack poseStack, GeoBone bone) {
        HumanoidArm arm = getArm(bone);
        GeoCube armCube = bone.getCubes().isEmpty() ? null : bone.getCubes().get(0);
        if (arm == null || armCube == null) {
            return null;
        }

        poseStack.pushPose();
        Matrix4f armPose = createPreviewCubeArmPose(poseStack, arm, armCube);
        CapturedArm captured = new CapturedArm(arm, armPose, new Matrix3f(armPose).normal());
        poseStack.popPose();
        return captured;
    }

    public static void renderCapturedArms(Iterable<CapturedArm> capturedArms,
                                          MultiBufferSource bufferSource, int packedLight) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.player.isInvisible()) {
            return;
        }

        PlayerRenderer playerRenderer =
                (PlayerRenderer) minecraft.getEntityRenderDispatcher().getRenderer(minecraft.player);
        net.minecraft.client.model.PlayerModel<?> model = playerRenderer.getModel();
        model.rightArm.visible = true;
        model.rightSleeve.visible = true;
        model.leftArm.visible = true;
        model.leftSleeve.visible = true;

        for (CapturedArm captured : capturedArms) {
            PoseStack poseStack = new PoseStack();
            poseStack.last().pose().set(captured.pose());
            if (new Matrix3f(captured.pose()).determinant() < 0.0F) {
                poseStack.scale(-1.0F, 1.0F, 1.0F);
                poseStack.translate(captured.arm() == HumanoidArm.RIGHT ? 0.75F : -0.75F, 0.0F, 0.0F);
                poseStack.last().normal().set(new Matrix3f(poseStack.last().pose()).normal());
            } else {
                poseStack.last().normal().set(captured.normal());
            }
            if (captured.arm() == HumanoidArm.RIGHT) {
                playerRenderer.renderRightHand(poseStack, bufferSource, packedLight, minecraft.player);
            } else {
                playerRenderer.renderLeftHand(poseStack, bufferSource, packedLight, minecraft.player);
            }
        }
    }

    @Nullable
    private static HumanoidArm getArm(GeoBone bone) {
        return switch (bone.getName().replace("_", "").replace(" ", "").toLowerCase()) {
            case "rightarm", "rightarm2", "righthandpos" -> HumanoidArm.RIGHT;
            case "leftarm", "leftarm2", "lefthandpos" -> HumanoidArm.LEFT;
            default -> null;
        };
    }

    private static boolean hasDedicatedAnchorChild(GeoBone bone) {
        for (GeoBone child : bone.getChildBones()) {
            String name = child.getName().replace("_", "").replace(" ", "").toLowerCase();
            if (name.equals("righthandpos") || name.equals("lefthandpos")) {
                return true;
            }
        }
        return false;
    }

    private static Matrix4f createPreviewCubeArmPose(PoseStack poseStack, HumanoidArm arm, GeoCube cube) {
        Bounds bounds = findBounds(cube);
        Vector3f previewCenter = new Vector3f(
                (bounds.minX() + bounds.maxX()) * 0.5F,
                (bounds.minY() + bounds.maxY()) * 0.5F,
                (bounds.minZ() + bounds.maxZ()) * 0.5F);

        float pivotX = (float) cube.pivot().x();
        float pivotY = (float) cube.pivot().y();
        float pivotZ = (float) cube.pivot().z();
        float rotX = (float) cube.rotation().x();
        float rotY = (float) cube.rotation().y();
        float rotZ = (float) cube.rotation().z();

        Matrix4f cubeTransform = new Matrix4f().identity();
        cubeTransform.translate(pivotX / 16.0F, pivotY / 16.0F, pivotZ / 16.0F);
        cubeTransform.rotateZ(rotZ);
        cubeTransform.rotateY(rotY);
        cubeTransform.rotateX(rotX);
        cubeTransform.translate(-pivotX / 16.0F, -pivotY / 16.0F, -pivotZ / 16.0F);

        Vector3f targetCenter = cubeTransform.transformPosition(previewCenter);
        Vector3f vanillaCenter = arm == HumanoidArm.RIGHT
                ? new Vector3f(-6.0F, 6.0F, 0.0F).mul(PIXEL)
                : new Vector3f(6.0F, 6.0F, 0.0F).mul(PIXEL);

        Matrix4f vanillaToPreview = new Matrix4f().identity();
        vanillaToPreview.translate(targetCenter);
        vanillaToPreview.rotateZ(rotZ);
        vanillaToPreview.rotateY(rotY);
        vanillaToPreview.rotateX(rotX);
        vanillaToPreview.rotateZ((float) Math.PI);
        vanillaToPreview.translate(-vanillaCenter.x(), -vanillaCenter.y(), -vanillaCenter.z());

        return new Matrix4f(poseStack.last().pose()).mul(vanillaToPreview);
    }

    private static Bounds findBounds(GeoCube cube) {
        float minX = Float.POSITIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY;
        float minZ = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float maxY = Float.NEGATIVE_INFINITY;
        float maxZ = Float.NEGATIVE_INFINITY;
        for (GeoQuad quad : cube.quads()) {
            if (quad == null) {
                continue;
            }
            for (GeoVertex vertex : quad.vertices()) {
                Vector3f p = vertex.position();
                minX = Math.min(minX, p.x());
                minY = Math.min(minY, p.y());
                minZ = Math.min(minZ, p.z());
                maxX = Math.max(maxX, p.x());
                maxY = Math.max(maxY, p.y());
                maxZ = Math.max(maxZ, p.z());
            }
        }
        if (Float.isInfinite(minX)) {
            return new Bounds(0, 0, 0, 0, 0, 0);
        }
        return new Bounds(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private record Bounds(float minX, float minY, float minZ,
                          float maxX, float maxY, float maxZ) {
    }
}
