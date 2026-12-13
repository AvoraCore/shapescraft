package dev.shapescraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.geom.OutlineEdges;
import dev.shapescraft.geom.Shape;
//? if forge {
/*import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.RenderHighlightEvent;
*///?} elif fabric && >=26.3 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.world.level.block.state.BlockState;
*///?} elif >=1.21.9 <1.21.11 {
/*import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
*///?} elif fabric && <1.21.4 {
/*import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
*///?} elif <1.21.3 {
/*import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
*///?} elif fabric && <1.21.11 {
/*import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.state.BlockState;
*///?} elif fabric {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.BlockOutlineRenderState;
import net.minecraft.world.level.block.state.BlockState;
*///?} elif <1.21.11 {
/*import net.minecraft.client.renderer.RenderType;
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
*///?} else {
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
//?}

/**
 * Draws the selection outline of shaped blocks along the real edges of their model
 * instead of the stepped collision boxes: the sharp creases plus, for round surfaces,
 * the silhouette as seen from the camera.
 */
public final class ShapeOutlineRenderer {
    private ShapeOutlineRenderer() {
    }

    //? if >=26.2 <26.3 {
    /*public static void onExtract(ExtractBlockOutlineRenderStateEvent event) {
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
            }
            int color = state.highContrast() ? -11010079 : ARGB.black(102);
            submit(collector, poseStack, RenderTypes.lines(), outline, lx, ly, lz, color, width);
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
    *///?} elif fabric && >=26.3 {
    /*/^* Returns false when it drew the outline itself, so the vanilla box is skipped. ^/
    public static boolean beforeOutline(LevelRenderContext context, BlockOutlineRenderState state) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return true;
        BlockPos pos = state.pos();
        BlockState blockState = level.getBlockState(pos);
        if (!(blockState.getBlock() instanceof ShapedBlock)) return true;
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof ShapedBlockEntity shaped)) return true;
        Shape shape = shaped.shape();
        if (!shape.outlineReady()) return true; // still being computed in the background: keep the vanilla box
        OutlineEdges.Outline outline = shape.outline(ShapedBlock.orientation(blockState));

        Vec3 cam = context.levelState().cameraRenderState.pos;
        PoseStack poseStack = context.poseStack();
        var collector = context.submitNodeCollector();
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
        return false;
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
    *///?} elif >=26.3 {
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
    //?} elif >=1.21.9 <1.21.11 {
    /*public static void onExtract(ExtractBlockOutlineRenderStateEvent event) {
        if (!(event.getBlockState().getBlock() instanceof ShapedBlock)) return;
        BlockEntity be = event.getLevel().getBlockEntity(event.getBlockPos());
        if (!(be instanceof ShapedBlockEntity shaped)) return;
        Shape shape = shaped.shape();
        if (!shape.outlineReady()) return; // still being computed in the background: keep the vanilla box
        OutlineEdges.Outline outline = shape.outline(ShapedBlock.orientation(event.getBlockState()));
        BlockPos pos = event.getBlockPos().immutable();

        event.addCustomRenderer((state, buffers, poseStack, translucentPass, levelState) -> {
            if (state.isTranslucent() != translucentPass) return true;
            Vec3 cam = levelState.cameraRenderState.pos;
            poseStack.pushPose();
            poseStack.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
            double lx = cam.x - pos.getX(), ly = cam.y - pos.getY(), lz = cam.z - pos.getZ();
            if (state.highContrast()) {
                draw(buffers.getBuffer(RenderType.secondaryBlockOutline()), poseStack.last(), outline, lx, ly, lz, 0xFF000000);
            }
            int color = state.highContrast() ? -11010079 : ARGB.color(102, 0xFF000000);
            draw(buffers.getBuffer(RenderType.lines()), poseStack.last(), outline, lx, ly, lz, color);
            buffers.endLastBatch();
            poseStack.popPose();
            return true;
        });
    }

    private static void draw(VertexConsumer buffer, PoseStack.Pose pose, OutlineEdges.Outline outline,
                             double cx, double cy, double cz, int color) {
        float[] c = outline.creases();
        for (int k = 0; k < c.length; k += 6) {
            line(buffer, pose, c[k], c[k + 1], c[k + 2], c[k + 3], c[k + 4], c[k + 5], color);
        }
        OutlineEdges.forSilhouette(outline.silhouette(), cx, cy, cz,
                (x1, y1, z1, x2, y2, z2) -> line(buffer, pose, x1, y1, z1, x2, y2, z2, color));
    *///?} elif fabric && <1.21.4 {
    /*/^* Returns false when it drew the outline itself, so the vanilla box is skipped. ^/
    public static boolean onOutline(WorldRenderContext context, WorldRenderContext.BlockOutlineContext outlineContext) {
        ClientLevel level = context.world();
        BlockPos pos = outlineContext.blockPos();
        BlockState blockState = outlineContext.blockState();
        if (level == null || !(blockState.getBlock() instanceof ShapedBlock)) return true;
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof ShapedBlockEntity shaped)) return true;
        Shape shape = shaped.shape();
        if (!shape.outlineReady()) return true; // still being computed in the background: keep the vanilla box
        OutlineEdges.Outline outline = shape.outline(ShapedBlock.orientation(blockState));

        PoseStack poseStack = context.matrixStack();
        double cx = outlineContext.cameraX(), cy = outlineContext.cameraY(), cz = outlineContext.cameraZ();
        poseStack.pushPose();
        poseStack.translate(pos.getX() - cx, pos.getY() - cy, pos.getZ() - cz);
        int color = 0x66000000; // vanilla: black at 40 % alpha
        draw(outlineContext.vertexConsumer(), poseStack.last(), outline,
                cx - pos.getX(), cy - pos.getY(), cz - pos.getZ(), color);
        poseStack.popPose();
        return false;
    }

    private static void draw(VertexConsumer buffer, PoseStack.Pose pose, OutlineEdges.Outline outline,
                             double cx, double cy, double cz, int color) {
        float[] c = outline.creases();
        for (int k = 0; k < c.length; k += 6) {
            line(buffer, pose, c[k], c[k + 1], c[k + 2], c[k + 3], c[k + 4], c[k + 5], color);
        }
        OutlineEdges.forSilhouette(outline.silhouette(), cx, cy, cz,
                (x1, y1, z1, x2, y2, z2) -> line(buffer, pose, x1, y1, z1, x2, y2, z2, color));
    *///?} elif <1.21.3 {
    /*public static void onHighlight(RenderHighlightEvent.Block event) {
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
        OutlineEdges.Outline outline = shape.outline(ShapedBlock.orientation(blockState));

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        Vec3 cam = event.getCamera().getPosition();
        poseStack.pushPose();
        poseStack.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
        double lx = cam.x - pos.getX(), ly = cam.y - pos.getY(), lz = cam.z - pos.getZ();
        int color = 0x66000000; // vanilla: black at 40 % alpha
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
    *///?} elif fabric && <1.21.11 {
    /*/^* Returns false when it drew the outline itself, so the vanilla box is skipped. ^/
    public static boolean onOutline(WorldRenderContext context, WorldRenderContext.BlockOutlineContext outlineContext) {
        ClientLevel level = context.world();
        BlockPos pos = outlineContext.blockPos();
        BlockState blockState = outlineContext.blockState();
        if (level == null || !(blockState.getBlock() instanceof ShapedBlock)) return true;
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof ShapedBlockEntity shaped)) return true;
        Shape shape = shaped.shape();
        if (!shape.outlineReady()) return true; // still being computed in the background: keep the vanilla box
        MultiBufferSource buffers = context.consumers();
        if (buffers == null) return true;
        OutlineEdges.Outline outline = shape.outline(ShapedBlock.orientation(blockState));

        PoseStack poseStack = context.matrixStack();
        double cx = outlineContext.cameraX(), cy = outlineContext.cameraY(), cz = outlineContext.cameraZ();
        boolean highContrast = Minecraft.getInstance().options.highContrastBlockOutline().get();
        poseStack.pushPose();
        poseStack.translate(pos.getX() - cx, pos.getY() - cy, pos.getZ() - cz);
        double lx = cx - pos.getX(), ly = cy - pos.getY(), lz = cz - pos.getZ();
        if (highContrast) {
            draw(buffers.getBuffer(RenderType.secondaryBlockOutline()), poseStack.last(), outline, lx, ly, lz, 0xFF000000);
        }
        int color = highContrast ? -11010079 : ARGB.color(102, 0xFF000000);
        draw(buffers.getBuffer(RenderType.lines()), poseStack.last(), outline, lx, ly, lz, color);
        poseStack.popPose();
        return false;
    }


    private static void draw(VertexConsumer buffer, PoseStack.Pose pose, OutlineEdges.Outline outline,
                             double cx, double cy, double cz, int color) {
        float[] c = outline.creases();
        for (int k = 0; k < c.length; k += 6) {
            line(buffer, pose, c[k], c[k + 1], c[k + 2], c[k + 3], c[k + 4], c[k + 5], color);
        }
        OutlineEdges.forSilhouette(outline.silhouette(), cx, cy, cz,
                (x1, y1, z1, x2, y2, z2) -> line(buffer, pose, x1, y1, z1, x2, y2, z2, color));
    *///?} elif fabric {
    /*/^* Returns false when it drew the outline itself, so the vanilla box is skipped. ^/
    public static boolean beforeOutline(WorldRenderContext context, BlockOutlineRenderState state) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || state == null) return true;
        BlockPos pos = state.pos();
        BlockState blockState = level.getBlockState(pos);
        if (!(blockState.getBlock() instanceof ShapedBlock)) return true;
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof ShapedBlockEntity shaped)) return true;
        Shape shape = shaped.shape();
        if (!shape.outlineReady()) return true; // still being computed in the background: keep the vanilla box
        OutlineEdges.Outline outline = shape.outline(ShapedBlock.orientation(blockState));

        Vec3 cam = context.worldState().cameraRenderState.pos;
        PoseStack poseStack = context.matrices();
        MultiBufferSource buffers = context.consumers();
        float width = mc.getWindow().getAppropriateLineWidth();
        poseStack.pushPose();
        poseStack.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
        double lx = cam.x - pos.getX(), ly = cam.y - pos.getY(), lz = cam.z - pos.getZ();
        if (state.highContrast()) {
            draw(buffers.getBuffer(RenderTypes.secondaryBlockOutline()), poseStack.last(), outline, lx, ly, lz, 0xFF000000, 7.0f);
        }
        int color = state.highContrast() ? -11010079 : ARGB.black(102);
        draw(buffers.getBuffer(RenderTypes.lines()), poseStack.last(), outline, lx, ly, lz, color, width);
        poseStack.popPose();
        return false;
    }


    private static void draw(VertexConsumer buffer, PoseStack.Pose pose, OutlineEdges.Outline outline,
                             double cx, double cy, double cz, int color, float width) {
        float[] c = outline.creases();
        for (int k = 0; k < c.length; k += 6) {
            line(buffer, pose, c[k], c[k + 1], c[k + 2], c[k + 3], c[k + 4], c[k + 5], color, width);
        }
        OutlineEdges.forSilhouette(outline.silhouette(), cx, cy, cz,
                (x1, y1, z1, x2, y2, z2) -> line(buffer, pose, x1, y1, z1, x2, y2, z2, color, width));
    *///?} elif <1.21.11 {
    /*public static void onHighlight(RenderHighlightEvent.Block event) {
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
    *///?} else {
    /*public static void onExtract(ExtractBlockOutlineRenderStateEvent event) {
        if (!(event.getBlockState().getBlock() instanceof ShapedBlock)) return;
        BlockEntity be = event.getLevel().getBlockEntity(event.getBlockPos());
        if (!(be instanceof ShapedBlockEntity shaped)) return;
        Shape shape = shaped.shape();
        if (!shape.outlineReady()) return; // still being computed in the background: keep the vanilla box
        OutlineEdges.Outline outline = shape.outline(ShapedBlock.orientation(event.getBlockState()));
        BlockPos pos = event.getBlockPos().immutable();

        event.addCustomRenderer((state, buffers, poseStack, translucentPass, levelState) -> {
            if (state.isTranslucent() != translucentPass) return true;
            Vec3 cam = levelState.cameraRenderState.pos;
            Minecraft mc = Minecraft.getInstance();
            float width = mc.getWindow().getAppropriateLineWidth();
            poseStack.pushPose();
            poseStack.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
            double lx = cam.x - pos.getX(), ly = cam.y - pos.getY(), lz = cam.z - pos.getZ();
            if (state.highContrast()) {
                draw(buffers.getBuffer(RenderTypes.secondaryBlockOutline()), poseStack.last(), outline, lx, ly, lz, 0xFF000000, 7.0f);
            }
            int color = state.highContrast() ? -11010079 : ARGB.black(102);
            draw(buffers.getBuffer(RenderTypes.lines()), poseStack.last(), outline, lx, ly, lz, color, width);
            buffers.endLastBatch();
            poseStack.popPose();
            return true;
        });
    }

    private static void draw(VertexConsumer buffer, PoseStack.Pose pose, OutlineEdges.Outline outline,
                             double cx, double cy, double cz, int color, float width) {
        float[] c = outline.creases();
        for (int k = 0; k < c.length; k += 6) {
            line(buffer, pose, c[k], c[k + 1], c[k + 2], c[k + 3], c[k + 4], c[k + 5], color, width);
        }
        OutlineEdges.forSilhouette(outline.silhouette(), cx, cy, cz,
                (x1, y1, z1, x2, y2, z2) -> line(buffer, pose, x1, y1, z1, x2, y2, z2, color, width));
    *///?}
    }

    private static void line(VertexConsumer buffer, PoseStack.Pose pose, float x1, float y1, float z1,
                             //? if <1.21.11 {
                             /*float x2, float y2, float z2, int color) {
                             *///?} else {
                             float x2, float y2, float z2, int color, float width) {
                             //?}
        float nx = x2 - x1, ny = y2 - y1, nz = z2 - z1;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1e-6f) return;
        nx /= len; ny /= len; nz /= len;
        //? if <1.21.1 {
        /*buffer.vertex(pose.pose(), x1, y1, z1).color(color).normal(pose.normal(), nx, ny, nz).endVertex();
        buffer.vertex(pose.pose(), x2, y2, z2).color(color).normal(pose.normal(), nx, ny, nz).endVertex();
        *///?} elif <1.21.11 {
        /*buffer.addVertex(pose, x1, y1, z1).setColor(color).setNormal(pose, nx, ny, nz);
        buffer.addVertex(pose, x2, y2, z2).setColor(color).setNormal(pose, nx, ny, nz);
        *///?} else {
        buffer.addVertex(pose, x1, y1, z1).setColor(color).setNormal(pose, nx, ny, nz).setLineWidth(width);
        buffer.addVertex(pose, x2, y2, z2).setColor(color).setNormal(pose, nx, ny, nz).setLineWidth(width);
        //?}
    }
}
