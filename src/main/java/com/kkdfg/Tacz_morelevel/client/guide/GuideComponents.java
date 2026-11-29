package com.kkdfg.Tacz_morelevel.client.guide;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.Lighting;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Quaternionf;

/** Render-only components: no real entities, AI ticks, world mutations, or executable JSON actions. */
final class GuideComponents {
    private final GuideScreen screen;
    private final Minecraft mc = Minecraft.getInstance();
    private final Map<String, LivingEntity> entities = new HashMap<>();
    private final Map<String, ItemStack> items = new HashMap<>();
    private final Map<String, GuideRecipe> recipes = new HashMap<>();

    GuideComponents(GuideScreen screen) { this.screen = screen; }
    void clear() { entities.clear(); items.clear(); recipes.clear(); }

    void render(GuiGraphics graphics, JsonObject o, float mouseX, float mouseY) throws Exception {
        if (!GuideJson.bool(o, "visible", true)) return;
        String type = GuideJson.string(o, "type", "");
        int x = (int) GuideJson.number(o, "x", 0);
        int y = (int) GuideJson.number(o, "y", 0);
        int w = Math.max(1, (int) GuideJson.number(o, "width", 160));
        int h = Math.max(1, (int) GuideJson.number(o, "height", type.equals("recipe") ? 64 : 20));
        // bounds is an optional shorthand for x/y/width/height.
        if (o.has("bounds")) {
            var b = o.getAsJsonArray("bounds");
            x = b.get(0).getAsInt(); y = b.get(1).getAsInt();
            w = Math.max(1, b.get(2).getAsInt()); h = Math.max(1, b.get(3).getAsInt());
        }
        boolean hovered = contains(mouseX, mouseY, x, y, w, h);
        switch (type) {
            case "image" -> {
                int[] crop = null;
                if (o.has("crop")) {
                    var c = o.getAsJsonArray("crop");
                    crop = new int[] {c.get(0).getAsInt(), c.get(1).getAsInt(), c.get(2).getAsInt(), c.get(3).getAsInt()};
                }
                screen.texture(graphics, GuideJson.string(o, "texture", ""), x, y, w, h, crop);
            }
            case "button", "link" -> button(graphics, o, x, y, w, h, hovered, type.equals("link"));
            case "text" -> text(graphics, o, x, y, w, h, mouseX, mouseY);
            case "item" -> item(graphics, stack(o.get("item")), x, y,
                    Math.max(1, (int) GuideJson.number(o, "size", 16)), mouseX, mouseY);
            case "entity" -> entity(graphics, o, x, y, w, h, mouseX, mouseY);
            case "recipe" -> recipe(graphics, o, x, y, w, h, mouseX, mouseY);
            default -> throw new IllegalArgumentException("Unknown component type: " + type);
        }
        if (hovered && o.has("tooltip")) screen.hoverTooltip(GuideJson.text(o.get("tooltip")));
    }

    private void button(GuiGraphics graphics, JsonObject o, int x, int y, int w, int h,
            boolean hovered, boolean link) throws Exception {
        String target = GuideJson.string(o, "target", "");
        boolean enabled = screen.exists(target);
        if (o.has("texture")) {
            String field = !enabled && o.has("disabled_texture") ? "disabled_texture"
                    : hovered && o.has("hover_texture") ? "hover_texture" : "texture";
            screen.texture(graphics, o.get(field).getAsString(), x, y, w, h, null);
        } else if (!link) {
            graphics.fill(x, y, x + w, y + h, enabled && hovered ? 0xDD9A7650 : 0xBB5E4733);
            graphics.renderOutline(x, y, w, h, 0xFFBA996B);
        }
        int color = GuideJson.color(o, "color", link ? 0x305F94 : 0xFFF0CC);
        if (!enabled) color = 0x777777;
        else if (hovered) color = GuideJson.color(o, "hover_color", 0xFFFFFF);
        Component label = GuideJson.text(o.has("text") ? o.get("text") : o.get("label"));
        screen.scissor(graphics, x, y, w, h);
        try { graphics.drawCenteredString(mc.font, label, x + w / 2, y + (h - mc.font.lineHeight) / 2, color); }
        finally { graphics.disableScissor(); }
        if (enabled && hovered) screen.hoverTarget(target);
    }

