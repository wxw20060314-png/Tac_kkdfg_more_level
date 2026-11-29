package com.kkdfg.Tacz_morelevel.client.guide;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;

/** Runs with Gson alone: no game client, Forge bootstrap, or Gradle invocation. */
public final class GuideInlineRecipeSmokeTest {
    private static int checks;

    public static void main(String[] args) throws Exception {
        GuideRecipe grid = read("{\"ingredients\":[null,\"minecraft:stone\",null,null,\"minecraft:stick\"],\"result\":{\"id\":\"minecraft:stone_sword\",\"count\":2}}");
        check(grid.columns() == 3 && grid.rows() == 2, "rows are inferred without losing empty slots");
        check(grid.resultY() == 10 && grid.resultX() == 82, "output is centered beside the grid");
        GuideRecipe smithing = read("{\"columns\":3,\"rows\":1,\"slot_size\":24,\"gap\":4,\"ingredients\":[\"minecraft:diamond\",null,\"minecraft:netherite_ingot\"],\"result\":\"minecraft:netherite_sword\"}");
        check(smithing.gridWidth() == 80 && smithing.gridHeight() == 24, "custom slot size controls geometry");
        GuideRecipe alternatives = read("{\"ingredients\":[[\"minecraft:oak_planks\",\"minecraft:birch_planks\"],[]],\"result\":{\"id\":\"tacz:modern_kinetic_gun\",\"nbt\":\"{GunId:\\\"tacz:ak47\\\"}\"}}");
        check(alternatives.ingredients().get(0).getAsJsonArray().size() == 2, "explicit alternatives are preserved");
        check(alternatives.result().getAsJsonObject().get("nbt").getAsString().contains("tacz:ak47"), "gun NBT is preserved");
        reject("{\"recipe\":\"minecraft:crafting_table\"}");
        reject("{\"ingredients\":[],\"result\":null}");
        reject("{\"columns\":1,\"rows\":1,\"ingredients\":[null,null],\"result\":\"minecraft:stone\"}");
        reject("{\"columns\":0,\"ingredients\":[],\"result\":\"minecraft:stone\"}");
        reject("{\"columns\":1.5,\"ingredients\":[],\"result\":\"minecraft:stone\"}");
        reject("{\"slot_size\":\"NaN\",\"ingredients\":[],\"result\":\"minecraft:stone\"}");
        reject("{\"result_x\":-1,\"ingredients\":[],\"result\":\"minecraft:stone\"}");
        reject("{\"ingredients\":[{\"id\":\"minecraft:stone\",\"count\":0}],\"result\":\"minecraft:stone\"}");
        reject("{\"ingredients\":[[[\"minecraft:stone\"]]],\"result\":\"minecraft:stone\"}");
        int pages = 0;
        try (var paths = Files.walk(Path.of(args[0]))) {
            for (Path path : paths.filter(p -> p.toString().endsWith(".json")).toList()) {
                JsonObject node = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                if (!node.has("components")) continue;
                for (var element : node.getAsJsonArray("components")) {
                    JsonObject component = element.getAsJsonObject();
                    if (!component.has("type") || !component.get("type").getAsString().equals("recipe")) continue;
                    GuideRecipe recipe = GuideRecipe.read(component);
                    check(!component.has("recipe"), "page recipe is independent of recipe IDs");
                    int width = component.get("width").getAsInt(), height = component.get("height").getAsInt();
                    check(Math.max(recipe.gridWidth(), recipe.resultX() + recipe.slotSize()) <= width
                            && Math.max(recipe.gridHeight(), recipe.resultY() + recipe.slotSize()) <= height,
                            "recipe fits its page bounds: " + path);
                    pages++;
                }
            }
        }
        check(pages > 0, "the book contains real inline recipe displays");
        System.out.println("Inline recipe checks passed: " + checks + "; recipe displays: " + pages);
    }

    private static GuideRecipe read(String json) { return GuideRecipe.read(JsonParser.parseString(json).getAsJsonObject()); }
    private static void reject(String json) {
        boolean rejected = false;
        try { read(json); } catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected, "malformed recipe must be rejected: " + json);
    }
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        checks++;
    }
}
