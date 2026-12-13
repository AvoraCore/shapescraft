package dev.shapescraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.geom.OutlineEdges;
import dev.shapescraft.geom.Shape;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

/**
 * Draws the selection outline of shaped blocks along the real edges of their model
 * instead of the stepped collision boxes: the sharp creases plus, for round surfaces,
 * the silhouette as seen from the camera.
 */
public final class ShapeOutlineRenderer {
    private ShapeOutlineRenderer() {
    }

    public static void onHighlight(RenderHighlightEvent.Block event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        BlockPos pos = event.getTarget().getBlockPos();
        BlockState blockState = level.getBlockState(pos);
        if (!(blockState.getBlock() instanceof ShapedBlock)) return;
        if (!level.getWorldBorder().isWithinBounds(pos)) return;
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof ShapedBlockEntity shaped)) return;
        Shape shape = shaped.shape();
        if (!shape.outlineReady()) return; // still being computed in the background: keep the vanilla box
        event.setCanceled(true);
        if (ClientHooks.isInTranslucentBlockOutlinePass(level, pos, blockState) != event.isForTranslucentBlocks()) return;
        OutlineEdges.Outline outline = shape.outline(ShapedBlock.orientation(blockState));

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        Vec3 cam = event.getCamera().getPosition();
        boolean highContrast = Minecraft.getInstance().options.highContrastBlockOutline().get();
        poseStack.pushPose();
        poseStack.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
        double lx = cam.x - pos.getX(), ly = cam.y - pos.getY(), lz = cam.z - pos.getZ();
        if (highContrast) {
            draw(buffers.getBuffer(RenderType.secondaryBlockOutline()), poseStack.last(), outline, lx, ly, lz, 0xFF000000);
        }
        int color = highContrast ? -11010079 : ARGB.color(102, 0xFF000000);
        draw(buffers.getBuffer(RenderType.lines()), poseStack.last(), outline, lx, ly, lz, color);
        if (buffers instanceof MultiBufferSource.BufferSource source) source.endLastBatch();
        poseStack.popPose();
    }

    private static void draw(VertexConsumer buffer, PoseStack.Pose pose, OutlineEdges.Outline outline,
                             double cx, double cy, double cz, int color) {
        float[] c = outline.creases();
        for (int k = 0; k < c.length; k += 6) {
            line(buffer, pose, c[k], c[k + 1], c[k + 2], c[k + 3], c[k + 4], c[k + 5], color);
        }
        OutlineEdges.forSilhouette(outline.silhouette(), cx, cy, cz,
                (x1, y1, z1, x2, y2, z2) -> line(buffer, pose, x1, y1, z1, x2, y2, z2, color));
    }

    private static void line(VertexConsumer buffer, PoseStack.Pose pose, float x1, float y1, float z1,
                             float x2, float y2, float z2, int color) {
        float nx = x2 - x1, ny = y2 - y1, nz = z2 - z1;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1e-6f) return;
        nx /= len; ny /= len; nz /= len;
        buffer.addVertex(pose, x1, y1, z1).setColor(color).setNormal(pose, nx, ny, nz);
        buffer.addVertex(pose, x2, y2, z2).setColor(color).setNormal(pose, nx, ny, nz);
    }
}