    private void text(GuiGraphics graphics, JsonObject o, int x, int y, int w, int h,
            float mouseX, float mouseY) {
        MutableComponent content = Component.empty();
        if (o.has("spans")) {
            for (JsonElement element : o.getAsJsonArray("spans")) {
                JsonObject span = element.getAsJsonObject();
                MutableComponent part = GuideJson.text(span.get("text"));
                Style style = Style.EMPTY.withColor(GuideJson.color(span, "color", 0x49352A))
                        .withBold(GuideJson.bool(span, "bold", false))
                        .withItalic(GuideJson.bool(span, "italic", false));
                if (span.has("target")) {
                    String target = span.get("target").getAsString();
                    if (screen.exists(target)) style = style.withUnderlined(true)
                            .withColor(GuideJson.color(span, "color", 0x305F94))
                            .withClickEvent(new ClickEvent(ClickEvent.Action.CHANGE_PAGE, target));
                    else style = style.withColor(0x777777);
                }
                content.append(part.withStyle(style));
            }
        } else content.append(GuideJson.text(o.get("text")));
        int lineHeight = Math.max(mc.font.lineHeight, (int) GuideJson.number(o, "line_height", 12));
        int color = GuideJson.color(o, "color", 0x49352A);
        int lineY = y;
        screen.scissor(graphics, x, y, w, h);
        try {
            for (FormattedCharSequence line : mc.font.split(content, w)) {
                if (lineY + mc.font.lineHeight > y + h) break;
                graphics.drawString(mc.font, line, x, lineY, color, false);
                if (contains(mouseX, mouseY, x, lineY, mc.font.width(line), mc.font.lineHeight)) {
                    Style style = mc.font.getSplitter().componentStyleAtWidth(line, (int) (mouseX - x));
                    if (style != null && style.getClickEvent() != null)
                        screen.hoverTarget(style.getClickEvent().getValue());
                }
                lineY += lineHeight;
            }
        } finally { graphics.disableScissor(); }
    }

    private ItemStack stack(JsonElement value) throws Exception {
        String key = value.toString();
        ItemStack result = items.get(key);
        if (result == null) { result = GuideJson.stack(value); items.put(key, result); }
        return result;
    }

