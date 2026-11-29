package com.kkdfg.Tacz_morelevel.client.guide;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/** Shared decoding rules for guide resources. */
final class GuideJson {
    private GuideJson() {}

    static String string(JsonObject o, String key, String fallback) {
        return o.has(key) ? o.get(key).getAsString() : fallback;
    }

    static float number(JsonObject o, String key, float fallback) {
        float value = o.has(key) ? o.get(key).getAsFloat() : fallback;
        if (!Float.isFinite(value)) throw new IllegalArgumentException("Non-finite " + key);
        return value;
    }

    static boolean bool(JsonObject o, String key, boolean fallback) {
        return o.has(key) ? o.get(key).getAsBoolean() : fallback;
    }

    static JsonObject object(JsonObject o, String key) {
        return o.has(key) ? o.getAsJsonObject(key) : new JsonObject();
    }

    static ResourceLocation id(String value) {
        ResourceLocation id = ResourceLocation.tryParse(value);
        if (id == null) throw new IllegalArgumentException("Invalid resource ID: " + value);
        return id;
    }

    static int color(JsonObject o, String key, int fallback) {
        if (!o.has(key)) return fallback;
        String text = o.get(key).getAsString();
        return text.startsWith("#") ? (int) Long.parseLong(text.substring(1), 16)
                : text.startsWith("0x") ? (int) Long.parseLong(text.substring(2), 16)
                : o.get(key).getAsInt();
    }

    static MutableComponent text(JsonElement value) {
        if (value == null || value.isJsonNull()) return Component.empty();
        if (value.isJsonPrimitive()) return Component.literal(value.getAsString());
        JsonObject o = value.getAsJsonObject();
        return o.has("translate") ? Component.translatable(o.get("translate").getAsString())
                : Component.literal(string(o, "literal", ""));
    }

    static ItemStack stack(JsonElement value) throws Exception {
        JsonObject o = value.isJsonPrimitive() ? new JsonObject() : value.getAsJsonObject();
        ResourceLocation id = id(value.isJsonPrimitive() ? value.getAsString() : string(o, "id", ""));
        if (!ForgeRegistries.ITEMS.containsKey(id)) throw new IllegalArgumentException("Unknown item " + id);
        ItemStack stack = new ItemStack(ForgeRegistries.ITEMS.getValue(id), Math.max(1, (int) number(o, "count", 1)));
        if (o.has("nbt")) stack.setTag(TagParser.parseTag(o.get("nbt").getAsString()));
        return stack;
    }
}
