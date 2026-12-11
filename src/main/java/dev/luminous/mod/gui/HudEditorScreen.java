package dev.luminous.mod.gui;

import dev.luminous.mod.modules.impl.client.HudLayoutModule;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditorScreen extends Screen {
    public record HudBox(String id, String label, int defaultX, int defaultY, int width, int height) {}

    private static final List<HudBox> BOXES = List.of(
        new HudBox("hud_info", "Info List", 4, 4, 140, 88),
        new HudBox("hud_armor", "Armor", 4, 100, 120, 24),
        new HudBox("hud_coords", "Coords", 4, 132, 150, 18),
        new HudBox("hud_watermark", "Watermark", 4, 158, 120, 18)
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

        for (HudBox box : BOXES) {
            HudLayoutModule.Pos pos = layout != null
                ? layout.getPos(box.id(), box.defaultX(), box.defaultY())
                : new HudLayoutModule.Pos(box.defaultX(), box.defaultY());

            boolean active = box.id().equals(this.draggingId);
            int bg = active ? 0x993B82F6 : 0x66111827;
            int border = active ? 0xFFFFFFFF : 0xAA60A5FA;

            int x1 = pos.x();
            int y1 = pos.y();
            int x2 = x1 + box.width();
            int y2 = y1 + box.height();

            graphics.fill(x1, y1, x2, y2, bg);
            graphics.fill(x1, y1, x2, y1 + 1, border);
            graphics.fill(x1, y2 - 1, x2, y2, border);
            graphics.fill(x1, y1, x1 + 1, y2, border);
            graphics.fill(x2 - 1, y1, x2, y2, border);
            graphics.drawString(this.font, box.label(), x1 + 4, y1 + 4, 0xFFFFFFFF, true);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() == 0) {
            double mouseX = event.x();
            double mouseY = event.y();
            HudLayoutModule layout = HudLayoutModule.INSTANCE;
            for (int i = BOXES.size() - 1; i >= 0; i--) {
                HudBox box = BOXES.get(i);
                HudLayoutModule.Pos pos = layout != null
                    ? layout.getPos(box.id(), box.defaultX(), box.defaultY())
                    : new HudLayoutModule.Pos(box.defaultX(), box.defaultY());
                if (mouseX >= pos.x() && mouseX <= pos.x() + box.width()
                    && mouseY >= pos.y() && mouseY <= pos.y() + box.height()) {
                    this.draggingId = box.id();
                    this.dragOffsetX = (int) mouseX - pos.x();
                    this.dragOffsetY = (int) mouseY - pos.y();
                    if (layout != null) {
                        layout.beginDrag(box.id());
                    }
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
            HudLayoutModule.INSTANCE.updateDrag(this.draggingId, targetX, targetY);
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
}
