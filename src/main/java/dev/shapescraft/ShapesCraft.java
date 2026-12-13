package dev.shapescraft;

import dev.shapescraft.client.ShapesCraftClient;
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
    }
}
