package dev.shapescraft.block;

import dev.shapescraft.geom.Shape;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity;
import net.minecraft.server.level.ServerLevel;

/** Remembers the material and shape of a placed piece. */
public class ShapedBlockEntity extends BlockEntity implements RenderDataBlockEntity {
    private ShapeData data = ShapeData.DEFAULT;

    public ShapedBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.SHAPED_BLOCK_ENTITY, pos, state);
    }

    public ShapeData data() {
        return data;
    }

    public Shape shape() {
        return data.shape();
    }

    public BlockState material() {
        return data.material();
    }

    public void setData(ShapeData data) {
        this.data = data;
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            BlockState lit = ShapedBlock.withLight(state, data.light());
            if (lit != state) {
                level.setBlock(worldPosition, lit, Block.UPDATE_ALL);
            } else {
                level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
            }
        }
        onDataChanged();
    }

    private void onDataChanged() {
        if (level == null) return;
        syncLight();
        if (level.isClientSide()) {
            // redraw the chunk section with the new shape
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_IMMEDIATE);
        }
    }

    /**
     * The material decides how much light the piece gives. The value lives in the block state, which
     * the light engine can read off-thread. Pieces made by commands or structures get it on the next tick.
     */
    private void syncLight() {
        if (!(level instanceof ServerLevel server)) return;
        BlockState state = getBlockState();
        BlockState lit = ShapedBlock.withLight(state, data.light());
        if (lit == state) return;
        server.getServer().execute(() -> {
            if (!isRemoved() && server.getBlockState(worldPosition) == state) {
                server.setBlock(worldPosition, lit, Block.UPDATE_ALL);
            }
        });
    }

    @Override
    protected void saveAdditional(CompoundTag output) {
        super.saveAdditional(output);
        output.put(ShapeData.TAG, data.save());
    }

    @Override
    public void load(CompoundTag input) {
        super.load(input);
        ShapeData read = ShapeData.read(input);
        data = read != null ? read : ShapeData.DEFAULT;
        syncLight();
        onDataChanged();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        // only the shape data; the client needs nothing else
        CompoundTag tag = new CompoundTag();
        tag.put(ShapeData.TAG, data.save());
        return tag;
    }

    /** Handed to the client renderer. */
    @Override
    public ShapeData getRenderData() {
        return data;
    }
}