    private void item(GuiGraphics graphics, ItemStack stack, int x, int y, int size,
            float mouseX, float mouseY) {
        if (stack.isEmpty()) return;
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(x, y, 0);
            graphics.pose().scale(size / 16F, size / 16F, 1);
            graphics.renderItem(stack, 0, 0);
            graphics.renderItemDecorations(mc.font, stack, 0, 0);
        } finally { graphics.pose().popPose(); }
        if (contains(mouseX, mouseY, x, y, size, size)) screen.hoverItem(stack);
    }

    private void entity(GuiGraphics graphics, JsonObject o, int x, int y, int w, int h,
            float mouseX, float mouseY) throws Exception {
        if (mc.level == null) return;
        String key = o.toString();
        LivingEntity preview = entities.get(key);
        if (preview == null) {
            ResourceLocation id = GuideJson.id(GuideJson.string(o, "entity", ""));
            if (!ForgeRegistries.ENTITY_TYPES.containsKey(id)) throw new IllegalArgumentException("Unknown entity " + id);
            var created = ForgeRegistries.ENTITY_TYPES.getValue(id).create(mc.level);
            if (!(created instanceof LivingEntity living)) throw new IllegalArgumentException("Preview must be a living entity");
            preview = living;
            if (o.has("nbt")) preview.load(TagParser.parseTag(o.get("nbt").getAsString()));
            if (preview instanceof Mob mob) mob.setNoAi(true);
            preview.setSilent(true);
            preview.setNoGravity(true);
            preview.setInvulnerable(true);
            // Explicit slots bypass spawn initialization; preview equipment never affects a real mob.
            JsonObject equipment = GuideJson.object(o, "equipment");
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (equipment.has(slot.getName())) preview.setItemSlot(slot, stack(equipment.get(slot.getName())).copy());
            }
            entities.put(key, preview);
        }
        preview.tickCount = mc.player == null ? 0 : mc.player.tickCount;
        float rotation = GuideJson.number(o, "rotation", 150);
        if (GuideJson.bool(o, "auto_rotate", false)) rotation += (System.nanoTime() / 1_000_000L % 12000) * 0.03F;
        if (GuideJson.bool(o, "follow_mouse", false)) rotation += (mouseX - x - w / 2F) * 1.0F;
        int size = Math.max(1, Math.round(GuideJson.number(o, "scale", Math.min(w / 1.2F, h / Math.max(1, preview.getBbHeight() + 0.3F)))));
        preview.setYRot(180); preview.yBodyRot = 180; preview.yHeadRot = 180;
        var dispatcher = mc.getEntityRenderDispatcher();
        Quaternionf savedCamera = new Quaternionf(dispatcher.cameraOrientation());
        screen.scissor(graphics, x, y, w, h);
        try {
            Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI).rotateY((float) Math.toRadians(rotation));
            InventoryScreen.renderEntityInInventory(graphics, x + w / 2, y + h - 4, size, pose, new Quaternionf(), preview);
        } finally {
            graphics.flush();
            dispatcher.overrideCameraOrientation(savedCamera);
            dispatcher.setRenderShadow(true);
            Lighting.setupFor3DItems();
            graphics.disableScissor();
        }
    }

    private void recipe(GuiGraphics graphics, JsonObject o, int x, int y, int w, int h,
            float mouseX, float mouseY) throws Exception {
        String key = o.toString();
        GuideRecipe recipe = recipes.get(key);
        if (recipe == null) { recipe = GuideRecipe.read(o); recipes.put(key, recipe); }
        int size = recipe.slotSize();
        screen.scissor(graphics, x, y, w, h);
        try {
            for (int row = 0; row < recipe.rows(); row++) for (int col = 0; col < recipe.columns(); col++) {
                int sx = x + col * (size + recipe.gap()), sy = y + row * (size + recipe.gap());
                graphics.fill(sx, sy, sx + size, sy + size, 0x66513C2B);
                graphics.renderOutline(sx, sy, size, size, 0xFFAC916A);
                int index = row * recipe.columns() + col;
                if (index < recipe.ingredients().size())
                    recipeItem(graphics, recipe.ingredients().get(index), sx + 1, sy + 1, size - 2, x, y, w, h, mouseX, mouseY);
            }
            int outputX = x + recipe.resultX(), outputY = y + recipe.resultY();
            if (GuideJson.bool(o, "show_arrow", true))
                graphics.drawString(mc.font, "\u2192", outputX - 19, outputY + (size - mc.font.lineHeight) / 2, 0x49352A, false);
            graphics.fill(outputX, outputY, outputX + size, outputY + size, 0x66513C2B);
            graphics.renderOutline(outputX, outputY, size, size, 0xFFAC916A);
            recipeItem(graphics, recipe.result(), outputX + 1, outputY + 1, size - 2, x, y, w, h, mouseX, mouseY);
        } finally { graphics.disableScissor(); }
    }

    private void recipeItem(GuiGraphics graphics, JsonElement value, int x, int y, int size,
            int clipX, int clipY, int clipW, int clipH, float mouseX, float mouseY) throws Exception {
        if (value == null || value.isJsonNull()) return;
        if (value.isJsonArray()) {
            var choices = value.getAsJsonArray();
            if (choices.isEmpty()) return;
            value = choices.get((int) ((System.nanoTime() / 1_000_000_000L) % choices.size()));
        }
        boolean inClip = contains(mouseX, mouseY, clipX, clipY, clipW, clipH);
        item(graphics, stack(value), x, y, size, inClip ? mouseX : Float.NEGATIVE_INFINITY,
                inClip ? mouseY : Float.NEGATIVE_INFINITY);
    }

    private static boolean contains(float mx, float my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }
}
