package dev.luminous.mod.gui;

import dev.luminous.mod.modules.impl.client.HUD;
import dev.luminous.mod.modules.impl.client.HudLayoutModule;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditorScreen extends Screen {
    private record WidgetSpec(String id, float defaultRelX, float defaultRelY) {}

    private static final List<WidgetSpec> WIDGETS = List.of(
        new WidgetSpec("watermark", 0.01F, 0.02F),
        new WidgetSpec("coords", 0.01F, 0.92F),
        new WidgetSpec("info_list", 0.80F, 0.02F),
        new WidgetSpec("array_list", 0.80F, 0.65F)
    );

    private String draggingId = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public HudEditorScreen() {
        super(Component.literal("HUD Editor"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x55000000);
        HudLayoutModule layout = HudLayoutModule.INSTANCE;
        if (layout == null) {
            super.render(graphics, mouseX, mouseY, partialTick);
            return;
        }

        if (draggingId != null) {
            int cx = this.width / 2;
            graphics.fill(cx, 0, cx + 1, this.height, 0x66FFFFFF);
        }

        for (WidgetSpec spec : WIDGETS) {
            String preview = getPreviewText(spec.id());
            int w = getWidgetWidth(spec.id(), preview);
            int h = getWidgetHeight(spec.id());

            int x = layout.getScreenX(spec.id(), this.width, spec.defaultRelX(), w);
            int y = layout.getScreenY(spec.id(), this.height, spec.defaultRelY(), h);

            boolean active = spec.id().equals(this.draggingId);
            boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
            int bg = active ? 0x883B82F6 : (hovered ? 0x771E293B : 0x550F172A);
            int border = active ? 0xFFFFFFFF : (hovered ? 0xFF60A5FA : 0x8864748B);

            graphics.fill(x, y, x + w, y + h, bg);
            graphics.fill(x, y, x + w, y + 1, border);
            graphics.fill(x, y + h - 1, x + w, y + h, border);
            graphics.fill(x, y, x + 1, y + h, border);
            graphics.fill(x + w - 1, y, x + w, y + h, border);

            if ("info_list".equals(spec.id())) {
                graphics.drawString(this.font, "FPS 144", x + 5, y + 4, 0xFFFFFFFF, true);
                graphics.drawString(this.font, "Ping 42ms", x + 5, y + 15, 0xFFCBD5E1, true);
                graphics.drawString(this.font, "TPS 20.0", x + 5, y + 26, 0xFF94A3B8, true);
            } else if ("array_list".equals(spec.id())) {
                graphics.drawString(this.font, "Aura [Target]", x + 5, y + 4, 0xFFFFFFFF, true);
                graphics.drawString(this.font, "Criticals", x + 5, y + 15, 0xFFCBD5E1, true);
                graphics.drawString(this.font, "SpearAura", x + 5, y + 26, 0xFF94A3B8, true);
            } else {
                graphics.drawString(this.font, preview, x + 5, y + 4, 0xFFFFFFFF, true);
            }
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private int getWidgetWidth(String id, String preview) {
        if ("info_list".equals(id) || "array_list".equals(id)) {
            return 120;
        }
        return Math.max(64, this.font.width(preview) + 10);
    }

    private int getWidgetHeight(String id) {
        if ("info_list".equals(id) || "array_list".equals(id)) {
            return 42;
        }
        return this.font.lineHeight + 8;
    }

    private String getPreviewText(String id) {
        if ("watermark".equals(id)) {
            if (HUD.INSTANCE != null) {
                return HUD.INSTANCE.waterMarkString.getValue()
                    .replaceAll("%version%", "1.21.11+build")
                    .replaceAll("%hackname%", "Alien");
            }
            return "Alien 1.21.11+build";
        }
        if ("coords".equals(id) && minecraft != null && minecraft.player != null) {
            int px = (int) Math.floor(minecraft.player.getX());
            int py = (int) Math.floor(minecraft.player.getY());
            int pz = (int) Math.floor(minecraft.player.getZ());
            return "XYZ " + px + ", " + py + ", " + pz;
        }
        return "XYZ 0, 64, 0";
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() == 0 && HudLayoutModule.INSTANCE != null) {
            HudLayoutModule layout = HudLayoutModule.INSTANCE;
            double mx = event.x();
            double my = event.y();
            for (int i = WIDGETS.size() - 1; i >= 0; i--) {
                WidgetSpec spec = WIDGETS.get(i);
                String preview = getPreviewText(spec.id());
                int w = getWidgetWidth(spec.id(), preview);
                int h = getWidgetHeight(spec.id());
                int x = layout.getScreenX(spec.id(), this.width, spec.defaultRelX(), w);
                int y = layout.getScreenY(spec.id(), this.height, spec.defaultRelY(), h);
                if (mx >= x && mx <= x + w && my >= y && my <= y + h) {
                    this.draggingId = spec.id();
                    this.dragOffsetX = (int) mx - x;
                    this.dragOffsetY = (int) my - y;
                    layout.beginDrag(spec.id());
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.draggingId != null && event.button() == 0 && HudLayoutModule.INSTANCE != null) {
            int targetX = (int) event.x() - this.dragOffsetX;
            int targetY = (int) event.y() - this.dragOffsetY;
            HudLayoutModule.INSTANCE.updateDrag(this.draggingId, targetX, targetY, this.width, this.height);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.draggingId != null && event.button() == 0) {
            if (HudLayoutModule.INSTANCE != null) {
                HudLayoutModule.INSTANCE.endDrag(this.draggingId);
            }
            this.draggingId = null;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        if (HudLayoutModule.INSTANCE != null) {
            HudLayoutModule.INSTANCE.save();
        }
        super.onClose();
    }
}
