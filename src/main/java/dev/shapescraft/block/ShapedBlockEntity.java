package dev.shapescraft.block;

import dev.shapescraft.geom.Shape;
//? if <1.21.1 {
//?} else {
import dev.shapescraft.geom.ShapeLibrary;
//?}
import dev.shapescraft.item.ShapeData;
import dev.shapescraft.registry.ModRegistry;
import net.minecraft.core.BlockPos;
//? if <1.21.1 {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
*///?} elif <1.21.5 {
/*import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
*///?} else {
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
//?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
//? if forge {
/*import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

/^* Remembers the material and shape of a placed piece. Never ticks. ^/
public class ShapedBlockEntity extends BlockEntity {
    /^* Model data handed to the client renderer. ^/
    public static final ModelProperty<ShapeData> SHAPE_PROPERTY = new ModelProperty<>();

*///?} elif fabric && >=26.3 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity;
import net.minecraft.server.level.ServerLevel;

/^* Remembers the material and shape of a placed piece. ^/
public class ShapedBlockEntity extends BlockEntity implements RenderDataBlockEntity {
*///?} elif fabric && <1.21.11 {
/*import net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity;
import net.minecraft.server.level.ServerLevel;

/^* Remembers the material and shape of a placed piece. ^/
public class ShapedBlockEntity extends BlockEntity implements RenderDataBlockEntity {
*///?} elif fabric {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity;
import net.minecraft.server.level.ServerLevel;

/^* Remembers the material and shape of a placed piece. ^/
public class ShapedBlockEntity extends BlockEntity implements RenderDataBlockEntity {
*///?} elif <1.21.5 {
/*import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

/^* Remembers the material and shape of a placed piece. ^/
public class ShapedBlockEntity extends BlockEntity {
    /^* Model data handed to the client renderer. ^/
    public static final ModelProperty<ShapeData> SHAPE_PROPERTY = new ModelProperty<>();

*///?} elif <1.21.6 {
/*import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelProperty;

/^* Remembers the material and shape of a placed piece. ^/
public class ShapedBlockEntity extends BlockEntity {
    /^* Model data handed to the client renderer. ^/
    public static final ModelProperty<ShapeData> SHAPE_PROPERTY = new ModelProperty<>();

*///?} else {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelProperty;

/** Remembers the material and shape of a placed piece. */
public class ShapedBlockEntity extends BlockEntity {
    /** Model data handed to the client renderer. */
    public static final ModelProperty<ShapeData> SHAPE_PROPERTY = new ModelProperty<>();

//?}
    private ShapeData data = ShapeData.DEFAULT;

    public ShapedBlockEntity(BlockPos pos, BlockState state) {
        //? if fabric {
        /*super(ModRegistry.SHAPED_BLOCK_ENTITY, pos, state);
        *///?} else {
        super(ModRegistry.SHAPED_BLOCK_ENTITY.get(), pos, state);
        //?}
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
        //? if forge {
        /*if (level != null && !level.isClientSide()) {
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
        *///?} elif <1.21.1 {
        /*if (level != null && !level.isClientSide()) {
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
        *///?} elif neoforge {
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
        //?} elif <1.21.4 {
        /*if (level != null) {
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
        *///?} else {
        /*if (level != null) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
        }
        onDataChanged();
    }

    private void onDataChanged() {
        if (level == null) return;
        // also on the server, so pieces placed by commands or structures light up right away
        syncLight();
        if (level.isClientSide()) {
        *///?}
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_IMMEDIATE);
        }
    }

