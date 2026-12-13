package dev.shapescraft.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if forge {
/*import net.minecraftforge.client.extensions.common.IClientBlockExtensions;
*///?} elif fabric {
//?} else {
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
//?}

/**
 * Break particles for shaped blocks. Vanilla spawns a burst for every box of the
 * collision shape, which for a voxelised shape means dozens of bursts; here the block
 * gets one burst over its overall bounds, like a normal block of that size.
 */
//? if forge {
/*public final class ShapedBlockParticles implements IClientBlockExtensions {
    public static final ShapedBlockParticles INSTANCE = new ShapedBlockParticles();
*///?} elif fabric {
/*public final class ShapedBlockParticles {
*///?} else {
final class ShapedBlockParticles implements IClientBlockExtensions {
    static final ShapedBlockParticles INSTANCE = new ShapedBlockParticles();
//?}

    private ShapedBlockParticles() {
    }

    //? if fabric {
    /*public static boolean destroy(BlockState state, Level level, BlockPos pos, ParticleEngine engine) {
    *///?} else {
    @Override
    public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine engine) {
    //?}
        if (!(level instanceof ClientLevel client)) return false;
        VoxelShape shape = state.getShape(level, pos);
        if (shape.isEmpty()) return true;
        AABB box = shape.bounds();
        double dx = Math.min(1, box.getXsize()), dy = Math.min(1, box.getYsize()), dz = Math.min(1, box.getZsize());
        int nx = Math.max(2, Mth.ceil(dx / 0.25)), ny = Math.max(2, Mth.ceil(dy / 0.25)), nz = Math.max(2, Mth.ceil(dz / 0.25));
        for (int i = 0; i < nx; i++) {
            for (int j = 0; j < ny; j++) {
                for (int k = 0; k < nz; k++) {
                    double fx = (i + 0.5) / nx, fy = (j + 0.5) / ny, fz = (k + 0.5) / nz;
                    engine.add(new TerrainParticle(client,
                            pos.getX() + box.minX + fx * dx, pos.getY() + box.minY + fy * dy, pos.getZ() + box.minZ + fz * dz,
                            //? if fabric {
                            /*fx - 0.5, fy - 0.5, fz - 0.5, state, pos));
                            *///?} else {
                            fx - 0.5, fy - 0.5, fz - 0.5, state, pos).updateSprite(state, pos));
                            //?}
                }
            }
        }
        return true;
    }
}
