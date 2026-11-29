package com.kkdfg.Tacz_morelevel.client.guide;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.kkdfg.Tacz_morelevel.Tacz_MoreLevel;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/** Fixed-coordinate book canvas. Every button/link has just one operation: navigate. */
public final class GuideScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String DEFAULT_TEXTURE = "tacz_morelevel:textures/guidebook/book_open.png";
    private final ResourceLocation bookId;
    private final GuideResources resources = GuideResources.INSTANCE;
    private final Map<ResourceLocation, int[]> textureSizes = new HashMap<>();
    private final Set<String> reportedErrors = new HashSet<>();
    private final Set<String> brokenComponents = new HashSet<>();
    private final GuideComponents components = new GuideComponents(this);
    private JsonObject book;
    private ResourceLocation root;
    private ResourceLocation current;
    private ResourceLocation pending;
    private JsonObject animation;
    private int revision = -1;
    private long turnStarted;
    private float canvasWidth = 480;
    private float canvasHeight = 320;
    private float scale = 1;
    private float originX;
    private float originY;
    private ResourceLocation hoveredTarget;
    private ItemStack hoveredItem = ItemStack.EMPTY;
    private Component hoveredTooltip;
    private boolean opened;

    public GuideScreen(ResourceLocation bookId) {
        super(Component.translatable("item.tacz_morelevel.guide_book"));
        this.bookId = bookId;
        refreshResources();
    }

    private void refreshResources() {
        book = resources.book(bookId);
        root = resources.root(book);
        if (current == null || resources.node(current, root) == null) current = root;
        pending = null;
        animation = null;
        textureSizes.clear();
        reportedErrors.clear();
        brokenComponents.clear();
        components.clear();
        revision = resources.revision();
        try {
            if (book.has("canvas")) {
                canvasWidth = Math.max(160, Math.min(2048, book.getAsJsonArray("canvas").get(0).getAsFloat()));
                canvasHeight = Math.max(100, Math.min(2048, book.getAsJsonArray("canvas").get(1).getAsFloat()));
                if (!Float.isFinite(canvasWidth) || !Float.isFinite(canvasHeight)) throw new IllegalArgumentException("canvas");
            } else { canvasWidth = 480; canvasHeight = 320; }
        } catch (RuntimeException ex) { canvasWidth = 480; canvasHeight = 320; report("book canvas", ex); }
    }

    @Override
    protected void init() {
        super.init();
        if (!opened) {
            opened = true;
            playSound("open", "minecraft:item.book.page_turn");
        }
    }

    boolean exists(String target) {
        try { return resources.node(GuideJson.id(target), root) != null; }
        catch (RuntimeException ex) { return false; }
    }

    void hoverTarget(String target) {
        if (exists(target)) hoveredTarget = GuideJson.id(target);
    }

    void hoverItem(ItemStack item) { hoveredItem = item; }
    void hoverTooltip(Component text) { hoveredTooltip = text; }

    private void navigate(ResourceLocation target) {
        if (resources.node(target, root) == null || target.equals(current)) return;
        // Input is ignored during a transition; animations never queue.
        pending = target;
        turnStarted = System.nanoTime();
        animation = null;
        try {
            String id = GuideJson.string(book, "transition", "tacz_morelevel:page_turn");
            animation = resources.get("animations", GuideJson.id(id));
        } catch (RuntimeException ex) { report("transition", ex); }
        playSound("turn", "minecraft:item.book.page_turn");
        boolean enabled = true;
        try { enabled = GuideJson.bool(book, "animations", true); }
        catch (RuntimeException ex) { report("animations", ex); }
        if (animation == null || !enabled) finishTurn();
    }

    private void finishTurn() {
        if (pending != null) current = pending;
        pending = null;
        animation = null;
        components.clear();
    }

    private void playSound(String key, String fallback) {
        try {
            String name = GuideJson.string(GuideJson.object(book, "sounds"), key, fallback);
            if (name.isEmpty()) return;
            ResourceLocation id = GuideJson.id(name);
            if (ForgeRegistries.SOUND_EVENTS.containsKey(id)) {
                Minecraft.getInstance().getSoundManager().play(
                        SimpleSoundInstance.forUI(ForgeRegistries.SOUND_EVENTS.getValue(id), 1));
            }
        } catch (RuntimeException ex) { report("sound " + key, ex); }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (revision != resources.revision()) refreshResources();
        renderBackground(graphics);
        scale = Math.max(0.01F, Math.min((width - 12F) / canvasWidth, (height - 12F) / canvasHeight));
        originX = (width - canvasWidth * scale) / 2;
        originY = (height - canvasHeight * scale) / 2;
        float localX = (mouseX - originX) / scale;
        float localY = (mouseY - originY) / scale;
        hoveredTarget = null;
        hoveredItem = ItemStack.EMPTY;
        hoveredTooltip = null;
        graphics.pose().pushPose();
        graphics.pose().translate(originX, originY, 0);
        graphics.pose().scale(scale, scale, 1);
        try {
            if (pending != null && animation != null) {
                try { drawAnimation(graphics); }
                catch (Exception ex) { report("animation", ex); finishTurn(); }
            }
            if (pending == null) {
                texture(graphics, GuideJson.string(book, "background", DEFAULT_TEXTURE),
                        0, 0, (int) canvasWidth, (int) canvasHeight, null);
                JsonObject node = resources.node(current, root);
                if (node == null) { current = root; node = resources.node(root, root); }
                if (node.has("title")) graphics.drawCenteredString(font, GuideJson.text(node.get("title")),
                        (int) canvasWidth / 4, 28, 0x49352A);
                boolean empty = true;
                try {
                    for (JsonElement element : GuideResources.components(node)) {
                        empty = false;
                        drawComponent(graphics, element, localX, localY);
                    }
                } catch (RuntimeException ex) { report("node " + current, ex); }
                if (empty) graphics.drawCenteredString(font, Component.translatable("guide.tacz_morelevel.empty"),
                        (int) canvasWidth / 4, 68, 0x78654F);
                if (book.has("buttons")) {
                    for (JsonElement element : book.getAsJsonArray("buttons"))
                        drawComponent(graphics, element, localX, localY);
                }
            }
        } catch (Exception ex) { report("book " + bookId, ex); }
        finally { graphics.pose().popPose(); }
        super.render(graphics, mouseX, mouseY, partialTick);
        if (!hoveredItem.isEmpty()) graphics.renderTooltip(font, hoveredItem, mouseX, mouseY);
        else if (hoveredTooltip != null) graphics.renderTooltip(font, hoveredTooltip, mouseX, mouseY);
    }

    private void drawComponent(GuiGraphics graphics, JsonElement element, float mouseX, float mouseY) {
        String key = current + ":" + element;
        graphics.pose().pushPose();
        try {
            if (brokenComponents.contains(key)) { drawMissingComponent(graphics, element); return; }
            components.render(graphics, element.getAsJsonObject(), mouseX, mouseY);
        }
        catch (Exception ex) {
            brokenComponents.add(key);
            report("component in " + current + ": " + element, ex);
            drawMissingComponent(graphics, element);
        }
        finally { graphics.pose().popPose(); }
    }

    private void drawMissingComponent(GuiGraphics graphics, JsonElement element) {
        try {
            JsonObject o = element.getAsJsonObject();
            int x = (int) GuideJson.number(o, "x", 0), y = (int) GuideJson.number(o, "y", 0);
            if (o.has("bounds")) { x = o.getAsJsonArray("bounds").get(0).getAsInt(); y = o.getAsJsonArray("bounds").get(1).getAsInt(); }
            graphics.drawString(font, "?", x, y, 0x995555, false);
        } catch (RuntimeException ignored) { /* A malformed component must not take down other components. */ }
    }

    private void drawAnimation(GuiGraphics graphics) throws Exception {
        var frames = animation.getAsJsonArray("frames");
        if (frames == null || frames.isEmpty()) { finishTurn(); return; }
        long elapsed = (System.nanoTime() - turnStarted) / 1_000_000;
        int index = 0;
        while (index < frames.size()) {
            long duration = Math.max(1, (long) GuideJson.number(frames.get(index).getAsJsonObject(), "duration_ms", 40));
            if (elapsed < duration) break;
            elapsed -= duration;
            index++;
        }
        if (index >= frames.size()) { finishTurn(); return; }
        JsonObject frame = frames.get(index).getAsJsonObject();
        var rect = frame.getAsJsonArray("rect");
        int[] crop = { rect.get(0).getAsInt(), rect.get(1).getAsInt(), rect.get(2).getAsInt(), rect.get(3).getAsInt() };
        texture(graphics, GuideJson.string(animation, "texture", ""),
                (int) GuideJson.number(animation, "x", 0), (int) GuideJson.number(animation, "y", 0),
                (int) GuideJson.number(animation, "width", canvasWidth),
                (int) GuideJson.number(animation, "height", canvasHeight), crop);
    }

    void texture(GuiGraphics graphics, String name, int x, int y, int w, int h, int[] crop) throws Exception {
        if (w <= 0 || h <= 0) return;
        ResourceLocation id = GuideJson.id(name);
        int[] size = textureSizes.get(id);
        if (size == null) {
            try (var input = Minecraft.getInstance().getResourceManager().open(id);
                    NativeImage image = NativeImage.read(input)) {
                size = new int[] {image.getWidth(), image.getHeight()};
            } catch (Exception ex) { size = new int[] {0, 0}; report("texture " + id, ex); }
            textureSizes.put(id, size);
        }
        if (size[0] == 0 || size[1] == 0) {
            graphics.fill(x, y, x + w, y + h, 0xFFE1CEAC);
            graphics.renderOutline(x, y, w, h, 0xFF995555);
            return;
        }
        int[] region = crop == null ? new int[] {0, 0, size[0], size[1]} : crop;
        if (region[0] < 0 || region[1] < 0 || region[2] <= 0 || region[3] <= 0
                || region[0] + region[2] > size[0] || region[1] + region[3] > size[1])
            throw new IllegalArgumentException("Texture crop outside " + id);
        graphics.blit(id, x, y, w, h, (float) region[0], (float) region[1], region[2], region[3], size[0], size[1]);
    }

    void scissor(GuiGraphics graphics, int x, int y, int w, int h) {
        graphics.enableScissor((int) (originX + x * scale), (int) (originY + y * scale),
                (int) Math.ceil(originX + (x + w) * scale), (int) Math.ceil(originY + (y + h) * scale));
    }

    void report(String where, Exception ex) {
        if (reportedErrors.add(where)) LOGGER.warn("Guide {}: {}", where, ex.toString());
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && hoveredTarget != null && pending == null) {
            navigate(hoveredTarget);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public void removed() {
        components.clear();
        textureSizes.clear();
        pending = null;
        playSound("close", "");
        super.removed();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
