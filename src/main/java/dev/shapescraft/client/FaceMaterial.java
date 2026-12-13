//? if >=26.1.2 {
//?} elif fabric && <1.21.4 {
/*package dev.shapescraft.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BakedQuad;

/^* How one texture layer of a material side is drawn: sprite, render layer, tint and lighting. ^/
public record FaceMaterial(TextureAtlasSprite sprite, RenderType layer, int tintIndex, boolean shade,
                           int lightEmission, boolean ambientOcclusion) {

    static FaceMaterial of(BakedQuad quad, RenderType layer) {
        return new FaceMaterial(quad.getSprite(), layer, quad.getTintIndex(), quad.isShade(), 0, true);
    }

    /^* The same material, unshaded by direction and without block AO; the quad carries its own shading. ^/
    FaceMaterial curved() {
        return new FaceMaterial(sprite, layer, tintIndex, false, lightEmission, false);
    }
}
*///?} elif <1.21.3 {
/*package dev.shapescraft.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BakedQuad;

/^* How one texture layer of a material side is drawn: sprite, render layer, tint and lighting. ^/
public record FaceMaterial(TextureAtlasSprite sprite, RenderType layer, int tintIndex, boolean shade,
                           int lightEmission, boolean ambientOcclusion) {

    static FaceMaterial of(BakedQuad quad, RenderType layer) {
        return new FaceMaterial(quad.getSprite(), layer, quad.getTintIndex(), quad.isShade(), 0, quad.hasAmbientOcclusion());
    }

    /^* The same material, unshaded by direction and without block AO; the quad carries its own shading. ^/
    FaceMaterial curved() {
        return new FaceMaterial(sprite, layer, tintIndex, false, lightEmission, false);
    }
}
*///?} elif fabric && <1.21.5 {
/*package dev.shapescraft.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BakedQuad;

/^* How one texture layer of a material side is drawn: sprite, render layer, tint and lighting. ^/
public record FaceMaterial(TextureAtlasSprite sprite, RenderType layer, int tintIndex, boolean shade,
                           int lightEmission, boolean ambientOcclusion) {

    static FaceMaterial of(BakedQuad quad, RenderType layer, boolean ambientOcclusion) {
        return new FaceMaterial(quad.getSprite(), layer, quad.getTintIndex(), quad.isShade(), quad.getLightEmission(), ambientOcclusion);
    }

    /^* The same material, unshaded by direction and without block AO; the quad carries its own shading. ^/
    FaceMaterial curved() {
        return new FaceMaterial(sprite, layer, tintIndex, false, lightEmission, false);
    }
}
*///?} elif <1.21.5 {
/*package dev.shapescraft.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BakedQuad;

/^* How one texture layer of a material side is drawn: sprite, render layer, tint and lighting. ^/
public record FaceMaterial(TextureAtlasSprite sprite, RenderType layer, int tintIndex, boolean shade,
                           int lightEmission, boolean ambientOcclusion) {

    static FaceMaterial of(BakedQuad quad, RenderType layer) {
        return new FaceMaterial(quad.getSprite(), layer, quad.getTintIndex(), quad.isShade(), quad.getLightEmission(), quad.hasAmbientOcclusion());
    }

    /^* The same material, unshaded by direction and without block AO; the quad carries its own shading. ^/
    FaceMaterial curved() {
        return new FaceMaterial(sprite, layer, tintIndex, false, lightEmission, false);
    }
}
*///?} elif fabric && <1.21.11 {
/*package dev.shapescraft.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BakedQuad;

/^* How one texture layer of a material side is drawn: sprite, render layer, tint and lighting. ^/
public record FaceMaterial(TextureAtlasSprite sprite, RenderType layer, int tintIndex, boolean shade,
                           int lightEmission, boolean ambientOcclusion) {

    static FaceMaterial of(BakedQuad quad, RenderType layer, boolean ambientOcclusion) {
        return new FaceMaterial(quad.sprite(), layer, quad.tintIndex(), quad.shade(), quad.lightEmission(), ambientOcclusion);
    }

    /^* The same material, unshaded by direction and without block AO; the quad carries its own shading. ^/
    FaceMaterial curved() {
        return new FaceMaterial(sprite, layer, tintIndex, false, lightEmission, false);
    }
}
*///?} elif fabric {
/*package dev.shapescraft.client;

import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BakedQuad;

/^* How one texture layer of a material side is drawn: sprite, render layer, tint and lighting. ^/
public record FaceMaterial(TextureAtlasSprite sprite, ChunkSectionLayer layer, int tintIndex, boolean shade,
                           int lightEmission, boolean ambientOcclusion) {

    static FaceMaterial of(BakedQuad quad, ChunkSectionLayer layer, boolean ambientOcclusion) {
        return new FaceMaterial(quad.sprite(), layer, quad.tintIndex(), quad.shade(), quad.lightEmission(), ambientOcclusion);
    }

    /^* The same material, unshaded by direction and without block AO; the quad carries its own shading. ^/
    FaceMaterial curved() {
        return new FaceMaterial(sprite, layer, tintIndex, false, lightEmission, false);
    }
}
*///?} elif <1.21.6 {
/*package dev.shapescraft.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BakedQuad;

/^* How one texture layer of a material side is drawn: sprite, render layer, tint and lighting. ^/
public record FaceMaterial(TextureAtlasSprite sprite, RenderType layer, int tintIndex, boolean shade,
                           int lightEmission, boolean ambientOcclusion) {

    static FaceMaterial of(BakedQuad quad, RenderType layer) {
        return new FaceMaterial(quad.sprite(), layer, quad.tintIndex(), quad.shade(), quad.lightEmission(), quad.hasAmbientOcclusion());
    }

    /^* The same material, unshaded by direction and without block AO; the quad carries its own shading. ^/
    FaceMaterial curved() {
        return new FaceMaterial(sprite, layer, tintIndex, false, lightEmission, false);
    }
}
*///?} else {
/*package dev.shapescraft.client;

import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BakedQuad;

/^* How one texture layer of a material side is drawn: sprite, render layer, tint and lighting. ^/
public record FaceMaterial(TextureAtlasSprite sprite, ChunkSectionLayer layer, int tintIndex, boolean shade,
                           int lightEmission, boolean ambientOcclusion) {

    static FaceMaterial of(BakedQuad quad, ChunkSectionLayer layer) {
        return new FaceMaterial(quad.sprite(), layer, quad.tintIndex(), quad.shade(), quad.lightEmission(), quad.hasAmbientOcclusion());
    }

    /^* The same material, unshaded by direction and without block AO; the quad carries its own shading. ^/
    FaceMaterial curved() {
        return new FaceMaterial(sprite, layer, tintIndex, false, lightEmission, false);
    }
}
*///?}
