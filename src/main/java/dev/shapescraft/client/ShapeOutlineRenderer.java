package dev.shapescraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.geom.OutlineEdges;
import dev.shapescraft.geom.Shape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

/**
 * Draws the selection outline of shaped blocks along the real edges of their model
 * instead of the stepped collision boxes: the sharp creases plus, for round surfaces,
 * the silhouette as seen from the camera.
 */
public final class ShapeOutlineRenderer {
    private ShapeOutlineRenderer() {
    }

    public static void onExtract(ExtractBlockOutlineRenderStateEvent event) {
        if (!(event.getBlockState().getBlock() instanceof ShapedBlock)) return;
        BlockEntity be = event.getLevel().getBlockEntity(event.getBlockPos());
        if (!(be instanceof ShapedBlockEntity shaped)) return;
        Shape shape = shaped.shape();
        if (!shape.outlineReady()) return; // still being computed in the background: keep the vanilla box
        OutlineEdges.Outline outline = shape.outline(ShapedBlock.orientation(event.getBlockState()));
        BlockPos pos = event.getBlockPos().immutable();

        event.addCustomRenderer((state, collector, poseStack, levelState) -> {
            Vec3 cam = levelState.cameraRenderState.pos;
            Minecraft mc = Minecraft.getInstance();
            float width = mc.getWindow().getAppropriateLineWidth();
            poseStack.pushPose();
            poseStack.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
            double lx = cam.x - pos.getX(), ly = cam.y - pos.getY(), lz = cam.z - pos.getZ();
            if (state.highContrast()) {
                submit(collector, poseStack, RenderTypes.secondaryBlockOutline(), outline, lx, ly, lz, 0xFF000000, 7.0f);
                submit(collector, poseStack, RenderTypes.linesDepthBias(), outline, lx, ly, lz, -11010079, width);
            } else {
                RenderType type = mc.gameRenderer.useImprovedTransparency()
                        ? RenderTypes.linesTranslucentNoDepthWrite() : RenderTypes.linesTranslucent();
                submit(collector, poseStack, type, outline, lx, ly, lz, ARGB.black(102), width);
            }
            poseStack.popPose();
            return true;
        });
    }

    private static void submit(net.minecraft.client.renderer.SubmitNodeCollector collector, PoseStack poseStack, RenderType type,
                               OutlineEdges.Outline outline, double cx, double cy, double cz, int color, float width) {
        collector.submitCustomGeometry(poseStack, type, (pose, buffer) -> {
            float[] c = outline.creases();
            for (int k = 0; k < c.length; k += 6) {
                line(buffer, pose, c[k], c[k + 1], c[k + 2], c[k + 3], c[k + 4], c[k + 5], color, width);
            }
            OutlineEdges.forSilhouette(outline.silhouette(), cx, cy, cz,
                    (x1, y1, z1, x2, y2, z2) -> line(buffer, pose, x1, y1, z1, x2, y2, z2, color, width));
        });
    }

    private static void line(VertexConsumer buffer, PoseStack.Pose pose, float x1, float y1, float z1,
                             float x2, float y2, float z2, int color, float width) {
        float nx = x2 - x1, ny = y2 - y1, nz = z2 - z1;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1e-6f) return;
        nx /= len; ny /= len; nz /= len;
        buffer.addVertex(pose, x1, y1, z1).setColor(color).setNormal(pose, nx, ny, nz).setLineWidth(width);
        buffer.addVertex(pose, x2, y2, z2).setColor(color).setNormal(pose, nx, ny, nz).setLineWidth(width);
    }
}
