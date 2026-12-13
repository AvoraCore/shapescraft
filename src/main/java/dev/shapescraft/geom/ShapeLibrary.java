package dev.shapescraft.geom;

import static dev.shapescraft.geom.MeshBuilder.arc;
import static dev.shapescraft.geom.MeshBuilder.clipUnit;
import static dev.shapescraft.geom.MeshBuilder.p;
import static dev.shapescraft.geom.MeshBuilder.pts;

import dev.shapescraft.geom.MeshBuilder.Axis;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * All shapes the Shaping Table can produce. Every shape is modelled facing north: its
 * back (the tall or solid side) is at z = 0, its front at z = 1, the left side at x = 0,
 * resting on the floor at y = 0.
 *
 * <p>Profiles for {@link Axis#X} are side views in (z, y), for {@link Axis#Z} front views
 * in (x, y) and for {@link Axis#Y} top views in (x, z).
 *
 * <p>Railings sit on the back edge of their block (z = 0..6/16) and banisters on the left
 * edge (x = 0..6/16), with the stairs climbing towards the back.
 */
public final class ShapeLibrary {
    private static final Map<String, Shape> BY_ID = new LinkedHashMap<>();
    private static final List<Shape> ALL = new ArrayList<>();

    private static final float S = 1f / 16f;

    private static MeshBuilder m() {
        return MeshBuilder.create();
    }

    // =====================================================================================
    // basic
    // =====================================================================================
    public static final Shape SLAB = add("slab", ShapeCategory.BASIC, 2, m().box16(0, 0, 0, 16, 8, 16));
    public static final Shape STAIRS = add("stairs", ShapeCategory.BASIC, 1,
            m().box16(0, 0, 0, 16, 8, 16).box16(0, 8, 0, 16, 16, 8));
    public static final Shape STAIRS_OUTER_CORNER = add("stairs_outer_corner", ShapeCategory.BASIC, 1,
            m().box16(0, 0, 0, 16, 8, 16).box16(0, 8, 0, 8, 16, 8));
    public static final Shape STAIRS_INNER_CORNER = add("stairs_inner_corner", ShapeCategory.BASIC, 1,
            m().box16(0, 0, 0, 16, 8, 16).box16(0, 8, 0, 16, 16, 8).box16(0, 8, 8, 8, 16, 16));
    public static final Shape STEPS = add("steps", ShapeCategory.BASIC, 1,
            m().prism(Axis.X, 0, 1, 0, 0, 1, 0, 1, 4 * S, 12 * S, 4 * S, 12 * S, 8 * S, 8 * S, 8 * S, 8 * S, 12 * S, 4 * S, 12 * S, 4 * S, 1, 0, 1));
    public static final Shape CLADDING = add("cladding", ShapeCategory.BASIC, 16, m().box16(0, 0, 0, 16, 16, 1));
    public static final Shape PLATE = add("plate", ShapeCategory.BASIC, 8, m().box16(0, 0, 0, 16, 2, 16));
    public static final Shape SLAB_THIN = add("slab_thin", ShapeCategory.BASIC, 4, m().box16(0, 0, 0, 16, 4, 16));
    public static final Shape SLAB_THICK = add("slab_thick", ShapeCategory.BASIC, 1, m().box16(0, 0, 0, 16, 12, 16));
    public static final Shape VERTICAL_SLAB = add("vertical_slab", ShapeCategory.BASIC, 2, m().box16(0, 0, 0, 16, 16, 8));
    public static final Shape PANEL = add("panel", ShapeCategory.BASIC, 4, m().box16(0, 0, 0, 16, 16, 4));
    public static final Shape QUARTER = add("quarter", ShapeCategory.BASIC, 4, m().box16(0, 0, 0, 16, 8, 8));
    public static final Shape EIGHTH = add("eighth", ShapeCategory.BASIC, 8, m().box16(0, 0, 0, 8, 8, 8));
    public static final Shape NOTCHED_BLOCK = add("notched_block", ShapeCategory.BASIC, 1,
            m().box16(0, 0, 0, 16, 8, 16).box16(0, 8, 0, 16, 16, 8).box16(0, 8, 8, 8, 16, 16));
    public static final Shape LEDGE = add("ledge", ShapeCategory.BASIC, 4, m().box16(0, 0, 0, 16, 4, 8));
    public static final Shape ANGLE = add("angle", ShapeCategory.BASIC, 2,
            m().prism(Axis.X, 0, 1, 0, 0, 1, 0, 1, 4 * S, 4 * S, 4 * S, 4 * S, 1, 0, 1));
    public static final Shape POST = add("post", ShapeCategory.BASIC, 4, m().box16(4, 0, 4, 12, 16, 12));
    public static final Shape POST_THIN = add("post_thin", ShapeCategory.BASIC, 8, m().box16(6, 0, 6, 10, 16, 10));
    public static final Shape CORNER_POST = add("corner_post", ShapeCategory.BASIC, 8, m().box16(0, 0, 0, 4, 16, 4));
    public static final Shape BEAM = add("beam", ShapeCategory.BASIC, 4, m().box16(0, 4, 4, 16, 12, 12));
    public static final Shape BEAM_THIN = add("beam_thin", ShapeCategory.BASIC, 8, m().box16(0, 6, 6, 16, 10, 10));
    public static final Shape FRAME_CUBE = add("frame_cube", ShapeCategory.BASIC, 1, frameCube());

    // =====================================================================================
    // roofs and slopes
    // =====================================================================================
    public static final Shape ROOF_TILE = add("roof_tile", ShapeCategory.SLOPE, 2, m().prism(Axis.X, 0, 1, 0, 0, 1, 0, 0, 1));
    public static final Shape ROOF_OUTER_CORNER = add("roof_outer_corner", ShapeCategory.SLOPE, 2, outerCorner(0, 1));
    public static final Shape ROOF_INNER_CORNER = add("roof_inner_corner", ShapeCategory.SLOPE, 1, innerCorner(0, 1));
    public static final Shape ROOF_RIDGE = add("roof_ridge", ShapeCategory.SLOPE, 2,
            m().prism(Axis.Z, 0, 1, 0, 0, 1, 0, 0.5f, 0.5f));
    public static final Shape ROOF_HIP_RIDGE = add("roof_hip_ridge", ShapeCategory.SLOPE, 2,
            m().heightfield(Axis.Y, 4, (x, z) -> 0.5f - Math.max(Math.abs(x - 0.5f), z - 0.5f), (x, z) -> 0));
    public static final Shape ROOF_VALLEY = add("roof_valley", ShapeCategory.SLOPE, 1,
            m().prism(Axis.Z, 0, 1, 0, 0, 1, 0, 1, 1, 0.5f, 0.5f, 0, 1));
    public static final Shape ROOF_HIP_VALLEY = add("roof_hip_valley", ShapeCategory.SLOPE, 1,
            m().heightfield(Axis.Y, 4, (x, z) -> 0.5f + Math.max(Math.abs(x - 0.5f), 0.5f - z), (x, z) -> 0));
    public static final Shape ROOF_OVERHANG = add("roof_overhang", ShapeCategory.SLOPE, 4, overhangSheet());
    public static final Shape ROOF_OVERHANG_OUTER_CORNER = add("roof_overhang_outer_corner", ShapeCategory.SLOPE, 4,
            overhangOuterCorner());
    public static final Shape ROOF_OVERHANG_INNER_CORNER = add("roof_overhang_inner_corner", ShapeCategory.SLOPE, 2,
            overhangInnerCorner());
    public static final Shape GABLE_OVERHANG_LEFT = add("gable_overhang_left", ShapeCategory.SLOPE, 2,
            overhangSheet().prism(Axis.X, 0, 2 * S, bargeBoard()));
    public static final Shape GABLE_OVERHANG_RIGHT = add("gable_overhang_right", ShapeCategory.SLOPE, 2,
            overhangSheet().prism(Axis.X, 14 * S, 1, bargeBoard()));
    public static final Shape GABLE_OVERHANG_LEFT_END = add("gable_overhang_left_end", ShapeCategory.SLOPE, 2,
            overhangSheet().prism(Axis.X, 0, 2 * S, bargeBoard()).box16(0, 0, 13, 16, 4, 16).box16(0, 0, 10, 2, 8, 16));
    public static final Shape GABLE_OVERHANG_RIGHT_END = add("gable_overhang_right_end", ShapeCategory.SLOPE, 2,
            overhangSheet().prism(Axis.X, 14 * S, 1, bargeBoard()).box16(0, 0, 13, 16, 4, 16).box16(14, 0, 10, 16, 8, 16));
    public static final Shape RIDGE_OVERHANG = add("ridge_overhang", ShapeCategory.SLOPE, 2,
            m().prism(Axis.Z, 0, 1, 0, 0, 0.5f, 0.5f, 1, 0, 0.75f, 0, 0.5f, 0.25f, 0.25f, 0)
                    .prism(Axis.Z, 14 * S, 1, 0, 0, 1, 0, 0.5f, 0.5f));
    public static final Shape VALLEY_OVERHANG = add("valley_overhang", ShapeCategory.SLOPE, 2,
            m().prism(Axis.Z, 0, 1, 0, 1, 0.5f, 0.5f, 1, 1, 1, 0.75f, 0.5f, 0.25f, 0, 0.75f));
    public static final Shape BEVELLED_OUTER_CORNER = add("bevelled_outer_corner", ShapeCategory.SLOPE, 2,
            m().polyhedron(p(0.15f, 0.15f, 0.15f),
                    p(0, 0, 0, 1, 0, 0, 0, 0, 1),
                    p(0, 0, 0, 1, 0, 0, 0, 1, 0),
                    p(0, 0, 0, 0, 0, 1, 0, 1, 0),
                    p(1, 0, 0, 0, 1, 0, 0, 0, 1)));
    public static final Shape BEVELLED_INNER_CORNER = add("bevelled_inner_corner", ShapeCategory.SLOPE, 1,
            m().polyhedron(p(0.4f, 0.4f, 0.4f),
                    p(0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 1),
                    p(0, 0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 0),
                    p(0, 0, 0, 0, 0, 1, 0, 1, 1, 0, 1, 0),
                    p(1, 0, 0, 1, 1, 0, 1, 0, 1),
                    p(0, 1, 0, 1, 1, 0, 0, 1, 1),
                    p(0, 0, 1, 1, 0, 1, 0, 1, 1),
                    p(1, 1, 0, 1, 0, 1, 0, 1, 1)));
    public static final Shape SLOPE_SHALLOW_LOW = add("slope_shallow_low", ShapeCategory.SLOPE, 4,
            m().prism(Axis.X, 0, 1, 0, 0, 1, 0, 0, 0.5f));
    public static final Shape SLOPE_SHALLOW_HIGH = add("slope_shallow_high", ShapeCategory.SLOPE, 2,
            m().prism(Axis.X, 0, 1, 0, 0, 1, 0, 1, 0.5f, 0, 1));
    public static final Shape SLOPE_SHALLOW_OUTER_LOW = add("slope_shallow_outer_low", ShapeCategory.SLOPE, 4, outerCorner(0, 0.5f));
    public static final Shape SLOPE_SHALLOW_INNER_LOW = add("slope_shallow_inner_low", ShapeCategory.SLOPE, 2, innerCorner(0, 0.5f));
    public static final Shape SLOPE_SHALLOW_OUTER_HIGH = add("slope_shallow_outer_high", ShapeCategory.SLOPE, 2, outerCorner(0.5f, 1));
    public static final Shape SLOPE_SHALLOW_INNER_HIGH = add("slope_shallow_inner_high", ShapeCategory.SLOPE, 1, innerCorner(0.5f, 1));
    public static final Shape SLOPE_STEEP_LOW = add("slope_steep_low", ShapeCategory.SLOPE, 2,
            m().prism(Axis.X, 0, 1, 0, 0, 1, 0, 0.5f, 1, 0, 1));
    public static final Shape SLOPE_STEEP_HIGH = add("slope_steep_high", ShapeCategory.SLOPE, 4,
            m().prism(Axis.X, 0, 1, 0, 0, 0.5f, 0, 0, 1));
    public static final Shape SLOPE_STRIP = add("slope_strip", ShapeCategory.SLOPE, 4,
            m().prism(Axis.X, 0, 0.5f, 0, 0, 1, 0, 0, 1));
    public static final Shape WEDGE = add("wedge", ShapeCategory.SLOPE, 2, m().prism(Axis.Y, 0, 1, 0, 0, 1, 0, 0, 1));
    public static final Shape GABLE_PEAK = add("gable_peak", ShapeCategory.SLOPE, 1, m().prism(Axis.Z, 0, 1, 0, 0, 1, 0, 0.5f, 1));
    public static final Shape PYRAMID = add("pyramid", ShapeCategory.SLOPE, 2, pyramid(0.5f));
    public static final Shape PYRAMID_TALL = add("pyramid_tall", ShapeCategory.SLOPE, 1, pyramid(1));
    public static final Shape GUTTER = add("gutter", ShapeCategory.SLOPE, 4,
            m().prism(Axis.X, 0, 1, pts(arc(0.5f, 0.5f, 0.5f, 180, 360, 12), arc(0.5f, 0.5f, 6 * S, 360, 180, 12))));

    // =====================================================================================
    // round
    // =====================================================================================
    public static final Shape CYLINDER = add("cylinder", ShapeCategory.ROUND, 1, m().prism(Axis.Y, 0, 1, circle(0.5f, 0.5f, 0.5f, 20)));
    public static final Shape HALF_CYLINDER = add("half_cylinder", ShapeCategory.ROUND, 2,
            m().prism(Axis.X, 0, 1, arc(0.5f, 0, 0.5f, 0, 180, 12)));
    public static final Shape QUARTER_CYLINDER = add("quarter_cylinder", ShapeCategory.ROUND, 2,
            m().prism(Axis.X, 0, 1, pts(p(0, 0), arc(0, 0, 1, 0, 90, 12))));
    public static final Shape ROUND_OUTER_CORNER = add("round_outer_corner", ShapeCategory.ROUND, 1,
            m().prism(Axis.Y, 0, 1, pts(p(0, 0), arc(0, 0, 1, 0, 90, 12))));
    public static final Shape ROUND_INNER_CORNER = add("round_inner_corner", ShapeCategory.ROUND, 1,
            m().prism(Axis.Y, 0, 1, pts(p(0, 0), arc(1, 1, 1, 270, 180, 12))));
    public static final Shape ROUND_PILLAR = add("round_pillar", ShapeCategory.ROUND, 1, m().prism(Axis.Y, 0, 1, circle(0.5f, 0.5f, 6 * S, 16)));
    public static final Shape ROUND_POST = add("round_post", ShapeCategory.ROUND, 2, m().prism(Axis.Y, 0, 1, circle(0.5f, 0.5f, 4 * S, 14)));
    public static final Shape ROUND_POLE = add("round_pole", ShapeCategory.ROUND, 8, m().prism(Axis.Y, 0, 1, circle(0.5f, 0.5f, 2 * S, 10)));
    public static final Shape SPHERE = add("sphere", ShapeCategory.ROUND, 1,
            m().polyhedron(p(0.5f, 0.5f, 0.5f), sphereQuads(0.5f, 0.5f, 0.5f, 0.5f, 0, 180, 0, 360, 16, 32).toArray(float[][]::new)));
    public static final Shape HEMISPHERE = add("hemisphere", ShapeCategory.ROUND, 2, hemisphere());
    public static final Shape QUARTER_SPHERE = add("quarter_sphere", ShapeCategory.ROUND, 2, quarterSphere());
    public static final Shape QUARTER_HEMISPHERE = add("quarter_hemisphere", ShapeCategory.ROUND, 2, sphereEighth());
    public static final Shape ROUND_OUTER_CORNER_CAP = add("round_outer_corner_cap", ShapeCategory.ROUND, 2,
            m().stripField(Axis.Y, 1, 0, 0, quarterRound(), new float[]{1, -1, 0})
                    .stripField(Axis.Y, 0, 1, 0, quarterRound(), new float[]{-1, 1, 0}));
    public static final Shape ROUND_INNER_CORNER_CAP = add("round_inner_corner_cap", ShapeCategory.ROUND, 1,
            m().prism(Axis.X, 0, 1, pts(p(0, 0), arc(0, 0, 1, 0, 90, 12)))
                    .prism(Axis.Z, 0, 1, pts(p(0, 0), arc(0, 0, 1, 0, 90, 12))));
    public static final Shape ROUND_PILLAR_BASE = add("round_pillar_base", ShapeCategory.ROUND, 1,
            lathe(m(), 0.5f, 0.5f, pillarFoot(), 20));
    public static final Shape COLUMN_FLUTED = add("column_fluted", ShapeCategory.ROUND, 1,
            m().prism(Axis.Y, 0, 1, fluted(0.5f, 0.5f, 6 * S, 0.8f * S, 12)));
    public static final Shape PILLAR_OCTAGON = add("pillar_octagon", ShapeCategory.ROUND, 1,
            m().prism(Axis.Y, 0, 1, octagon(0.5f, 0.5f, 7 * S)));
    public static final Shape PIPE = add("pipe", ShapeCategory.ROUND, 4, m().prism(Axis.X, 0, 1, circle(0.5f, 0.5f, 4 * S, 14)));
    public static final Shape ROUND_PLATE = add("round_plate", ShapeCategory.ROUND, 8, m().prism(Axis.Y, 0, 2 * S, circle(0.5f, 0.5f, 0.5f, 20)));
    public static final Shape ROUND_CORNER_SMALL = add("round_corner_small", ShapeCategory.ROUND, 2,
            m().prism(Axis.Y, 0, 1, pts(p(0, 0), arc(0, 0, 0.5f, 0, 90, 8))));
    public static final Shape HALF_ROUND_WALL = add("half_round_wall", ShapeCategory.ROUND, 2,
            m().prism(Axis.Y, 0, 1, arc(0.5f, 0, 0.5f, 0, 180, 12)));
    public static final Shape BULLNOSE_SMALL = add("bullnose_small", ShapeCategory.ROUND, 4,
            m().prism(Axis.X, 0, 1, pts(p(0, 0), arc(0, 0, 0.5f, 0, 90, 8))));
    public static final Shape SPHERE_COVE = add("sphere_cove", ShapeCategory.ROUND, 2, sphereCove());
    public static final Shape CONE = add("cone", ShapeCategory.ROUND, 2, cone());

    // =====================================================================================
    // arches
    // =====================================================================================
    public static final Shape ARCH_D1 = add("arch_d1", ShapeCategory.ARCH, 1,
            m().prism(Axis.Z, 0, 1, pts(arc(0.5f, 0, 0.5f, 180, 0, 12), p(1, 1, 0, 1))));
    public static final Shape ARCH_D2 = add("arch_d2", ShapeCategory.ARCH, 1,
            m().prism(Axis.Z, 0, 1, pts(arc(1, 0, 1, 180, 90, 12), p(0, 1))));
    public static final Shape ARCH_D3_A = add("arch_d3_a", ShapeCategory.ARCH, 1,
            m().prism(Axis.Z, 0, 1, pts(arc(1.5f, 0, 1.5f, 180, 138.19f, 8), p(0, 1))));
    public static final Shape ARCH_D3_B = add("arch_d3_b", ShapeCategory.ARCH, 1,
            m().prism(Axis.Z, 0, 1, pts(p(0, 0), arc(1.5f, -1, 1.5f, 138.19f, 109.47f, 6), p(1, 1, 0, 1))));
    public static final Shape ARCH_D3_C = add("arch_d3_c", ShapeCategory.ARCH, 1,
            m().prism(Axis.Z, 0, 1, pts(arc(0.5f, -1, 1.5f, 109.47f, 70.53f, 8), p(1, 1, 0, 1))));
    public static final Shape ARCH_D4_A = add("arch_d4_a", ShapeCategory.ARCH, 1,
            m().prism(Axis.Z, 0, 1, pts(arc(2, 0, 2, 180, 150, 6), p(0, 1))));
    public static final Shape ARCH_D4_B = add("arch_d4_b", ShapeCategory.ARCH, 1,
            m().prism(Axis.Z, 0, 1, pts(p(0, 0), arc(2, -1, 2, 150, 120, 6), p(1, 1, 0, 1))));
    public static final Shape ARCH_D4_C = add("arch_d4_c", ShapeCategory.ARCH, 1,
            m().prism(Axis.Z, 0, 1, pts(p(0, 1), arc(1, -1, 2, 90, 120, 6))));
    public static final Shape ARCH_SLIM = add("arch_slim", ShapeCategory.ARCH, 4,
            m().prism(Axis.Z, 6 * S, 10 * S, pts(p(0, 0), arc(0.5f, 0, 6 * S, 180, 0, 12), p(1, 0, 1, 1, 0, 1))));
    public static final Shape ARCH_POINTED = add("arch_pointed", ShapeCategory.ARCH, 1,
            m().prism(Axis.Z, 0, 1, pts(p(0, 0), arc(14 * S, 0, 12 * S, 180, 120, 8), arc(2 * S, 0, 12 * S, 60, 0, 8), p(1, 0, 1, 1, 0, 1))));
    public static final Shape ARCH_SEGMENTAL = add("arch_segmental", ShapeCategory.ARCH, 1,
            m().prism(Axis.Z, 0, 1, pts(p(0, 0), arc(0.5f, -0.5f, 10 * S, 126.87f, 53.13f, 10), p(1, 0, 1, 1, 0, 1))));
    public static final Shape ARCH_BAND = add("arch_band", ShapeCategory.ARCH, 2,
            m().prism(Axis.Z, 0, 1, pts(arc(1, 0, 1, 180, 90, 12), arc(1, 0, 1 - 4 * S, 90, 180, 12))));

    // =====================================================================================
    // classical orders, entablature and mouldings
    // =====================================================================================
    public static final Shape DORIC_CAPITAL = add("doric_capital", ShapeCategory.CLASSIC, 1,
            m().prism(Axis.Y, 0, 8 * S, circle(0.5f, 0.5f, 6 * S, 16))
                    .prism(Axis.Y, 8 * S, 9 * S, circle(0.5f, 0.5f, 6.5f * S, 16))
                    .prism(Axis.Y, 9 * S, 11 * S, circle(0.5f, 0.5f, 7.25f * S, 16))
                    .prism(Axis.Y, 11 * S, 12 * S, circle(0.5f, 0.5f, 7.75f * S, 16))
                    .box16(0, 12, 0, 16, 16, 16));
    public static final Shape IONIC_CAPITAL = add("ionic_capital", ShapeCategory.CLASSIC, 1, ionicCapital());
    public static final Shape CORINTHIAN_CAPITAL = add("corinthian_capital", ShapeCategory.CLASSIC, 1, corinthianCapital());
    public static final Shape TRIGLYPH = add("triglyph", ShapeCategory.CLASSIC, 1,
            m().box16(0, 0, 0, 16, 16, 12).box16(0, 13, 12, 16, 16, 16)
                    .box16(1, 0, 12, 4, 13, 15).box16(6.5f, 0, 12, 9.5f, 13, 15).box16(12, 0, 12, 15, 13, 15));
    public static final Shape TRIGLYPH_CORNER = add("triglyph_corner", ShapeCategory.CLASSIC, 1,
            m().box16(0, 0, 0, 12, 16, 12).box16(0, 13, 12, 16, 16, 16).box16(12, 13, 0, 16, 16, 12)
                    .box16(1, 0, 12, 4, 13, 15).box16(6.5f, 0, 12, 9.5f, 13, 15)
                    .box16(12, 0, 1, 15, 13, 4).box16(12, 0, 6.5f, 15, 13, 9.5f)
                    .box16(12, 0, 12, 15, 13, 15));
    public static final Shape METOPE = add("metope", ShapeCategory.CLASSIC, 1,
            m().box16(0, 0, 0, 16, 16, 12).box16(0, 13, 12, 16, 16, 16)
                    .prism(Axis.Z, 12 * S, 14 * S, circle(0.5f, 6.5f * S, 4 * S, 12))
                    .prism(Axis.Z, 14 * S, 15 * S, circle(0.5f, 6.5f * S, 2 * S, 8)));
    public static final Shape ARCHITRAVE = add("architrave", ShapeCategory.CLASSIC, 1,
            m().box16(0, 0, 0, 16, 5, 10).box16(0, 5, 0, 16, 10, 12).box16(0, 10, 0, 16, 14, 14).box16(0, 14, 0, 16, 16, 15));
    public static final Shape ARCHITRAVE_CORNER = add("architrave_corner", ShapeCategory.CLASSIC, 1,
            m().box16(0, 0, 0, 10, 5, 10).box16(0, 5, 0, 12, 10, 12).box16(0, 10, 0, 14, 14, 14).box16(0, 14, 0, 15, 16, 15));
    public static final Shape CORNICE_BOTTOM = add("cornice_bottom", ShapeCategory.CLASSIC, 1,
            cornice(m(), 0, -1, 1));
    public static final Shape CORNICE_LEFT = add("cornice_left", ShapeCategory.CLASSIC, 2,
            cornice(m(), -1, -1, 1));
    public static final Shape CORNICE_RIGHT = add("cornice_right", ShapeCategory.CLASSIC, 2,
            cornice(m(), 1, -1, 0));
    public static final Shape CORNICE_LEFT_END = add("cornice_left_end", ShapeCategory.CLASSIC, 1,
            cornice(m(), 0, -1, 1).stripField(Axis.Z, -1, -1, 1, corniceProfile()));
    public static final Shape CORNICE_RIGHT_END = add("cornice_right_end", ShapeCategory.CLASSIC, 1,
            cornice(m(), 0, -1, 1).stripField(Axis.Z, 1, -1, 0, corniceProfile()));
    public static final Shape CORNICE_RIDGE = add("cornice_ridge", ShapeCategory.CLASSIC, 2,
            cornice(m(), 1, -1, 0, new float[]{-1, 0, 0.5f}).stripField(Axis.Z, -1, -1, 1, corniceProfile(), new float[]{1, 0, -0.5f}));
    public static final Shape CORNICE_VALLEY = add("cornice_valley", ShapeCategory.CLASSIC, 1,
            cornice(m(), -1, -1, 1, new float[]{-1, 0, 0.5f}).stripField(Axis.Z, 1, -1, 0, corniceProfile(), new float[]{1, 0, -0.5f}));
    public static final Shape MOLDING = add("molding", ShapeCategory.CLASSIC, 4,
            m().prism(Axis.X, 0, 1, pts(p(0, 0.5f, 0, 1, 0.5f, 1), arc(0.5f, 0.5f, 0.5f, 90, 180, 10))));
    public static final Shape DENTIL = add("dentil", ShapeCategory.CLASSIC, 2, dentil());
    public static final Shape PANEL_FLUTED = add("panel_fluted", ShapeCategory.CLASSIC, 2, panelFluted());
    public static final Shape PILASTER = add("pilaster", ShapeCategory.CLASSIC, 2,
            m().box16(2, 0, 0, 14, 16, 3).box16(1, 0, 0, 15, 2, 4).box16(1, 14, 0, 15, 16, 4));
    public static final Shape BASEBOARD = add("baseboard", ShapeCategory.CLASSIC, 4,
            m().prism(Axis.X, 0, 1, 0, 0, 4 * S, 0, 4 * S, 5 * S, 2 * S, 7 * S, 2 * S, 8 * S, 0, 8 * S));
    public static final Shape WALL_RAIL = add("wall_rail", ShapeCategory.CLASSIC, 8,
            m().prism(Axis.X, 0, 1, 0, 6 * S, 1 * S, 6 * S, 3 * S, 7 * S, 3 * S, 9 * S, 1 * S, 10 * S, 0, 10 * S));
    public static final Shape CORBEL = add("corbel", ShapeCategory.CLASSIC, 2,
            m().prism(Axis.X, 2 * S, 14 * S, pts(p(0, 0), arc(0.75f, 0, 0.5f, 180, 90, 10), p(0.75f, 1, 0, 1))));
    public static final Shape CORBEL_STEPPED = add("corbel_stepped", ShapeCategory.CLASSIC, 2,
            m().prism(Axis.X, 2 * S, 14 * S, 0, 0, 4 * S, 0, 4 * S, 6 * S, 8 * S, 6 * S, 8 * S, 11 * S, 12 * S, 11 * S, 12 * S, 1, 0, 1));
    public static final Shape DOOR_TRIM = add("door_trim", ShapeCategory.CLASSIC, 4,
            m().prism(Axis.Y, 0, 1, 0, 0, 6 * S, 0, 6 * S, 2 * S, 4 * S, 2 * S, 4 * S, 3 * S, 0, 3 * S));
    public static final Shape GROOVED_BLOCK = add("grooved_block", ShapeCategory.CLASSIC, 1, groovedBlock());
    public static final Shape RAISED_PANEL = add("raised_panel", ShapeCategory.CLASSIC, 2,
            m().box16(0, 0, 0, 16, 16, 3).polyhedron(p(0.5f, 0.5f, 3.5f * S),
                    p(2 * S, 2 * S, 3 * S, 14 * S, 2 * S, 3 * S, 14 * S, 14 * S, 3 * S, 2 * S, 14 * S, 3 * S),
                    p(5 * S, 5 * S, 5 * S, 11 * S, 5 * S, 5 * S, 11 * S, 11 * S, 5 * S, 5 * S, 11 * S, 5 * S),
                    p(2 * S, 2 * S, 3 * S, 14 * S, 2 * S, 3 * S, 11 * S, 5 * S, 5 * S, 5 * S, 5 * S, 5 * S),
                    p(14 * S, 2 * S, 3 * S, 14 * S, 14 * S, 3 * S, 11 * S, 11 * S, 5 * S, 11 * S, 5 * S, 5 * S),
                    p(14 * S, 14 * S, 3 * S, 2 * S, 14 * S, 3 * S, 5 * S, 11 * S, 5 * S, 11 * S, 11 * S, 5 * S),
                    p(2 * S, 14 * S, 3 * S, 2 * S, 2 * S, 3 * S, 5 * S, 5 * S, 5 * S, 5 * S, 11 * S, 5 * S)));
    public static final Shape RECESSED_PANEL = add("recessed_panel", ShapeCategory.CLASSIC, 2,
            m().box16(0, 0, 0, 16, 16, 2).box16(0, 0, 2, 3, 16, 4).box16(13, 0, 2, 16, 16, 4)
                    .box16(3, 0, 2, 13, 3, 4).box16(3, 13, 2, 13, 16, 4));
    public static final Shape PLINTH = add("plinth", ShapeCategory.CLASSIC, 1,
            m().box16(0, 0, 0, 16, 10, 16).polyhedron(p(0.5f, 12 * S, 0.5f),
                    p(0, 10 * S, 0, 1, 10 * S, 0, 1, 10 * S, 1, 0, 10 * S, 1),
                    p(2 * S, 14 * S, 2 * S, 14 * S, 14 * S, 2 * S, 14 * S, 14 * S, 14 * S, 2 * S, 14 * S, 14 * S),
                    p(0, 10 * S, 0, 1, 10 * S, 0, 14 * S, 14 * S, 2 * S, 2 * S, 14 * S, 2 * S),
                    p(1, 10 * S, 0, 1, 10 * S, 1, 14 * S, 14 * S, 14 * S, 14 * S, 14 * S, 2 * S),
                    p(1, 10 * S, 1, 0, 10 * S, 1, 2 * S, 14 * S, 14 * S, 14 * S, 14 * S, 14 * S),
                    p(0, 10 * S, 1, 0, 10 * S, 0, 2 * S, 14 * S, 2 * S, 2 * S, 14 * S, 14 * S))
                    .box16(2, 14, 2, 14, 16, 14));

    // =====================================================================================
    // windows
    // =====================================================================================
    public static final Shape WINDOW_FRAME = add("window_frame", ShapeCategory.WINDOW, 2, windowBorder());
    public static final Shape WINDOW_CORNER = add("window_corner", ShapeCategory.WINDOW, 2,
            m().box16(0, 0, 6, 3, 16, 10).box16(3, 13, 6, 16, 16, 10));
    public static final Shape WINDOW_MULLION = add("window_mullion", ShapeCategory.WINDOW, 4,
            m().box16(6, 0, 6, 10, 16, 10).box16(5, 0, 7, 11, 16, 9));
    public static final Shape WINDOW_FRAME_CROSS = add("window_frame_cross", ShapeCategory.WINDOW, 2,
            windowBorder().box16(7, 3, 7, 9, 13, 9).box16(3, 7, 7, 13, 9, 9));
    public static final Shape WINDOW_FRAME_TRANSOM = add("window_frame_transom", ShapeCategory.WINDOW, 2,
            windowBorder().box16(3, 9, 7, 13, 11, 9));
    public static final Shape WINDOW_FRAME_GRID = add("window_frame_grid", ShapeCategory.WINDOW, 2,
            windowBorder().box16(5, 3, 7, 6, 13, 9).box16(10, 3, 7, 11, 13, 9)
                    .box16(3, 5, 7, 13, 6, 9).box16(3, 10, 7, 13, 11, 9));
    public static final Shape WINDOW_ROUND = add("window_round", ShapeCategory.WINDOW, 2, windowRound());
    public static final Shape WINDOW_SILL = add("window_sill", ShapeCategory.WINDOW, 4,
            m().box16(0, 0, 4, 16, 2, 16).box16(0, 2, 4, 16, 3, 7));
    public static final Shape SHUTTER = add("shutter", ShapeCategory.WINDOW, 2, shutter());

    // =====================================================================================
    // balustrades and banisters
    // =====================================================================================
    public static final Shape PLAIN_BALUSTRADE = add("plain_balustrade", ShapeCategory.RAILING, 2,
            railX(m(), 0, 16, false));
    public static final Shape PLAIN_BALUSTRADE_OUTER_CORNER = add("plain_balustrade_outer_corner", ShapeCategory.RAILING, 1,
            railZ(railX(m(), 0, 16, false), 6, 16, false));
    public static final Shape PLAIN_BALUSTRADE_INNER_CORNER = add("plain_balustrade_inner_corner", ShapeCategory.RAILING, 2,
            railZ(railX(m(), 0, 6, false), 0, 6, false));
    public static final Shape PLAIN_BALUSTRADE_NEWEL = add("plain_balustrade_newel", ShapeCategory.RAILING, 1,
            newel(railX(railX(m(), 0, 5, false), 11, 16, false), 5, 0, false));
    public static final Shape PLAIN_BALUSTRADE_END = add("plain_balustrade_end", ShapeCategory.RAILING, 1,
            newel(railX(m(), 0, 10, false), 10, 0, false));
    public static final Shape PLAIN_BANISTER = add("plain_banister", ShapeCategory.RAILING, 2, banister(false));
    public static final Shape PLAIN_BANISTER_TOP = add("plain_banister_top", ShapeCategory.RAILING, 2, banisterTransition(false, true));
    public static final Shape PLAIN_BANISTER_BOTTOM = add("plain_banister_bottom", ShapeCategory.RAILING, 2, banisterTransition(false, false));
    public static final Shape PLAIN_BANISTER_END = add("plain_banister_end", ShapeCategory.RAILING, 1, banisterEnd(false));
    public static final Shape PLAIN_BANISTER_INNER_CORNER = add("plain_banister_inner_corner", ShapeCategory.RAILING, 1,
            banisterInnerCorner(false));
    public static final Shape FANCY_BALUSTRADE = add("fancy_balustrade", ShapeCategory.RAILING, 2, railX(m(), 0, 16, true));
    public static final Shape FANCY_BALUSTRADE_CORNER = add("fancy_balustrade_corner", ShapeCategory.RAILING, 1,
            railZ(railX(m(), 0, 16, true), 6, 16, true));
    public static final Shape FANCY_BALUSTRADE_NEWEL = add("fancy_balustrade_newel", ShapeCategory.RAILING, 1,
            newel(railX(railX(m(), 0, 5, true), 11, 16, true), 5, 0, true));
    public static final Shape FANCY_NEWEL = add("fancy_newel", ShapeCategory.RAILING, 2, newel(m(), 5, 0, true));
    public static final Shape TALL_FANCY_NEWEL = add("tall_fancy_newel", ShapeCategory.RAILING, 1, tallNewel());
    public static final Shape FANCY_BANISTER = add("fancy_banister", ShapeCategory.RAILING, 2, banister(true));
    public static final Shape FANCY_BANISTER_TOP = add("fancy_banister_top", ShapeCategory.RAILING, 2, banisterTransition(true, true));
    public static final Shape FANCY_BANISTER_BOTTOM = add("fancy_banister_bottom", ShapeCategory.RAILING, 2, banisterTransition(true, false));
    public static final Shape FANCY_BANISTER_END = add("fancy_banister_end", ShapeCategory.RAILING, 1, banisterEnd(true));
    public static final Shape RAILING = add("railing", ShapeCategory.RAILING, 4,
            m().box16(0, 13, 6, 16, 16, 10).box16(0, 0, 7, 16, 2, 9)
                    .box16(3, 2, 7, 5, 13, 9).box16(11, 2, 7, 13, 13, 9));
    public static final Shape PICKET_FENCE = add("picket_fence", ShapeCategory.RAILING, 2, picketFence());

    private ShapeLibrary() {
    }

    // =====================================================================================
    // helpers
    // =====================================================================================

    private static Shape add(String id, ShapeCategory category, int yield, MeshBuilder mesh) {
        Shape shape = new Shape(id, category, yield, mesh.build());
        if (BY_ID.put(id, shape) != null) {
            throw new IllegalStateException("Duplicate shape " + id);
        }
        ALL.add(shape);
        return shape;
    }

    private static float[] circle(float ca, float cb, float r, int segments) {
        float[] ring = arc(ca, cb, r, 0, 360, segments);
        // the last point repeats the first one
        float[] closed = new float[ring.length - 2];
        System.arraycopy(ring, 0, closed, 0, closed.length);
        return closed;
    }

    private static float[] octagon(float ca, float cb, float r) {
        float[] out = new float[16];
        double rr = r / Math.cos(Math.PI / 8);
        for (int i = 0; i < 8; i++) {
            double t = Math.toRadians(22.5 + 45 * i);
            out[i * 2] = ca + (float) (Math.cos(t) * rr);
            out[i * 2 + 1] = cb + (float) (Math.sin(t) * rr);
        }
        return out;
    }

    /** A circle with shallow rounded grooves cut into it. */
    private static float[] fluted(float ca, float cb, float r, float depth, int flutes) {
        int per = 4;
        float[] out = new float[flutes * per * 2];
        for (int f = 0; f < flutes; f++) {
            for (int k = 0; k < per; k++) {
                double t = Math.toRadians(360.0 * (f * per + k) / (flutes * per));
                float dent = (k == 0) ? 0 : (float) Math.sin(Math.PI * k / per) * depth;
                out[(f * per + k) * 2] = ca + (float) Math.cos(t) * (r - dent);
                out[(f * per + k) * 2 + 1] = cb + (float) Math.sin(t) * (r - dent);
            }
        }
        return out;
    }

    private static MeshBuilder frameCube() {
        MeshBuilder b = m();
        float t = 2;
        for (float a : new float[]{0, 16 - t}) {
            for (float c : new float[]{0, 16 - t}) {
                b.box16(a, 0, c, a + t, 16, c + t);
                b.box16(0, a, c, 16, a + t, c + t);
                b.box16(a, c, 0, a + t, c + t, 16);
            }
        }
        return b;
    }

    /** Corner where two slopes meet on the outside; heights h0 at the low edges, h1 at the high corner. */
    private static MeshBuilder outerCorner(float h0, float h1) {
        float inside = (h0 + 0.8f * (h1 - h0)) * 0.3f;
        return m().polyhedron(p(0.2f, inside, 0.2f),
                p(0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 1),
                p(0, 0, 0, 1, 0, 0, 1, h0, 0, 0, h1, 0),
                p(0, 0, 0, 0, 0, 1, 0, h0, 1, 0, h1, 0),
                p(1, 0, 0, 1, 0, 1, 1, h0, 1, 1, h0, 0),
                p(0, 0, 1, 1, 0, 1, 1, h0, 1, 0, h0, 1),
                p(0, h1, 0, 1, h0, 0, 1, h0, 1),
                p(0, h1, 0, 1, h0, 1, 0, h0, 1));
    }

    /** Corner where two slopes meet on the inside (a valley corner). */
    private static MeshBuilder innerCorner(float h0, float h1) {
        float inside = (h0 + 0.8f * (h1 - h0)) * 0.3f;
        return m().polyhedron(p(0.2f, inside, 0.2f),
                p(0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 1),
                p(0, 0, 0, 1, 0, 0, 1, h1, 0, 0, h1, 0),
                p(0, 0, 0, 0, 0, 1, 0, h1, 1, 0, h1, 0),
                p(1, 0, 0, 1, 0, 1, 1, h0, 1, 1, h1, 0),
                p(0, 0, 1, 1, 0, 1, 1, h0, 1, 0, h1, 1),
                p(0, h1, 0, 1, h1, 0, 1, h0, 1),
                p(0, h1, 0, 1, h0, 1, 0, h1, 1));
    }

    /** A 4/16 thick roof sheet following the roof tile slope. */
    private static MeshBuilder overhangSheet() {
        return m().prism(Axis.X, 0, 1, clipUnit(0, 1, 1, 0, 1, -0.25f, 0, 0.75f));
    }

    /**
     * Roof sheet around an outer corner: two halves of the overhang sheet, each cut off at
     * the diagonal where the two slopes meet.
     */
    private static MeshBuilder overhangOuterCorner() {
        float[][] half = {
                p(0, 0.75f, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0.75f),
                p(0, 0.75f, 0, 0, 1, 0, 1, 0, 1, 0.75f, 0, 0.75f),
                p(0, 1, 0, 0, 0, 1, 1, 0, 1),
                p(0, 0.75f, 0, 0, 0, 0.75f, 0.75f, 0, 0.75f),
                p(0, 0, 0.75f, 0, 0, 1, 1, 0, 1, 0.75f, 0, 0.75f)};
        return m().polyhedron(p(0.29f, 0.29f, 0.58f), half).polyhedron(p(0.58f, 0.29f, 0.29f), swapXZ(half));
    }

    /** Roof sheet around an inner corner, built the same way as the outer one. */
    private static MeshBuilder overhangInnerCorner() {
        float[][] half = {
                p(1, 0.75f, 0, 1, 1, 0, 1, 0, 1, 1, 0, 0.75f),
                p(0, 0.75f, 0, 0, 1, 0, 1, 0, 1, 0.75f, 0, 0.75f),
                p(0, 0.75f, 0, 1, 0.75f, 0, 1, 1, 0, 0, 1, 0),
                p(0, 1, 0, 1, 1, 0, 1, 0, 1),
                p(0, 0.75f, 0, 1, 0.75f, 0, 1, 0, 0.75f, 0.75f, 0, 0.75f),
                p(0.75f, 0, 0.75f, 1, 0, 0.75f, 1, 0, 1)};
        return m().polyhedron(p(0.68f, 0.5f, 0.36f), half).polyhedron(p(0.36f, 0.5f, 0.68f), swapXZ(half));
    }

    private static float[][] swapXZ(float[][] faces) {
        float[][] out = new float[faces.length][];
        for (int f = 0; f < faces.length; f++) {
            out[f] = faces[f].clone();
            for (int k = 0; k < out[f].length; k += 3) {
                out[f][k] = faces[f][k + 2];
                out[f][k + 2] = faces[f][k];
            }
        }
        return out;
    }

    private static float[] bargeBoard() {
        return clipUnit(0, 1, 1, 0, 1, -0.5f, 0, 0.5f);
    }

    private static MeshBuilder pyramid(float height) {
        float[] apex = {0.5f, height, 0.5f};
        return m().polyhedron(p(0.5f, height * 0.2f, 0.5f),
                p(0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 1),
                pts(p(0, 0, 0, 1, 0, 0), apex),
                pts(p(1, 0, 0, 1, 0, 1), apex),
                pts(p(1, 0, 1, 0, 0, 1), apex),
                pts(p(0, 0, 1, 0, 0, 0), apex));
    }

    // ---- spheres ------------------------------------------------------------------------

    private static float[] spherePoint(float cx, float cy, float cz, float r, double polarDeg, double azimuthDeg) {
        double t = Math.toRadians(polarDeg), f = Math.toRadians(azimuthDeg);
        return p(cx + (float) (r * Math.sin(t) * Math.cos(f)), cy + (float) (r * Math.cos(t)), cz + (float) (r * Math.sin(t) * Math.sin(f)));
    }

    /** Quads covering part of a sphere surface. */
    private static List<float[]> sphereQuads(float cx, float cy, float cz, float r, float t0, float t1, float f0, float f1, int nt, int nf) {
        List<float[]> quads = new ArrayList<>();
        for (int i = 0; i < nt; i++) {
            double ta = t0 + (t1 - t0) * i / (double) nt, tb = t0 + (t1 - t0) * (i + 1) / (double) nt;
            for (int j = 0; j < nf; j++) {
                double fa = f0 + (f1 - f0) * j / (double) nf, fb = f0 + (f1 - f0) * (j + 1) / (double) nf;
                quads.add(pts(spherePoint(cx, cy, cz, r, ta, fa), spherePoint(cx, cy, cz, r, ta, fb),
                        spherePoint(cx, cy, cz, r, tb, fb), spherePoint(cx, cy, cz, r, tb, fa)));
            }
        }
        return quads;
    }

    /** A flat face made of a centre point and points along a meridian or a parallel. */
    private static float[] fan(float[] centre, float cx, float cy, float cz, float r, boolean meridian, double fixed, double from, double to, int n) {
        float[][] parts = new float[n + 2][];
        parts[0] = centre;
        for (int i = 0; i <= n; i++) {
            double v = from + (to - from) * i / n;
            parts[i + 1] = meridian ? spherePoint(cx, cy, cz, r, v, fixed) : spherePoint(cx, cy, cz, r, fixed, v);
        }
        return pts(parts);
    }

    /**
     * Radius and height pairs, bottom to top: a round bulge standing on the ground, a small cove
     * above it and then the shaft of radius 6 up to the top.
     */
    private static float[] pillarFoot() {
        List<Float> pts = new ArrayList<>();
        int bulge = 10, cove = 3;
        for (int i = 0; i <= bulge; i++) {
            double a = Math.PI * i / bulge;
            pts.add((6.5f + 1.5f * (float) Math.sin(a)) * S);
            pts.add((1.5f - 1.5f * (float) Math.cos(a)) * S);
        }
        for (int i = 1; i <= cove; i++) {
            double a = Math.PI / 2 * i / cove;
            pts.add((6.5f - 0.5f * (float) Math.sin(a)) * S);
            pts.add((3.5f - 0.5f * (float) Math.cos(a)) * S);
        }
        pts.add(6 * S);
        pts.add(1f);
        float[] out = new float[pts.size()];
        for (int i = 0; i < out.length; i++) out[i] = pts.get(i);
        return out;
    }

    /**
     * Adds a solid of revolution around a vertical axis through (cx, cz). {@code profile} holds
     * radius and height pairs from bottom to top.
     */
    private static MeshBuilder lathe(MeshBuilder b, float cx, float cz, float[] profile, int segments) {
        int rows = profile.length / 2;
        MeshBuilder.SolidBuilder s = b.solid();
        float[] bottom = new float[segments * 3], top = new float[segments * 3];
        for (int i = 0; i < segments; i++) {
            double a = 2 * Math.PI * i / segments;
            float c = (float) Math.cos(a), sn = (float) Math.sin(a);
            bottom[i * 3] = cx + profile[0] * c; bottom[i * 3 + 1] = profile[1]; bottom[i * 3 + 2] = cz + profile[0] * sn;
            top[i * 3] = cx + profile[(rows - 1) * 2] * c; top[i * 3 + 1] = profile[rows * 2 - 1]; top[i * 3 + 2] = cz + profile[(rows - 1) * 2] * sn;
        }
        s.face(p(0, -1, 0), bottom);
        s.face(p(0, 1, 0), top);
        for (int j = 0; j + 1 < rows; j++) {
            float r0 = profile[j * 2], y0 = profile[j * 2 + 1], r1 = profile[j * 2 + 2], y1 = profile[j * 2 + 3];
            for (int i = 0; i < segments; i++) {
                double a0 = 2 * Math.PI * i / segments, a1 = 2 * Math.PI * (i + 1) / segments, am = (a0 + a1) / 2;
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                float[] quad = {
                        cx + r0 * c0, y0, cz + r0 * s0, cx + r0 * c1, y0, cz + r0 * s1,
                        cx + r1 * c1, y1, cz + r1 * s1, cx + r1 * c0, y1, cz + r1 * s0};
                float dy = y1 - y0, dr = r1 - r0;
                s.face(p((float) Math.cos(am) * dy, -dr, (float) Math.sin(am) * dy), quad);
            }
        }
        return s.end();
    }

    private static MeshBuilder hemisphere() {
        List<float[]> faces = new ArrayList<>(sphereQuads(0.5f, 0, 0.5f, 0.5f, 0, 90, 0, 360, 8, 32));
        float[][] floor = new float[32][];
        for (int j = 0; j < 32; j++) floor[j] = spherePoint(0.5f, 0, 0.5f, 0.5f, 90, 360.0 * j / 32);
        faces.add(pts(floor));
        return m().polyhedron(p(0.5f, 0.1f, 0.5f), faces.toArray(float[][]::new));
    }

    /** A quarter of a ball of radius 1/2 tucked into the back left edge. */
    private static MeshBuilder quarterSphere() {
        List<float[]> faces = new ArrayList<>(sphereQuads(0, 0.5f, 0, 0.5f, 0, 180, 0, 90, 16, 8));
        faces.add(fan(p(0, 0.5f, 0), 0, 0.5f, 0, 0.5f, true, 0, 0, 180, 16));
        faces.add(fan(p(0, 0.5f, 0), 0, 0.5f, 0, 0.5f, true, 90, 0, 180, 16));
        return m().polyhedron(p(0.12f, 0.5f, 0.12f), faces.toArray(float[][]::new));
    }

    /** An eighth of a ball of radius 1 with its centre in the back left bottom corner. */
    private static MeshBuilder sphereEighth() {
        List<float[]> faces = new ArrayList<>(sphereQuads(0, 0, 0, 1, 0, 90, 0, 90, 12, 12));
        faces.add(fan(p(0, 0, 0), 0, 0, 0, 1, false, 90, 0, 90, 12));
        faces.add(fan(p(0, 0, 0), 0, 0, 0, 1, true, 0, 0, 90, 12));
        faces.add(fan(p(0, 0, 0), 0, 0, 0, 1, true, 90, 0, 90, 12));
        return m().polyhedron(p(0.2f, 0.2f, 0.2f), faces.toArray(float[][]::new));
    }

    /** A cube with a ball of radius 1 hollowed out of its back left bottom corner. */
    private static MeshBuilder sphereCove() {
        MeshBuilder b = m();
        MeshBuilder.SolidBuilder s = b.solid();
        s.face(p(1, 0, 0), p(1, 0, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1));
        s.face(p(0, 1, 0), p(0, 1, 0, 1, 1, 0, 1, 1, 1, 0, 1, 1));
        s.face(p(0, 0, 1), p(0, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1, 1));
        s.face(p(0, -1, 0), fan(p(1, 0, 1), 0, 0, 0, 1, false, 90, 0, 90, 12));
        s.face(p(0, 0, -1), fan(p(1, 1, 0), 0, 0, 0, 1, true, 0, 0, 90, 12));
        s.face(p(-1, 0, 0), fan(p(0, 1, 1), 0, 0, 0, 1, true, 90, 0, 90, 12));
        for (float[] q : sphereQuads(0, 0, 0, 1, 0, 90, 0, 90, 12, 12)) {
            float cx = (q[0] + q[3] + q[6] + q[9]) / 4, cy = (q[1] + q[4] + q[7] + q[10]) / 4, cz = (q[2] + q[5] + q[8] + q[11]) / 4;
            s.face(p(-cx, -cy, -cz), q);
        }
        return s.end();
    }

    private static MeshBuilder cone() {
        int n = 40;
        List<float[]> faces = new ArrayList<>();
        float[][] base = new float[n][];
        float[] apex = p(0.5f, 1, 0.5f);
        for (int j = 0; j < n; j++) {
            base[j] = spherePoint(0.5f, 0, 0.5f, 0.5f, 90, 360.0 * j / n);
        }
        for (int j = 0; j < n; j++) {
            faces.add(pts(base[j], base[(j + 1) % n], apex));
        }
        faces.add(pts(base));
        return m().polyhedron(p(0.5f, 0.2f, 0.5f), faces.toArray(float[][]::new));
    }

    // ---- classical details ----------------------------------------------------------------

    private static MeshBuilder ionicCapital() {
        return m().prism(Axis.Y, 0, 8 * S, circle(0.5f, 0.5f, 6 * S, 16))
                .prism(Axis.Y, 8 * S, 11 * S, circle(0.5f, 0.5f, 7 * S, 16))
                .box16(2, 11, 1, 14, 13, 15)
                .prism(Axis.Z, 1 * S, 15 * S, circle(2.75f * S, 10 * S, 2.75f * S, 12))
                .prism(Axis.Z, 1 * S, 15 * S, circle(13.25f * S, 10 * S, 2.75f * S, 12))
                .prism(Axis.Z, 0, 1, circle(2.75f * S, 10 * S, 1.25f * S, 8))
                .prism(Axis.Z, 0, 1, circle(13.25f * S, 10 * S, 1.25f * S, 8))
                .box16(0, 13, 0, 16, 16, 16);
    }

    private static MeshBuilder corinthianCapital() {
        MeshBuilder b = m().prism(Axis.Y, 0, 3 * S, circle(0.5f, 0.5f, 6 * S, 16))
                .prism(Axis.Y, 3 * S, 12 * S, circle(0.5f, 0.5f, 5.5f * S, 16));
        for (int tier = 0; tier < 2; tier++) {
            float y0 = (tier == 0 ? 2 : 6) * S, y1 = (tier == 0 ? 8 : 12) * S;
            float r = (tier == 0 ? 7.25f : 7.75f) * S;
            for (int k = 0; k < 8; k++) {
                double a = Math.toRadians(45 * k + (tier == 0 ? 0 : 22.5));
                double w = Math.toRadians(17);
                b.prism(Axis.Y, y0, y1,
                        0.5f + (float) Math.cos(a - w) * 5 * S, 0.5f + (float) Math.sin(a - w) * 5 * S,
                        0.5f + (float) Math.cos(a) * r, 0.5f + (float) Math.sin(a) * r,
                        0.5f + (float) Math.cos(a + w) * 5 * S, 0.5f + (float) Math.sin(a + w) * 5 * S);
            }
        }
        // abacus with gently hollowed sides
        float[] abacus = pts(arc(0.5f, -1, 1.118f, 63.43f, 116.57f, 6), arc(-1, 0.5f, 1.118f, -26.57f, 26.57f, 6),
                arc(0.5f, 2, 1.118f, 243.43f, 296.57f, 6), arc(2, 0.5f, 1.118f, 153.43f, 206.57f, 6));
        return b.prism(Axis.Y, 12 * S, 1, abacus);
    }

    /** Depth of the cornice moulding at a distance w below its top edge. */
    private static float cornice(float w) {
        if (w < 0) return 0;
        if (w <= 3 * S) return 14 * S;
        if (w >= 11 * S) return 4 * S;
        float s = (w - 3 * S) / (8 * S);
        return 4 * S + 10 * S * (1 - (float) Math.sqrt(Math.max(0, 1 - (1 - s) * (1 - s))));
    }

    /**
     * Adds a cornice whose top edge runs along the line a*x + b*y + c = 0; the moulding
     * hangs below it, where that expression grows.
     */
    private static MeshBuilder cornice(MeshBuilder b, float a, float bb, float c, float[]... halfPlanes) {
        return b.stripField(Axis.Z, a, bb, c, corniceProfile(), halfPlanes);
    }

    /** Height of a quarter circle of radius 1 over the distance from its centre. */
    private static float[] quarterRound() {
        int segments = 24;
        float[] out = new float[(segments + 1) * 2];
        for (int i = 0; i <= segments; i++) {
            double t = Math.toRadians(90.0 * i / segments);
            out[i * 2] = i == segments ? 1 : (float) Math.sin(t);
            out[i * 2 + 1] = i == segments ? 0 : (float) Math.cos(t);
        }
        return out;
    }

    /** The cornice depth over the distance below its top edge as a piecewise linear profile. */
    private static float[] corniceProfile() {
        int segments = 16;
        float[] out = new float[(segments + 3) * 2];
        out[0] = 0;
        out[1] = cornice(0);
        for (int i = 0; i <= segments; i++) {
            float w = 3 * S + 8 * S * i / segments;
            out[2 + i * 2] = w;
            out[3 + i * 2] = cornice(w);
        }
        out[out.length - 2] = 2;
        out[out.length - 1] = 4 * S;
        return out;
    }

    private static MeshBuilder dentil() {
        MeshBuilder b = m().box16(0, 4, 0, 16, 12, 3).box16(0, 10, 3, 16, 12, 5);
        for (float x : new float[]{1, 5, 9, 13}) {
            b.box16(x, 5, 3, x + 2, 10, 6);
        }
        return b;
    }

    private static float[] floats(List<Float> list) {
        float[] arr = new float[list.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = list.get(i);
        return arr;
    }

    private static MeshBuilder panelFluted() {
        List<Float> pts = new ArrayList<>(List.of(0f, 0f, 1f, 0f, 1f, 4 * S));
        for (int g = 3; g >= 0; g--) {
            float x0 = (g * 4 + 1) * S, x1 = (g * 4 + 3) * S;
            pts.addAll(List.of(x1, 4 * S, x1, 3 * S, x0, 3 * S, x0, 4 * S));
        }
        pts.addAll(List.of(0f, 4 * S));
        return m().prism(Axis.Y, 0, 1, floats(pts));
    }

    private static MeshBuilder groovedBlock() {
        List<Float> pts = new ArrayList<>(List.of(0f, 0f, 1f, 0f, 1f, 1f));
        for (float g : new float[]{13, 9, 5}) {
            pts.addAll(List.of((g + 1) * S, 1f, (g + 1) * S, 1 - 2 * S, (g - 1) * S, 1 - 2 * S, (g - 1) * S, 1f));
        }
        pts.addAll(List.of(0f, 1f));
        return m().prism(Axis.Y, 0, 1, floats(pts));
    }

    // ---- windows --------------------------------------------------------------------------

    private static MeshBuilder windowBorder() {
        return m().box16(0, 0, 6, 3, 16, 10)
                .box16(13, 0, 6, 16, 16, 10)
                .box16(3, 0, 6, 13, 3, 10)
                .box16(3, 13, 6, 13, 16, 10);
    }

    private static MeshBuilder windowRound() {
        float r = 6 * S, c = 0.5f;
        return m()
                .prism(Axis.Z, 6 * S, 10 * S, pts(p(0, 0, c, 0), arc(c, c, r, 270, 180, 6), p(0, c)))
                .prism(Axis.Z, 6 * S, 10 * S, pts(p(c, 0, 1, 0, 1, c), arc(c, c, r, 360, 270, 6)))
                .prism(Axis.Z, 6 * S, 10 * S, pts(p(1, c, 1, 1, c, 1), arc(c, c, r, 90, 0, 6)))
                .prism(Axis.Z, 6 * S, 10 * S, pts(p(c, 1, 0, 1, 0, c), arc(c, c, r, 180, 90, 6)));
    }

    private static MeshBuilder shutter() {
        MeshBuilder b = m().box16(0, 0, 0, 2, 16, 3).box16(14, 0, 0, 16, 16, 3)
                .box16(2, 0, 0, 14, 2, 3).box16(2, 14, 0, 14, 16, 3);
        for (int i = 0; i < 4; i++) {
            float y = (3 + i * 3) * S;
            b.prism(Axis.X, 2 * S, 14 * S, 0.5f * S, y, 2.5f * S, y - 1.5f * S, 2.5f * S, y, 0.5f * S, y + 1.5f * S);
        }
        return b;
    }

    // ---- railings -------------------------------------------------------------------------

    /** A turned baluster centred at (cx, cz) between the heights y0 and y1 (in blocks). */
    private static void turnedBaluster(MeshBuilder b, float cx, float cz, float y0, float y1) {
        float h = y1 - y0;
        float[][] rings = {{0, 0.2f, 1.5f}, {0.2f, 0.3f, 2.25f}, {0.3f, 0.65f, 2.75f}, {0.65f, 0.8f, 1.75f}, {0.8f, 1, 1.25f}};
        for (float[] ring : rings) {
            b.prism(Axis.Y, y0 + ring[0] * h, y0 + ring[1] * h, circle(cx, cz, ring[2] * S, 8));
        }
    }

    private static void baluster(MeshBuilder b, float cx, float cz, float y0, float y1, boolean fancy) {
        if (fancy) {
            turnedBaluster(b, cx, cz, y0, y1);
        } else {
            b.box(cx - S, y0, cz - S, cx + S, y1, cz + S);
        }
    }

    private static float[] balusterCentres(boolean fancy) {
        return fancy ? new float[]{4, 12} : new float[]{2, 6, 10, 14};
    }

    /** A railing running along X between x0 and x1 (sixteenths), on the back edge. */
    private static MeshBuilder railX(MeshBuilder b, float x0, float x1, boolean fancy) {
        b.box16(x0, 0, 1, x1, 2, 5).box16(x0, 13, 0, x1, 16, 6);
        if (fancy) {
            b.box16(x0, 12, 1, x1, 13, 5).box16(x0, 2, 1.5f, x1, 3, 4.5f);
        }
        for (float c : balusterCentres(fancy)) {
            if (c - 2 >= x0 && c + 2 <= x1) {
                baluster(b, c * S, 3 * S, (fancy ? 3 : 2) * S, (fancy ? 12 : 13) * S, fancy);
            }
        }
        return b;
    }

    /** A railing running along Z between z0 and z1 (sixteenths), on the left edge. */
    private static MeshBuilder railZ(MeshBuilder b, float z0, float z1, boolean fancy) {
        b.box16(1, 0, z0, 5, 2, z1).box16(0, 13, z0, 6, 16, z1);
        if (fancy) {
            b.box16(1, 12, z0, 5, 13, z1).box16(1.5f, 2, z0, 4.5f, 3, z1);
        }
        for (float c : balusterCentres(fancy)) {
            if (c - 2 >= z0 && c + 2 <= z1) {
                baluster(b, 3 * S, c * S, (fancy ? 3 : 2) * S, (fancy ? 12 : 13) * S, fancy);
            }
        }
        return b;
    }

    /** A 6x6 newel post with its back left corner at (x, z) in sixteenths. */
    private static MeshBuilder newel(MeshBuilder b, float x, float z, boolean fancy) {
        if (fancy) {
            float x0 = x * S, x1 = (x + 6) * S, z0 = z * S, z1 = (z + 6) * S;
            float xi0 = (x + 2) * S, xi1 = (x + 4) * S, zi0 = (z + 2) * S, zi1 = (z + 4) * S;
            float yb = 13 * S, yt = 15 * S;
            b.box16(x, 0, z, x + 6, 2, z + 6)
                    .box16(x + 0.5f, 2, z + 0.5f, x + 5.5f, 12, z + 5.5f)
                    .box16(x, 12, z, x + 6, 13, z + 6)
                    .polyhedron(p((x + 3) * S, 14 * S, (z + 3) * S),
                            p(x0, yb, z0, x1, yb, z0, x1, yb, z1, x0, yb, z1),
                            p(xi0, yt, zi0, xi1, yt, zi0, xi1, yt, zi1, xi0, yt, zi1),
                            p(x0, yb, z0, x1, yb, z0, xi1, yt, zi0, xi0, yt, zi0),
                            p(x1, yb, z0, x1, yb, z1, xi1, yt, zi1, xi1, yt, zi0),
                            p(x1, yb, z1, x0, yb, z1, xi0, yt, zi1, xi1, yt, zi1),
                            p(x0, yb, z1, x0, yb, z0, xi0, yt, zi0, xi0, yt, zi1))
                    .box16(x + 2.5f, 15, z + 2.5f, x + 3.5f, 16, z + 3.5f);
        } else {
            b.box16(x, 0, z, x + 6, 14, z + 6).box16(x + 0.5f, 14, z + 0.5f, x + 5.5f, 16, z + 5.5f);
        }
        return b;
    }

    private static MeshBuilder tallNewel() {
        MeshBuilder b = m().box16(4, 0, 4, 12, 2, 12)
                .box16(5, 2, 5, 11, 11, 11)
                .box16(4, 11, 4, 12, 12, 12)
                .prism(Axis.Y, 12 * S, 13 * S, circle(0.5f, 0.5f, 1.5f * S, 8));
        return b.polyhedron(p(0.5f, 14.5f * S, 0.5f),
                sphereQuads(0.5f, 14.5f * S, 0.5f, 1.5f * S, 0, 180, 0, 360, 4, 8).toArray(float[][]::new));
    }

    /** The sloped hand rail of a banister: top edge at y = 18/16 - z, 4/16 deep, on the left edge. */
    private static float[] banisterRail(float zFrom) {
        return clipUnit(zFrom, 18 * S - zFrom, 1, 2 * S, 1, -2 * S, zFrom, 14 * S - zFrom);
    }

    private static MeshBuilder banister(boolean fancy) {
        MeshBuilder b = m().prism(Axis.X, 0, 6 * S, banisterRail(0));
        if (fancy) {
            b.prism(Axis.X, 1 * S, 5 * S, clipUnit(0, 14 * S, 1, -2 * S, 1, -3 * S, 0, 13 * S));
        }
        baluster(b, 3 * S, 3 * S, 0, 12 * S, fancy);
        return b;
    }

    /** Where the banister meets level ground: at the top of the stairs or at their foot. */
    private static MeshBuilder banisterTransition(boolean fancy, boolean top) {
        MeshBuilder b = m();
        // a hand rail that eases from the banister height into the level railing height
        float back = top ? 13 : 14, front = top ? 14 : 13;
        b.prism(Axis.X, 0, 6 * S, 0, back * S, 0, 1, 1, 1, 1, front * S);
        b.box16(1, 0, 0, 5, 2, 16);
        if (fancy) {
            b.box16(1, 12, 0, 5, 13, 16).box16(1.5f, 2, 0, 4.5f, 3, 16);
        }
        for (float c : balusterCentres(fancy)) {
            baluster(b, 3 * S, c * S, (fancy ? 3 : 2) * S, (fancy ? 12 : 13) * S, fancy);
        }
        return b;
    }

    /** The newel at the foot of the stairs with the hand rail running into it. */
    private static MeshBuilder banisterEnd(boolean fancy) {
        return newel(m().box16(0, 13, 0, 6, 16, 5), 0, 5, fancy);
    }

    private static MeshBuilder banisterInnerCorner(boolean fancy) {
        MeshBuilder b = newel(m(), 0, 0, fancy);
        b.prism(Axis.X, 0, 6 * S, banisterRail(6 * S));
        railX(b, 6, 16, fancy);
        baluster(b, 3 * S, 10 * S, 0, 6 * S, fancy);
        return b;
    }

    private static MeshBuilder picketFence() {
        MeshBuilder b = m().box16(0, 3, 9, 16, 5, 10).box16(0, 9, 9, 16, 11, 10);
        for (float x : new float[]{1, 6.5f, 12}) {
            b.box16(x, 0, 7, x + 3, 12, 9);
            b.prism(Axis.Z, 7 * S, 9 * S, x * S, 12 * S, (x + 3) * S, 12 * S, (x + 1.5f) * S, 14.5f * S);
        }
        return b;
    }

    // =====================================================================================

    public static List<Shape> all() {
        return Collections.unmodifiableList(ALL);
    }

    public static Shape byId(String id) {
        return BY_ID.get(id);
    }

    public static Shape byIdOrDefault(String id) {
        return BY_ID.getOrDefault(id, ROOF_TILE);
    }

    /** Computes all outlines on a low priority background thread so the first look at a block does not stutter. */
    public static void warmUpOutlines() {
        Thread thread = new Thread(() -> {
            for (Shape shape : ALL) {
                shape.outline(Orientation.DEFAULT);
            }
        }, "ShapesCraft outline builder");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    public static int indexOf(Shape shape) {
        return ALL.indexOf(shape);
    }
}
