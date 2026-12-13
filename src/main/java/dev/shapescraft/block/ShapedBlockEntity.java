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
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

/** Remembers the material and shape of a placed piece. Never ticks. */
public class ShapedBlockEntity extends BlockEntity {
    /** Model data handed to the client renderer. */
    public static final ModelProperty<ShapeData> SHAPE_PROPERTY = new ModelProperty<>();

    private ShapeData data = ShapeData.DEFAULT;

    public ShapedBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.SHAPED_BLOCK_ENTITY.get(), pos, state);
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
        onClientDataChanged();
    }

    private void onClientDataChanged() {
        if (level != null && level.isClientSide()) {
            requestModelDataUpdate();
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        syncLight();
    }

    /**
     * Pieces made by commands or structures come without the light of their material in the
     * block state; fix that on the next server tick. Chunks that load from disk already have it.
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
        onClientDataChanged();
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

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) load(tag);
    }

    @Override
    public ModelData getModelData() {
        return ModelData.builder().with(SHAPE_PROPERTY, data).build();
    }
}
