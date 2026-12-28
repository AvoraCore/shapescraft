package dev.shapescraft;

//? if forge {
/*import dev.shapescraft.client.ShapesCraftClient;
import dev.shapescraft.registry.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ShapesCraft.MOD_ID)
public final class ShapesCraft {
    public static final String MOD_ID = "shapescraft";

    @SuppressWarnings("removal")
    public ShapesCraft() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRegistry.register(modBus);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ShapesCraftClient.init(modBus));
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
*///?} elif <1.21.1 {
/*import dev.shapescraft.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

public final class ShapesCraft implements ModInitializer {
    public static final String MOD_ID = "shapescraft";

    @Override
    public void onInitialize() {
        ModRegistry.register();
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
*///?} elif fabric && <1.21.11 {
/*import dev.shapescraft.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

public final class ShapesCraft implements ModInitializer {
    public static final String MOD_ID = "shapescraft";

    @Override
    public void onInitialize() {
        ModRegistry.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
*///?} elif fabric {
/*import dev.shapescraft.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public final class ShapesCraft implements ModInitializer {
    public static final String MOD_ID = "shapescraft";

    @Override
    public void onInitialize() {
        ModRegistry.register();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
*///?} elif <1.21.11 {
/*import dev.shapescraft.registry.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(ShapesCraft.MOD_ID)
public final class ShapesCraft {
    public static final String MOD_ID = "shapescraft";

    public ShapesCraft(IEventBus modBus) {
        ModRegistry.register(modBus);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
*///?} else {
import dev.shapescraft.registry.ModRegistry;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(ShapesCraft.MOD_ID)
public final class ShapesCraft {
    public static final String MOD_ID = "shapescraft";

    public ShapesCraft(IEventBus modBus) {
        ModRegistry.register(modBus);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
//?}
    }
}
