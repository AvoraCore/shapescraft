package dev.shapescraft.client;

import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BakedQuad;

/** How one texture layer of a material side is drawn: sprite, render layer, tint and lighting. */
public record FaceMaterial(TextureAtlasSprite sprite, ChunkSectionLayer layer, int tintIndex, boolean shade,
                           int lightEmission, boolean ambientOcclusion) {

    static FaceMaterial of(BakedQuad quad, ChunkSectionLayer layer, boolean ambientOcclusion) {
        return new FaceMaterial(quad.sprite(), layer, quad.tintIndex(), quad.shade(), quad.lightEmission(), ambientOcclusion);
    }

    /** The same material, unshaded by direction and without block AO; the quad carries its own shading. */
    FaceMaterial curved() {
        return new FaceMaterial(sprite, layer, tintIndex, false, lightEmission, false);
    }
}