    //? if forge {
    /*@Override
    public void onLoad() {
        super.onLoad();
        syncLight();
    }

    /^*
     * Pieces made by commands or structures come without the light of their material in the
     * block state; fix that on the next server tick. Chunks that load from disk already have it.
     ^/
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
    *///?} elif <1.21.1 {
    /*/^*
     * The material decides how much light the piece gives. The value lives in the block state, which
     * the light engine can read off-thread. Pieces made by commands or structures get it on the next tick.
     ^/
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
    *///?} elif fabric && <1.21.4 {
    /*/^*
     * The material decides how much light the piece gives. The value lives in the block state, which
     * the light engine can read off-thread. Pieces made by commands or structures get it on the next tick.
     ^/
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
    *///?} elif fabric && <1.21.5 {
    /*/^*
     * The material decides how much light the piece gives. The light is part of the block state,
     * so the light engine can read it off-thread; a mismatch is fixed on the next server tick.
     ^/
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
    *///?} elif <1.21.5 {
    /*/^*
     * The material decides how much light the piece gives. The value is kept in the chunk's
     * auxiliary light manager: the server computes light off-thread, where block entities cannot
     * be read. Changing the value also redoes the light around the piece.
     ^/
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
    *///?} elif fabric && <1.21.11 {
    /*/^*
     * The material decides how much light the piece gives. The light is part of the block state,
     * so the light engine can read it off-thread; a mismatch is fixed on the next server tick.
     ^/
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
        output.store("shape_data", ShapeData.CODEC, data);
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        data = input.read("shape_data", ShapeData.CODEC).orElse(ShapeData.DEFAULT);
        if (ShapeLibrary.byId(data.shapeId()) == null) {
            data = new ShapeData(ShapeData.DEFAULT.shapeId(), data.material());
        }
        onDataChanged();
    *///?} elif fabric {
    /*/^*
     * The material decides how much light the piece gives. The light is part of the block state,
     * so the light engine can read it off-thread; a mismatch is fixed on the next server tick.
     ^/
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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("shape_data", ShapeData.CODEC, data);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        data = input.read("shape_data", ShapeData.CODEC).orElse(ShapeData.DEFAULT);
        if (ShapeLibrary.byId(data.shapeId()) == null) {
            data = new ShapeData(ShapeData.DEFAULT.shapeId(), data.material());
        }
        onDataChanged();
    *///?} elif <1.21.6 {
    /*/^*
     * The material decides how much light the piece gives. The value is kept in the chunk's
     * auxiliary light manager: the server computes light off-thread, where block entities cannot
     * be read. Changing the value also redoes the light around the piece.
     ^/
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
        output.store("shape_data", ShapeData.CODEC, data);
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        data = input.read("shape_data", ShapeData.CODEC).orElse(ShapeData.DEFAULT);
        if (ShapeLibrary.byId(data.shapeId()) == null) {
            data = new ShapeData(ShapeData.DEFAULT.shapeId(), data.material());
        }
        onDataChanged();
    *///?} else {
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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("shape_data", ShapeData.CODEC, data);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        data = input.read("shape_data", ShapeData.CODEC).orElse(ShapeData.DEFAULT);
        if (ShapeLibrary.byId(data.shapeId()) == null) {
            data = new ShapeData(ShapeData.DEFAULT.shapeId(), data.material());
        }
        onDataChanged();
    //?}
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    //? if forge {
    /*public CompoundTag getUpdateTag() {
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
    *///?} elif <1.21.1 {
    /*public CompoundTag getUpdateTag() {
        // only the shape data; the client needs nothing else
        CompoundTag tag = new CompoundTag();
        tag.put(ShapeData.TAG, data.save());
        return tag;
    }

    /^* Handed to the client renderer. ^/
    @Override
    public ShapeData getRenderData() {
        return data;
    *///?} elif fabric && <1.21.4 {
    /*public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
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

    /^* Handed to the client renderer. ^/
    @Override
    public ShapeData getRenderData() {
        return data;
    *///?} elif fabric && <1.21.5 {
    /*public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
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

    @Override
    public ShapeData getRenderData() {
        return data;
    *///?} elif <1.21.5 {
    /*public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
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
    *///?} elif fabric && <1.21.11 {
    /*public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModRegistry.SHAPE_DATA, data);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        data = components.getOrDefault(ModRegistry.SHAPE_DATA, ShapeData.DEFAULT);
        syncLight();
    }

    @Override
    public void removeComponentsFromTag(CompoundTag output) {
        super.removeComponentsFromTag(output);
        output.remove("shape_data");
    }

    @Override
    public ShapeData getRenderData() {
        return data;
    *///?} elif fabric {
    /*public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModRegistry.SHAPE_DATA, data);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        data = components.getOrDefault(ModRegistry.SHAPE_DATA, ShapeData.DEFAULT);
        syncLight();
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("shape_data");
    }

    @Override
    public ShapeData getRenderData() {
        return data;
    *///?} elif <1.21.6 {
    /*public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModRegistry.SHAPE_DATA.get(), data);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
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
    *///?} else {
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModRegistry.SHAPE_DATA.get(), data);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        data = components.getOrDefault(ModRegistry.SHAPE_DATA.get(), ShapeData.DEFAULT);
        relight();
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("shape_data");
    }

    @Override
    public ModelData getModelData() {
        return ModelData.of(SHAPE_PROPERTY, data);
    //?}
    }
}
