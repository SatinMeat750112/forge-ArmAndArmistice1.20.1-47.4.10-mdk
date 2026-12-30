package net.satinmeat750112.armsandarmistice.entity.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * F3+B debug rendering for the Sherman component hitboxes.
 *
 * Important: RenderType.lines() uses POSITION_COLOR_NORMAL, so each vertex
 * must provide a normal. The old renderer did not, which caused:
 * "IllegalStateException: Not filled all elements of the vertex"
 * in BufferBuilder.endVertex().
 */
@Mod.EventBusSubscriber(
        modid = "arms_and_armistice",
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public final class M4ShermanHitboxDebugRenderer {
    private M4ShermanHitboxDebugRenderer() {
    }

    @SubscribeEvent
    public static void renderHitboxes(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc.level == null || mc.getEntityRenderDispatcher() == null
                || !mc.getEntityRenderDispatcher().shouldRenderHitBoxes()) {
            return;
        }

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(RenderType.lines());

        double camX = event.getCamera().getPosition().x;
        double camY = event.getCamera().getPosition().y;
        double camZ = event.getCamera().getPosition().z;

        poseStack.pushPose();
        poseStack.translate(-camX, -camY, -camZ);

        for (Entity entity : mc.level.entitiesForRendering()) {
            if(entity instanceof KubelwagenEntity car) {
                for(var part:KubelwagenHitboxes.Part.values())
                    drawBox(poseStack,consumer,Vec3Corners.from(KubelwagenHitboxes.corners(car,part)),
                            part==KubelwagenHitboxes.Part.ENGINE?255:60,190,part.name().contains("WHEEL")?255:60,255);
                continue;
            }
            if (!(entity instanceof M4ShermanEntity tank)) {
                continue;
            }

            renderTank(poseStack, consumer, tank);
        }

        poseStack.popPose();
        buffers.endBatch(RenderType.lines());
    }

    private static void renderTank(
            PoseStack poseStack,
            VertexConsumer consumer,
            M4ShermanEntity tank
    ) {
        if(PanzerIVHitboxes.applies(tank)) {
            for(var box:PanzerIVHitboxes.boxes(tank)) {
                int[] rgba=colorFor(box.element().part());
                drawBox(poseStack,consumer,Vec3Corners.from(box.corners()),rgba[0],rgba[1],rgba[2],255);
            }
            return;
        }
        for (M4ShermanEntity.HitboxPart part : M4ShermanEntity.HitboxPart.values()) {
            Vec3Corners corners = Vec3Corners.from(tank.getComponentCorners(part));
            int[] rgba = colorFor(part);
            drawBox(poseStack, consumer, corners, rgba[0], rgba[1], rgba[2], 255);
        }
    }

    private static void drawBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            Vec3Corners c,
            int r, int g, int b, int a
    ) {
        // bottom
        drawLine(poseStack, consumer, c.p000, c.p100, r, g, b, a);
        drawLine(poseStack, consumer, c.p100, c.p101, r, g, b, a);
        drawLine(poseStack, consumer, c.p101, c.p001, r, g, b, a);
        drawLine(poseStack, consumer, c.p001, c.p000, r, g, b, a);

        // top
        drawLine(poseStack, consumer, c.p010, c.p110, r, g, b, a);
        drawLine(poseStack, consumer, c.p110, c.p111, r, g, b, a);
        drawLine(poseStack, consumer, c.p111, c.p011, r, g, b, a);
        drawLine(poseStack, consumer, c.p011, c.p010, r, g, b, a);

        // verticals
        drawLine(poseStack, consumer, c.p000, c.p010, r, g, b, a);
        drawLine(poseStack, consumer, c.p100, c.p110, r, g, b, a);
        drawLine(poseStack, consumer, c.p101, c.p111, r, g, b, a);
        drawLine(poseStack, consumer, c.p001, c.p011, r, g, b, a);
    }

    private static void drawLine(
            PoseStack poseStack,
            VertexConsumer consumer,
            net.minecraft.world.phys.Vec3 a,
            net.minecraft.world.phys.Vec3 b,
            int r, int g, int bl, int alpha
    ) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        Matrix3f normalMatrix = pose.normal();

        float dx = (float) (b.x - a.x);
        float dy = (float) (b.y - a.y);
        float dz = (float) (b.z - a.z);

        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-6F) {
            return;
        }

        dx /= len;
        dy /= len;
        dz /= len;

        // Pick a vector that is not parallel to the line, then cross it
        // to create a valid normal for POSITION_COLOR_NORMAL.
        float ax = Math.abs(dx) < 0.9F ? 1.0F : 0.0F;
        float ay = Math.abs(dx) < 0.9F ? 0.0F : 1.0F;
        float az = 0.0F;

        float nx = dy * az - dz * ay;
        float ny = dz * ax - dx * az;
        float nz = dx * ay - dy * ax;

        float nLen = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (nLen < 1.0E-6F) {
            nx = 0.0F;
            ny = 1.0F;
            nz = 0.0F;
        } else {
            nx /= nLen;
            ny /= nLen;
            nz /= nLen;
        }

        consumer.vertex(matrix, (float) a.x, (float) a.y, (float) a.z)
                .color(r, g, bl, alpha)
                .normal(normalMatrix, nx, ny, nz)
                .endVertex();

        consumer.vertex(matrix, (float) b.x, (float) b.y, (float) b.z)
                .color(r, g, bl, alpha)
                .normal(normalMatrix, nx, ny, nz)
                .endVertex();
    }

    private static int[] colorFor(M4ShermanEntity.HitboxPart part) {
        return switch (part) {
            case FRONT_ARMOR -> new int[]{255, 0, 0};
            case HULL -> new int[]{0, 255, 0};
            case ENGINE -> new int[]{255, 255, 0};
            case TURRET -> new int[]{255, 0, 255};
            case GUN -> new int[]{0, 128, 255};
            case LEFT_TRACK -> new int[]{255, 128, 0};
            case RIGHT_TRACK -> new int[]{255, 128, 0};
        };
    }

    private record Vec3Corners(
            net.minecraft.world.phys.Vec3 p000,
            net.minecraft.world.phys.Vec3 p100,
            net.minecraft.world.phys.Vec3 p101,
            net.minecraft.world.phys.Vec3 p001,
            net.minecraft.world.phys.Vec3 p010,
            net.minecraft.world.phys.Vec3 p110,
            net.minecraft.world.phys.Vec3 p111,
            net.minecraft.world.phys.Vec3 p011
    ) {
        static Vec3Corners from(net.minecraft.world.phys.Vec3[] v) {
            if (v.length != 8) {
                throw new IllegalArgumentException(
                        "Sherman hitbox must have exactly 8 corners, got " + v.length
                );
            }
            return new Vec3Corners(
                    v[0], v[1], v[2], v[3],
                    v[4], v[5], v[6], v[7]
            );
        }
    }
}
