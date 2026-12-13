package dev.shapescraft.block;

import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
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
        if (level != null) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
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
        BlockState lit = ShapedBlock.withLight(state, data.material().getLightEmission());
        if (lit == state) return;
        server.getServer().execute(() -> {
            if (!isRemoved() && server.getBlockState(worldPosition) == state) {
                server.setBlock(worldPosition, lit, Block.UPDATE_ALL);
            }
        });
    }

    @Override
    protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        ShapeData.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), data).ifSuccess(tag -> output.put("shape_data", tag));
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        data = input.contains("shape_data") ? ShapeData.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), input.get("shape_data")).result().orElse(ShapeData.DEFAULT) : ShapeData.DEFAULT;
        if (ShapeLibrary.byId(data.shapeId()) == null) {
            data = new ShapeData(ShapeData.DEFAULT.shapeId(), data.material());
        }
        onDataChanged();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModRegistry.SHAPE_DATA, data);
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
        super.applyImplicitComponents(components);
        data = components.getOrDefault(ModRegistry.SHAPE_DATA, ShapeData.DEFAULT);
        syncLight();
    }

    @Override
    public void removeComponentsFromTag(CompoundTag output) {
        super.removeComponentsFromTag(output);
        output.remove("shape_data");
    }

    /** Handed to the client renderer. */
    @Override
    public ShapeData getRenderData() {
        return data;
    }
}
