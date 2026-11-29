package com.kkdfg.Tacz_morelevel.client.guide;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.mojang.logging.LogUtils;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

/** Entirely client-side, resource-pack-overridable, atomically replaced on reload. */
public final class GuideResources extends SimplePreparableReloadListener<Map<ResourceLocation, JsonObject>> {
    public static final GuideResources INSTANCE = new GuideResources();
    public static final ResourceLocation DEFAULT_BOOK =
            ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "war_judgment");
    private static final Logger LOGGER = LogUtils.getLogger();
    private Map<ResourceLocation, JsonObject> resources = Map.of();
    private int revision;

    private GuideResources() {}

    @Override
    protected Map<ResourceLocation, JsonObject> prepare(ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, JsonObject> result = new HashMap<>();
        manager.listResources("guidebook", id -> id.getPath().endsWith(".json")).forEach((id, resource) -> {
            try (Reader reader = resource.openAsReader()) {
                JsonObject value = JsonParser.parseReader(reader).getAsJsonObject();
                if ((int) GuideJson.number(value, "schema_version", 1) != 1)
                    throw new IllegalArgumentException("Unsupported schema_version");
                if (GuideJson.bool(value, "enabled", true)) result.put(id, value);
            } catch (Exception ex) {
                LOGGER.warn("Skipping guide resource {}: {}", id, ex.toString());
            }
        });
        return Map.copyOf(result);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonObject> data, ResourceManager manager, ProfilerFiller profiler) {
        resources = data;
        revision++;
    }

    int revision() { return revision; }

    JsonObject get(String folder, ResourceLocation id) {
        return resources.get(ResourceLocation.fromNamespaceAndPath(
                id.getNamespace(), "guidebook/" + folder + "/" + id.getPath() + ".json"));
    }

    JsonObject book(ResourceLocation id) {
        JsonObject book = get("books", id);
        return book != null ? book : new JsonObject();
    }

    ResourceLocation root(JsonObject book) {
        try { return GuideJson.id(GuideJson.string(book, "root", "tacz_morelevel:root")); }
        catch (RuntimeException ex) { return ResourceLocation.fromNamespaceAndPath(Tacz_MoreLevel.MOD_ID, "root"); }
    }

    JsonObject node(ResourceLocation id, ResourceLocation root) {
        JsonObject node = get("nodes", id);
        if (node == null && id.equals(root)) {
            node = new JsonObject();
            node.addProperty("title", "战争判罚手册");
        }
        return node;
    }

    static Iterable<JsonElement> components(JsonObject node) {
        return node.has("components") ? node.getAsJsonArray("components") : new com.google.gson.JsonArray();
    }
}
