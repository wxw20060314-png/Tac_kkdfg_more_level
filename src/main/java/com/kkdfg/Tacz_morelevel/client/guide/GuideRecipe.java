package com.kkdfg.Tacz_morelevel.client.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** A display-only recipe defined entirely by its page JSON. */
record GuideRecipe(int columns, int rows, int slotSize, int gap, int resultX, int resultY,
        JsonArray ingredients, JsonElement result) {

    static GuideRecipe read(JsonObject o) {
        if (!o.has("ingredients") || !o.get("ingredients").isJsonArray())
            throw new IllegalArgumentException("Guide recipe needs an inline ingredients array");
        JsonArray ingredients = o.getAsJsonArray("ingredients");
        int columns = integer(o, "columns", 3, 1, 3);
        int rows = integer(o, "rows", Math.max(1, (ingredients.size() + columns - 1) / columns), 1, 3);
        if (ingredients.size() > columns * rows)
            throw new IllegalArgumentException("Guide recipe has more ingredients than slots");
        int slotSize = integer(o, "slot_size", 18, 18, 36);
        int gap = integer(o, "gap", 2, 0, 12);
        int gridWidth = columns * slotSize + (columns - 1) * gap;
        int gridHeight = rows * slotSize + (rows - 1) * gap;
        int resultX = integer(o, "result_x", gridWidth + 24, 0, 4096);
        int resultY = integer(o, "result_y", (gridHeight - slotSize) / 2, 0, 4096);
        for (JsonElement slot : ingredients) {
            if (slot.isJsonNull()) continue;
            if (slot.isJsonArray()) {
                for (JsonElement choice : slot.getAsJsonArray()) validateStack(choice);
            } else validateStack(slot);
        }
        JsonElement result = o.get("result");
        validateStack(result);
        return new GuideRecipe(columns, rows, slotSize, gap, resultX, resultY, ingredients, result);
    }

    int gridWidth() { return columns * slotSize + (columns - 1) * gap; }
    int gridHeight() { return rows * slotSize + (rows - 1) * gap; }

    private static void validateStack(JsonElement value) {
        if (value == null || value.isJsonNull())
            throw new IllegalArgumentException("Guide recipe item/result cannot be null");
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            if (value.getAsString().isBlank()) throw new IllegalArgumentException("Empty guide item ID");
            return;
        }
        if (!value.isJsonObject()) throw new IllegalArgumentException("Invalid guide recipe item");
        JsonObject stack = value.getAsJsonObject();
        if (!stack.has("id") || !stack.get("id").isJsonPrimitive()
                || !stack.getAsJsonPrimitive("id").isString() || stack.get("id").getAsString().isBlank())
            throw new IllegalArgumentException("Guide recipe item needs an id");
        integer(stack, "count", 1, 1, Integer.MAX_VALUE);
        if (stack.has("nbt") && (!stack.get("nbt").isJsonPrimitive()
                || !stack.getAsJsonPrimitive("nbt").isString()))
            throw new IllegalArgumentException("Guide recipe nbt must be a string");
    }

    private static int integer(JsonObject o, String key, int fallback, int min, int max) {
        double value = o.has(key) ? o.get(key).getAsDouble() : fallback;
        if (!Double.isFinite(value) || value != Math.rint(value) || value < min || value > max)
            throw new IllegalArgumentException("Guide recipe " + key + " must be an integer in " + min + ".." + max);
        return (int) value;
    }
}
