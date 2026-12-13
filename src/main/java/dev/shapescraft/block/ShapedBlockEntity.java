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
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

/** Remembers the material and shape of a placed piece. */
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
        if (level != null) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
        }
        onDataChanged();
    }

    private void onDataChanged() {
        if (level == null) return;
        // also on the server, so pieces placed by commands or structures light up right away
        relight();
        if (level.isClientSide()) {
            requestModelDataUpdate();
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_IMMEDIATE);
        }
    }

    /**
     * The material decides how much light the piece gives. The value is kept in the chunk's
     * auxiliary light manager: the server computes light off-thread, where block entities cannot
     * be read. Changing the value also redoes the light around the piece.
     */
    private void relight() {
        if (level == null) return;
        AuxiliaryLightManager lights = level.getAuxLightManager(worldPosition);
        if (lights != null) {
            lights.setLightAt(worldPosition, data.material().getLightEmission(level, worldPosition));
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        // pieces saved before their light was kept in the chunk get it when they load
        relight();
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
        components.set(ModRegistry.SHAPE_DATA.get(), data);
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
        super.applyImplicitComponents(components);
        data = components.getOrDefault(ModRegistry.SHAPE_DATA.get(), ShapeData.DEFAULT);
        relight();
    }

    @Override
    public void removeComponentsFromTag(CompoundTag output) {
        super.removeComponentsFromTag(output);
        output.remove("shape_data");
    }

    @Override
    public ModelData getModelData() {
        return ModelData.of(SHAPE_PROPERTY, data);
    }
}
