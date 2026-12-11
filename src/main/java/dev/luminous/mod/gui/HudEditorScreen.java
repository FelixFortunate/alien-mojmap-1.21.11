package dev.luminous.mod.gui;

import dev.luminous.mod.modules.impl.client.HudLayoutModule;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditorScreen extends Screen {
    private record WidgetSpec(String id, String label, float defaultRelX, float defaultRelY, int minWidth, int height) {}

    private static final List<WidgetSpec> WIDGETS = List.of(
        new WidgetSpec("watermark", "WaterMark", 0.01F, 0.02F, 72, 16),
        new WidgetSpec("coords", "Coords", 0.01F, 0.92F, 64, 16),
        new WidgetSpec("array_list", "ArrayList", 0.84F, 0.02F, 88, 44),
        new WidgetSpec("fps", "FPS", 0.88F, 0.56F, 52, 16),
        new WidgetSpec("ping", "Ping", 0.88F, 0.61F, 52, 16),
        new WidgetSpec("tps", "TPS", 0.88F, 0.66F, 52, 16),
        new WidgetSpec("speed", "Speed", 0.88F, 0.71F, 58, 16),
        new WidgetSpec("time", "Time", 0.88F, 0.76F, 52, 16),
        new WidgetSpec("ip", "IP", 0.88F, 0.81F, 52, 16),
        new WidgetSpec("brand", "ServerBrand", 0.84F, 0.86F, 78, 16),
        new WidgetSpec("potions", "Potions", 0.86F, 0.91F, 66, 28)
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
            int w = Math.max(spec.minWidth(), this.font.width(spec.label()) + 12);
            int h = spec.height();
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
            graphics.drawString(this.font, spec.label(), x + 5, y + 4, 0xFFFFFFFF, true);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() == 0 && HudLayoutModule.INSTANCE != null) {
            HudLayoutModule layout = HudLayoutModule.INSTANCE;
            double mx = event.x();
            double my = event.y();
            for (int i = WIDGETS.size() - 1; i >= 0; i--) {
                WidgetSpec spec = WIDGETS.get(i);
                int w = Math.max(spec.minWidth(), this.font.width(spec.label()) + 12);
                int h = spec.height();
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
