package dev.shapescraft;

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
    }
}
