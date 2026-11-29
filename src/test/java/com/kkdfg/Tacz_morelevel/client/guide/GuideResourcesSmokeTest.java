package com.kkdfg.Tacz_morelevel.client.guide;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.InactiveProfiler;

/** Exercises real reloads without launching the game or adding a testing framework dependency. */
public final class GuideResourcesSmokeTest {
    private static int checks;

    public static void main(String[] args) {
        var resources = GuideResources.INSTANCE;
        var root = GuideJson.id("tacz_morelevel:root");
        var boss = GuideJson.id("addon:bosses/test");
        Map<ResourceLocation, Resource> files = new HashMap<>();
        put(files, "tacz_morelevel:guidebook/nodes/root.json", "{\"title\":\"目录\"}");
        put(files, "addon:guidebook/nodes/bosses/test.json", "{\"components\":[{\"type\":\"text\",\"text\":\"Boss\"}]}");
        put(files, "addon:guidebook/nodes/disabled.json", "{\"enabled\":false}");
        put(files, "addon:guidebook/nodes/broken.json", "{broken json");
        put(files, "addon:guidebook/nodes/future.json", "{\"schema_version\":99}");
        put(files, "addon:guidebook/nodes/not_a_node.png", "not json");
        ResourceManager manager = manager(files);
        var initial = resources.prepare(manager, InactiveProfiler.INSTANCE);
        check(initial.size() == 2, "bad, disabled, and future resources are isolated");
        resources.apply(initial, manager, InactiveProfiler.INSTANCE);
        check(resources.node(boss, root) != null, "another author's namespace is loadable");
        check(resources.node(root, root).get("title").getAsString().equals("目录"), "UTF-8 title survives loading");
        check(resources.node(GuideJson.id("addon:disabled"), root) == null, "disabled entries cannot be navigation targets");
        int revision = resources.revision();

        files.remove(GuideJson.id("addon:guidebook/nodes/bosses/test.json"));
        var deleted = resources.prepare(manager, InactiveProfiler.INSTANCE);
        check(resources.node(boss, root) != null, "preparation leaves the active snapshot intact");
        resources.apply(deleted, manager, InactiveProfiler.INSTANCE);
        check(resources.node(boss, root) == null, "deleted JSON does not survive a reload");
        check(resources.revision() > revision, "open screens can detect the reload");

        files.clear();
        resources.apply(resources.prepare(manager, InactiveProfiler.INSTANCE), manager, InactiveProfiler.INSTANCE);
        check(resources.node(root, root) != null, "deleting all content still leaves an empty root");
        check(!resources.components(resources.node(root, root)).iterator().hasNext(), "the fallback does not invent content nodes");

        JsonObject style = JsonParser.parseString("{\"color\":\"#B24BF3\",\"x\":\"NaN\"}").getAsJsonObject();
        check(GuideJson.color(style, "color", 0) == 0xB24BF3, "RGB colors decode correctly");
        boolean rejected = false;
        try { GuideJson.number(style, "x", 0); } catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected, "non-finite coordinates are rejected");
        System.out.println("Guide resource smoke checks passed: " + checks);
    }

    private static void check(boolean result, String label) {
        if (!result) throw new AssertionError(label);
        checks++;
    }

    private static void put(Map<ResourceLocation, Resource> files, String id, String json) {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        files.put(GuideJson.id(id), new Resource(null, () -> new ByteArrayInputStream(bytes)));
    }

    @SuppressWarnings("unchecked")
    private static ResourceManager manager(Map<ResourceLocation, Resource> files) {
        return (ResourceManager) Proxy.newProxyInstance(ResourceManager.class.getClassLoader(),
                new Class<?>[] {ResourceManager.class}, (proxy, method, args) -> {
                    if (method.getName().equals("listResources")) {
                        Map<ResourceLocation, Resource> result = new HashMap<>();
                        String folder = (String) args[0];
                        Predicate<ResourceLocation> filter = (Predicate<ResourceLocation>) args[1];
                        files.forEach((id, resource) -> {
                            if (id.getPath().startsWith(folder + "/") && filter.test(id)) result.put(id, resource);
                        });
                        return result;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }
}
