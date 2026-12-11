package dev.luminous.mod.gui;

import dev.luminous.mod.modules.impl.client.HUD;
import dev.luminous.mod.modules.impl.client.HudLayoutModule;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditorScreen extends Screen {
   private final List<WidgetBox> boxes = new ArrayList<>();
   private WidgetBox dragging = null;
   private double dragOffsetX = 0.0;
   private double dragOffsetY = 0.0;

   private int resetBtnX;
   private int resetBtnY;
   private final int resetBtnW = 76;
   private final int resetBtnH = 18;

   public HudEditorScreen() {
      super(Component.literal("HUD Editor"));
   }

   @Override
   protected void init() {
      super.init();
      this.boxes.clear();
      this.boxes.add(new WidgetBox("watermark", "WaterMark", 0.01F, 0.01F, 84, 16));
      this.boxes.add(new WidgetBox("coords", "Coords", 0.01F, 0.96F, 92, 16));
      this.boxes.add(new WidgetBox("array_list", "ArrayList", 1.0F, 0.02F, 90, 48));
      this.boxes.add(new WidgetBox("fps", "FPS", 1.0F, 0.98F, 56, 14));
      this.boxes.add(new WidgetBox("ping", "Ping", 1.0F, 0.94F, 56, 14));
      this.boxes.add(new WidgetBox("tps", "TPS", 1.0F, 0.90F, 64, 14));
      this.boxes.add(new WidgetBox("speed", "Speed", 1.0F, 0.86F, 72, 14));
      this.boxes.add(new WidgetBox("time", "Time", 1.0F, 0.82F, 64, 14));
      this.boxes.add(new WidgetBox("ip", "IP", 1.0F, 0.78F, 68, 14));
      this.boxes.add(new WidgetBox("brand", "ServerBrand", 1.0F, 0.74F, 82, 14));
      this.boxes.add(new WidgetBox("potions", "Potions", 1.0F, 0.70F, 72, 14));

      if (HudLayoutModule.INSTANCE != null) {
         for (WidgetBox b : this.boxes) {
            HudLayoutModule.INSTANCE.getOrCreate(b.id, b.label, b.defRelX, b.defRelY, b.w, b.h);
         }
      }
      this.resetBtnX = (this.width - this.resetBtnW) / 2;
      this.resetBtnY = 10;
   }

   private boolean isWidgetVisible(String id) {
      if (HUD.INSTANCE == null) {
         return true;
      }
      return switch (id) {
         case "watermark" -> HUD.INSTANCE.waterMark.getValue();
         case "coords" -> HUD.INSTANCE.coords.getValue();
         case "array_list" -> HUD.INSTANCE.arrayList.getValue();
         case "fps" -> HUD.INSTANCE.fps.getValue();
         case "ping" -> HUD.INSTANCE.ping.getValue();
         case "tps" -> HUD.INSTANCE.tps.getValue();
         case "speed" -> HUD.INSTANCE.speed.getValue();
         case "time" -> HUD.INSTANCE.time.getValue();
         case "ip" -> HUD.INSTANCE.ip.getValue();
         case "brand" -> HUD.INSTANCE.brand.getValue();
         case "potions" -> HUD.INSTANCE.potions.getValue();
         default -> true;
      };
   }

   @Override
   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      int sw = this.width;
      int sh = this.height;
      guiGraphics.fill(0, 0, sw, sh, 0x55000000);

      // 中心参考线
      int centerX = sw / 2;
      int centerY = sh / 2;
      guiGraphics.fill(centerX, 0, centerX + 1, sh, 0x33FFFFFF);
      guiGraphics.fill(0, centerY, sw, centerY + 1, 0x33FFFFFF);

      // Reset 按钮
      boolean hoverReset = mouseX >= this.resetBtnX && mouseX <= this.resetBtnX + this.resetBtnW
         && mouseY >= this.resetBtnY && mouseY <= this.resetBtnY + this.resetBtnH;
      guiGraphics.fill(this.resetBtnX, this.resetBtnY, this.resetBtnX + this.resetBtnW, this.resetBtnY + this.resetBtnH, hoverReset ? 0xCC3355AA : 0xAA1E1E28);
      drawBorder(guiGraphics, this.resetBtnX, this.resetBtnY, this.resetBtnW, this.resetBtnH, 0xFFFFFFFF);
      guiGraphics.drawCenteredString(this.font, "Reset HUD", this.resetBtnX + this.resetBtnW / 2, this.resetBtnY + 5, 0xFFFFFFFF);

      if (HudLayoutModule.INSTANCE == null) {
         return;
      }

      boolean anyVisible = false;
      for (WidgetBox b : this.boxes) {
         if (!this.isWidgetVisible(b.id)) {
            continue;
         }
         anyVisible = true;
         int x = HudLayoutModule.INSTANCE.getScreenX(b.id, b.defRelX, b.defRelY, sw, sh, b.w, b.h);
         int y = HudLayoutModule.INSTANCE.getScreenY(b.id, b.defRelX, b.defRelY, sw, sh, b.w, b.h);
         boolean hovered = mouseX >= x && mouseX <= x + b.w && mouseY >= y && mouseY <= y + b.h;
         boolean active = this.dragging == b;

         int bg = active ? 0xAA2D6CDF : (hovered ? 0x99354566 : 0x8814161E);
         int border = active ? 0xFF66B2FF : (hovered ? 0xFFFFFFFF : 0xAA88AAFF);

         guiGraphics.fill(x, y, x + b.w, y + b.h, bg);
         drawBorder(guiGraphics, x, y, b.w, b.h, border);
         guiGraphics.drawCenteredString(this.font, b.label, x + b.w / 2, y + (b.h - 8) / 2, 0xFFFFFFFF);
      }

      if (!anyVisible) {
         guiGraphics.drawCenteredString(this.font, "No HUD elements enabled", centerX, centerY - 4, 0xFFAAAAAA);
      }
   }

   private static void drawBorder(GuiGraphics g, int x, int y, int w, int h, int color) {
      g.fill(x, y, x + w, y + 1, color);
      g.fill(x, y + h - 1, x + w, y + h, color);
      g.fill(x, y, x + 1, y + h, color);
      g.fill(x + w - 1, y, x + w, y + h, color);
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
      double mouseX = event.x();
      double mouseY = event.y();
      int button = event.button();

      if (button == 0) {
         if (mouseX >= this.resetBtnX && mouseX <= this.resetBtnX + this.resetBtnW
            && mouseY >= this.resetBtnY && mouseY <= this.resetBtnY + this.resetBtnH) {
            if (HudLayoutModule.INSTANCE != null) {
               HudLayoutModule.INSTANCE.resetAll();
            }
            return true;
         }

         if (HudLayoutModule.INSTANCE != null) {
            int sw = this.width;
            int sh = this.height;
            for (int i = this.boxes.size() - 1; i >= 0; i--) {
               WidgetBox b = this.boxes.get(i);
               if (!this.isWidgetVisible(b.id)) {
                  continue;
               }
               int x = HudLayoutModule.INSTANCE.getScreenX(b.id, b.defRelX, b.defRelY, sw, sh, b.w, b.h);
               int y = HudLayoutModule.INSTANCE.getScreenY(b.id, b.defRelX, b.defRelY, sw, sh, b.w, b.h);
               if (mouseX >= x && mouseX <= x + b.w && mouseY >= y && mouseY <= y + b.h) {
                  this.dragging = b;
                  this.dragOffsetX = mouseX - x;
                  this.dragOffsetY = mouseY - y;
                  return true;
               }
            }
         }
      }
      return super.mouseClicked(event, doubled);
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
      if (event.button() == 0 && this.dragging != null && HudLayoutModule.INSTANCE != null) {
         double newX = event.x() - this.dragOffsetX;
         double newY = event.y() - this.dragOffsetY;

         // 轻微吸附屏幕中心与左右边缘
         int sw = this.width;
         int sh = this.height;
         double boxCenterX = newX + this.dragging.w / 2.0;
         if (Math.abs(boxCenterX - sw / 2.0) < 4.0) {
            newX = sw / 2.0 - this.dragging.w / 2.0;
         } else if (newX < 4.0) {
            newX = 0.0;
         } else if (Math.abs((newX + this.dragging.w) - sw) < 4.0) {
            newX = sw - this.dragging.w;
         }

         if (newY < 4.0) {
            newY = 0.0;
         } else if (Math.abs((newY + this.dragging.h) - sh) < 4.0) {
            newY = sh - this.dragging.h;
         }

         HudLayoutModule.INSTANCE.updateDrag(this.dragging.id, newX, newY, sw, sh, this.dragging.w, this.dragging.h);
         return true;
      }
      return super.mouseDragged(event, dragX, dragY);
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent event) {
      if (event.button() == 0 && this.dragging != null) {
         this.dragging = null;
         if (HudLayoutModule.INSTANCE != null) {
            HudLayoutModule.INSTANCE.save();
         }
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

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   private static class WidgetBox {
      final String id;
      final String label;
      final float defRelX;
      final float defRelY;
      final int w;
      final int h;

      WidgetBox(String id, String label, float defRelX, float defRelY, int w, int h) {
         this.id = id;
         this.label = label;
         this.defRelX = defRelX;
         this.defRelY = defRelY;
         this.w = w;
         this.h = h;
      }
   }
}
