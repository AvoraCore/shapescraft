import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeCategory;
import dev.shapescraft.geom.ShapeLibrary;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes en_us.json and de_de.json. Run with the compiled mod classes on the class path:
 * java -cp build/classes/java/main tools/LangGen.java
 * It fails when a shape has no name, so the two files never drift apart.
 */
public class LangGen {
    private static final Map<String, String[]> EN_DE = new LinkedHashMap<>();

    private static void t(String key, String en, String de) {
        EN_DE.put(key, new String[]{en, de});
    }

    private static void s(String id, String en, String de) {
        t("shape.shapescraft." + id, en, de);
    }

    public static void main(String[] args) throws Exception {
        t("itemGroup.shapescraft", "ShapesCraft", "ShapesCraft");
        t("block.shapescraft.shaping_table", "Shaping Table", "Formtisch");
        t("block.shapescraft.shaped_block", "Shaped Block", "Geformter Block");
        t("item.shapescraft.shaped_block.named", "%s %s", "%s – %s");
        t("item.shapescraft.turning_key", "Turning Key", "Drehschlüssel");
        t("item.shapescraft.pattern_copier", "Pattern Copier", "Musterkopierer");
        t("item.shapescraft.pattern_copier.empty", "Sneak + use on a shaped block to copy it", "Schleichen + Benutzen auf einem geformten Block kopiert ihn");
        t("item.shapescraft.pattern_copier.stored", "Copies: %s", "Kopiert: %s");
        t("message.shapescraft.pattern_copied", "Pattern copied: %s", "Muster kopiert: %s");
        t("message.shapescraft.pattern_applied", "Pattern applied", "Muster übertragen");
        t("message.shapescraft.pattern_missing_material", "You need %s in your inventory", "Du brauchst %s im Inventar");
        t("container.shapescraft.shaping_table", "Shaping Table", "Formtisch");
        t("gui.shapescraft.shape_tooltip", "%s (×%s)", "%s (×%s)");
        t("gui.shapescraft.yield", "1 → %s", "1 → %s");
        t("category.shapescraft.all", "All", "Alle");
        t("category.shapescraft.basic", "Basic", "Grundformen");
        t("category.shapescraft.slope", "Roofs", "Dächer");
        t("category.shapescraft.round", "Round", "Rund");
        t("category.shapescraft.arch", "Arches", "Bögen");
        t("category.shapescraft.classic", "Classic", "Klassisch");
        t("category.shapescraft.window", "Windows", "Fenster");
        t("category.shapescraft.railing", "Railings", "Geländer");

        // basic
        s("slab", "Slab", "Stufe");
        s("stairs", "Stairs", "Treppe");
        s("stairs_outer_corner", "Stairs Outer Corner", "Treppe Außenecke");
        s("stairs_inner_corner", "Stairs Inner Corner", "Treppe Innenecke");
        s("steps", "Steps", "Stufenblock");
        s("cladding", "Cladding", "Verkleidung");
        s("plate", "Plate", "Platte");
        s("slab_thin", "Thin Slab", "Dünne Stufe");
        s("slab_thick", "Thick Slab", "Dicke Stufe");
        s("vertical_slab", "Vertical Slab", "Senkrechte Stufe");
        s("panel", "Panel", "Paneel");
        s("quarter", "Quarter Block", "Viertelblock");
        s("eighth", "Eighth Block", "Achtelblock");
        s("notched_block", "Notched Block", "Eingekerbter Block");
        s("ledge", "Ledge", "Sims");
        s("angle", "Angle", "Winkel");
        s("post", "Post", "Pfosten");
        s("post_thin", "Thin Post", "Dünner Pfosten");
        s("corner_post", "Corner Post", "Eckpfosten");
        s("beam", "Beam", "Balken");
        s("beam_thin", "Thin Beam", "Dünner Balken");
        s("frame_cube", "Frame Cube", "Rahmenwürfel");
        // roofs
        s("roof_tile", "Roof Tile", "Dachziegel");
        s("roof_outer_corner", "Roof Outer Corner", "Dach Außenecke");
        s("roof_inner_corner", "Roof Inner Corner", "Dach Innenecke");
        s("roof_ridge", "Gabled Roof Ridge", "Satteldach-First");
        s("roof_hip_ridge", "Hip Roof Ridge", "Walmdach-First");
        s("roof_valley", "Gabled Roof Valley", "Satteldach-Kehle");
        s("roof_hip_valley", "Hip Roof Valley", "Walmdach-Kehle");
        s("roof_overhang", "Roof Overhang", "Dachüberstand");
        s("roof_overhang_outer_corner", "Roof Overhang Outer Corner", "Dachüberstand Außenecke");
        s("roof_overhang_inner_corner", "Roof Overhang Inner Corner", "Dachüberstand Innenecke");
        s("gable_overhang_left", "Gable Overhang LH", "Giebelüberstand links");
        s("gable_overhang_right", "Gable Overhang RH", "Giebelüberstand rechts");
        s("gable_overhang_left_end", "Gable Overhang LH End", "Giebelüberstand links Ende");
        s("gable_overhang_right_end", "Gable Overhang RH End", "Giebelüberstand rechts Ende");
        s("ridge_overhang", "Ridge Overhang", "Firstüberstand");
        s("valley_overhang", "Valley Overhang", "Kehlüberstand");
        s("bevelled_outer_corner", "Bevelled Outer Corner", "Abgeschrägte Außenecke");
        s("bevelled_inner_corner", "Bevelled Inner Corner", "Abgeschrägte Innenecke");
        s("slope_shallow_low", "Shallow Slope (Low)", "Flache Schräge (unten)");
        s("slope_shallow_high", "Shallow Slope (High)", "Flache Schräge (oben)");
        s("slope_shallow_outer_low", "Shallow Outer Corner (Low)", "Flache Außenecke (unten)");
        s("slope_shallow_inner_low", "Shallow Inner Corner (Low)", "Flache Innenecke (unten)");
        s("slope_shallow_outer_high", "Shallow Outer Corner (High)", "Flache Außenecke (oben)");
        s("slope_shallow_inner_high", "Shallow Inner Corner (High)", "Flache Innenecke (oben)");
        s("slope_steep_low", "Steep Slope (Low)", "Steile Schräge (unten)");
        s("slope_steep_high", "Steep Slope (High)", "Steile Schräge (oben)");
        s("slope_strip", "Slope Strip", "Schrägleiste");
        s("wedge", "Wedge", "Keil");
        s("gable_peak", "Gable Peak", "Giebelspitze");
        s("pyramid", "Pyramid", "Pyramide");
        s("pyramid_tall", "Tall Pyramid", "Hohe Pyramide");
        s("gutter", "Gutter", "Dachrinne");
        // round
        s("cylinder", "Cylinder", "Zylinder");
        s("half_cylinder", "Half Cylinder", "Halbzylinder");
        s("quarter_cylinder", "Quarter Cylinder", "Viertelzylinder");
        s("round_outer_corner", "Round Outer Corner", "Runde Außenecke");
        s("round_inner_corner", "Round Inner Corner", "Runde Innenecke");
        s("round_pillar", "Round Pillar", "Runde Säule");
        s("round_post", "Round Post", "Runder Pfosten");
        s("round_pole", "Round Pole", "Runde Stange");
        s("sphere", "Sphere", "Kugel");
        s("hemisphere", "Hemisphere", "Halbkugel");
        s("quarter_sphere", "Quarter Sphere", "Viertelkugel");
        s("quarter_hemisphere", "Quarter Hemisphere", "Viertel-Halbkugel");
        s("round_outer_corner_cap", "Round Outer Corner Cap", "Runde Außeneckkappe");
        s("round_inner_corner_cap", "Round Inner Corner Cap", "Runde Inneneckkappe");
        s("round_pillar_base", "Round Pillar Base", "Säulenfuß");
        s("column_fluted", "Fluted Column", "Kannelierte Säule");
        s("pillar_octagon", "Octagonal Pillar", "Achteckige Säule");
        s("pipe", "Pipe", "Rohr");
        s("round_plate", "Round Plate", "Runde Platte");
        s("round_corner_small", "Small Round Corner", "Kleine runde Ecke");
        s("half_round_wall", "Half Round Wall", "Halbrunde Wand");
        s("bullnose_small", "Small Bullnose", "Kleine Rundkante");
        s("sphere_cove", "Spherical Cove", "Kugelkehle");
        s("cone", "Cone", "Kegel");
        // arches
        s("arch_d1", "Arch Diameter 1", "Bogen Durchmesser 1");
        s("arch_d2", "Arch Diameter 2", "Bogen Durchmesser 2");
        s("arch_d3_a", "Arch Diameter 3 Part A", "Bogen Durchmesser 3 Teil A");
        s("arch_d3_b", "Arch Diameter 3 Part B", "Bogen Durchmesser 3 Teil B");
        s("arch_d3_c", "Arch Diameter 3 Part C", "Bogen Durchmesser 3 Teil C");
        s("arch_d4_a", "Arch Diameter 4 Part A", "Bogen Durchmesser 4 Teil A");
        s("arch_d4_b", "Arch Diameter 4 Part B", "Bogen Durchmesser 4 Teil B");
        s("arch_d4_c", "Arch Diameter 4 Part C", "Bogen Durchmesser 4 Teil C");
        s("arch_slim", "Slim Arch", "Schmaler Bogen");
        s("arch_pointed", "Pointed Arch", "Spitzbogen");
        s("arch_segmental", "Segmental Arch", "Segmentbogen");
        s("arch_band", "Arch Band", "Bogenband");
        // classic
        s("doric_capital", "Doric Capital", "Dorisches Kapitell");
        s("ionic_capital", "Ionic Capital", "Ionisches Kapitell");
        s("corinthian_capital", "Corinthian Capital", "Korinthisches Kapitell");
        s("triglyph", "Triglyph", "Triglyphe");
        s("triglyph_corner", "Triglyph Corner", "Triglyphen-Ecke");
        s("metope", "Metope", "Metope");
        s("architrave", "Architrave", "Architrav");
        s("architrave_corner", "Architrave Corner", "Architrav-Ecke");
        s("cornice_bottom", "Cornice Bottom", "Gesims unten");
        s("cornice_left", "Cornice LH", "Gesims links");
        s("cornice_right", "Cornice RH", "Gesims rechts");
        s("cornice_left_end", "Cornice LH End", "Gesims links Ende");
        s("cornice_right_end", "Cornice RH End", "Gesims rechts Ende");
        s("cornice_ridge", "Cornice Ridge", "Gesims First");
        s("cornice_valley", "Cornice Valley", "Gesims Kehle");
        s("molding", "Moulding", "Zierleiste");
        s("dentil", "Dentil", "Zahnschnitt");
        s("panel_fluted", "Fluted Panel", "Kanneliertes Paneel");
        s("pilaster", "Pilaster", "Pilaster");
        s("baseboard", "Baseboard", "Sockelleiste");
        s("wall_rail", "Wall Rail", "Wandleiste");
        s("corbel", "Corbel", "Konsole");
        s("corbel_stepped", "Stepped Corbel", "Gestufte Konsole");
        s("door_trim", "Door Trim", "Türzarge");
        s("grooved_block", "Grooved Block", "Gerillter Block");
        s("raised_panel", "Raised Panel", "Erhabene Füllung");
        s("recessed_panel", "Recessed Panel", "Vertiefte Füllung");
        s("plinth", "Plinth", "Sockel");
        // windows
        s("window_frame", "Window Frame", "Fensterrahmen");
        s("window_corner", "Window Corner", "Fensterecke");
        s("window_mullion", "Window Mullion", "Fensterpfosten");
        s("window_frame_cross", "Cross Window", "Kreuzfenster");
        s("window_frame_transom", "Transom Window", "Fenster mit Kämpfer");
        s("window_frame_grid", "Grid Window", "Sprossenfenster");
        s("window_round", "Round Window", "Rundfenster");
        s("window_sill", "Window Sill", "Fensterbank");
        s("shutter", "Shutter", "Fensterladen");
        // railings
        s("plain_balustrade", "Plain Balustrade", "Schlichte Balustrade");
        s("plain_balustrade_outer_corner", "Plain Outer Corner Balustrade", "Schlichte Balustrade Außenecke");
        s("plain_balustrade_inner_corner", "Plain Inner Corner Balustrade", "Schlichte Balustrade Innenecke");
        s("plain_balustrade_newel", "Plain Balustrade with Newel", "Schlichte Balustrade mit Pfosten");
        s("plain_balustrade_end", "Plain Balustrade End", "Schlichte Balustrade Ende");
        s("plain_banister", "Plain Banister", "Schlichtes Treppengeländer");
        s("plain_banister_top", "Plain Banister Top Transition", "Schlichtes Treppengeländer Übergang oben");
        s("plain_banister_bottom", "Plain Banister Bottom Transition", "Schlichtes Treppengeländer Übergang unten");
        s("plain_banister_end", "Plain Banister End", "Schlichtes Treppengeländer Ende");
        s("plain_banister_inner_corner", "Plain Banister Inner Corner", "Schlichtes Treppengeländer Innenecke");
        s("fancy_balustrade", "Fancy Balustrade", "Verzierte Balustrade");
        s("fancy_balustrade_corner", "Fancy Corner Balustrade", "Verzierte Balustrade Ecke");
        s("fancy_balustrade_newel", "Fancy Balustrade with Newel", "Verzierte Balustrade mit Pfosten");
        s("fancy_newel", "Fancy Newel", "Verzierter Pfosten");
        s("tall_fancy_newel", "Tall Fancy Newel", "Hoher verzierter Pfosten");
        s("fancy_banister", "Fancy Banister", "Verziertes Treppengeländer");
        s("fancy_banister_top", "Fancy Banister Top Transition", "Verziertes Treppengeländer Übergang oben");
        s("fancy_banister_bottom", "Fancy Banister Bottom Transition", "Verziertes Treppengeländer Übergang unten");
        s("fancy_banister_end", "Fancy Banister End", "Verziertes Treppengeländer Ende");
        s("railing", "Railing", "Reling");
        s("picket_fence", "Picket Fence", "Lattenzaun");

        List<String> missing = new ArrayList<>();
        for (Shape shape : ShapeLibrary.all()) {
            if (!EN_DE.containsKey(shape.translationKey())) missing.add(shape.id());
        }
        for (ShapeCategory c : ShapeCategory.values()) {
            if (!EN_DE.containsKey(c.translationKey())) missing.add(c.translationKey());
        }
        for (String key : EN_DE.keySet()) {
            if (key.startsWith("shape.shapescraft.") && ShapeLibrary.byId(key.substring(18)) == null) {
                missing.add("unused: " + key);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Lang problems: " + missing);
        }
        Path dir = Path.of("src/main/resources/assets/shapescraft/lang");
        Files.createDirectories(dir);
        write(dir.resolve("en_us.json"), 0);
        write(dir.resolve("de_de.json"), 1);
        System.out.println("Wrote " + EN_DE.size() + " keys");
    }

    private static void write(Path file, int column) throws Exception {
        StringBuilder sb = new StringBuilder("{\n");
        int i = 0;
        for (Map.Entry<String, String[]> e : EN_DE.entrySet()) {
            sb.append("  \"").append(e.getKey()).append("\": \"").append(e.getValue()[column].replace("\"", "\\\"")).append('"');
            sb.append(++i < EN_DE.size() ? ",\n" : "\n");
        }
        sb.append("}\n");
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
    }
}
