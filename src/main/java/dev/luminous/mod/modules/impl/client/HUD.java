package dev.luminous.mod.modules.impl.client;

import dev.luminous.Alien;
import dev.luminous.api.events.eventbus.EventListener;
import dev.luminous.api.events.impl.ClientTickEvent;
import dev.luminous.api.events.impl.InitEvent;
import dev.luminous.api.utils.Wrapper;
import dev.luminous.api.utils.math.Animation;
import dev.luminous.api.utils.math.Easing;
import dev.luminous.api.utils.render.ColorUtil;
import dev.luminous.api.utils.render.Render2DUtil;
import dev.luminous.api.utils.render.TextUtil;
import dev.luminous.asm.accessors.ISimpleRegistry;
import dev.luminous.core.impl.FontManager;
import dev.luminous.mod.modules.Module;
import dev.luminous.mod.modules.settings.impl.BooleanSetting;
import dev.luminous.mod.modules.settings.impl.ColorSetting;
import dev.luminous.mod.modules.settings.impl.EnumSetting;
import dev.luminous.mod.modules.settings.impl.SliderSetting;
import dev.luminous.mod.modules.settings.impl.StringSetting;
import java.awt.Color;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.Level;

public class HUD extends Module {
   public static HUD INSTANCE;
   public final EnumSetting<HUD.Page> page = this.add(new EnumSetting<>("Page", HUD.Page.General));
   public final BooleanSetting renderingUp = this.add(new BooleanSetting("RenderingUp", false, () -> this.page.is(HUD.Page.General)));
   public final BooleanSetting font = this.add(new BooleanSetting("Font", true, () -> this.page.is(HUD.Page.General)));
   public final BooleanSetting shadow = this.add(new BooleanSetting("Shadow", true, () -> this.page.is(HUD.Page.General)));
   public final BooleanSetting lowerCase = this.add(new BooleanSetting("LowerCase", false, () -> this.page.is(HUD.Page.General)));
   public final BooleanSetting sort = this.add(new BooleanSetting("Sort", false, () -> this.page.is(HUD.Page.General)));
   public final SliderSetting xOffset = this.add(new SliderSetting("XOffset", 0.0, 0.0, 50.0, 0.1, () -> this.page.is(HUD.Page.General)));
   public final SliderSetting yOffset = this.add(new SliderSetting("YOffset", 0.0, 0.0, 50.0, 0.1, () -> this.page.is(HUD.Page.General)));
   public final SliderSetting textOffset = this.add(new SliderSetting("TextOffset", 0.0, -10.0, 10.0, 0.1, () -> this.page.is(HUD.Page.General)));
   public final SliderSetting interval = this.add(new SliderSetting("Interval", 0.0, 0.0, 15.0, 0.1, () -> this.page.is(HUD.Page.General)));
   public final SliderSetting enableLength = this.add(new SliderSetting("EnableLength", 200, 0, 1000, () -> this.page.is(HUD.Page.General)));
   public final SliderSetting disableLength = this.add(new SliderSetting("DisableLength", 200, 0, 1000, () -> this.page.is(HUD.Page.General)));
   public final SliderSetting fadeLength = this.add(new SliderSetting("FadeLength", 200, 0, 1000, () -> this.page.is(HUD.Page.General)));
   public final EnumSetting<Easing> easing = this.add(new EnumSetting<>("Easing", Easing.CircInOut, () -> this.page.is(HUD.Page.General)));
   public final BooleanSetting arrayList = this.add(new BooleanSetting("ArrayList", true, () -> this.page.is(HUD.Page.Element)).setParent());
   public final BooleanSetting listSort = this.add(new BooleanSetting("ListSort", true, () -> this.page.is(HUD.Page.Element) && this.arrayList.isOpen()));
   public final BooleanSetting armor = this.add(new BooleanSetting("Armor", true, () -> this.page.is(HUD.Page.Element)).setParent());
   public final SliderSetting armorOffset = this.add(
      new SliderSetting("ArmorOffset", 1.0, 0.0, 100.0, -1.0, () -> this.page.is(HUD.Page.Element) && this.armor.isOpen())
   );
   public final BooleanSetting durability = this.add(new BooleanSetting("Durability", true, () -> this.page.is(HUD.Page.Element) && this.armor.isOpen()));
   public final BooleanSetting waterMark = this.add(new BooleanSetting("WaterMark", true, () -> this.page.is(HUD.Page.Element)).setParent());
   public final ColorSetting pulse = this.add(
      new ColorSetting("Pulse", new Color(79, 0, 0), () -> this.page.is(HUD.Page.Element) && this.waterMark.isOpen()).injectBoolean(true)
   );
   public final StringSetting waterMarkString = this.add(
      new StringSetting("Title", "%hackname% %version%", () -> this.page.is(HUD.Page.Element) && this.waterMark.isOpen())
   );
   public final SliderSetting waterMarkOffset = this.add(
      new SliderSetting("Offset", 1.0, 0.0, 100.0, -1.0, () -> this.page.is(HUD.Page.Element) && this.waterMark.isOpen())
   );
   public final BooleanSetting fps = this.add(new BooleanSetting("FPS", true, () -> this.page.is(HUD.Page.Element)));
   public final BooleanSetting ping = this.add(new BooleanSetting("Ping", true, () -> this.page.is(HUD.Page.Element)));
   public final BooleanSetting tps = this.add(new BooleanSetting("TPS", true, () -> this.page.is(HUD.Page.Element)));
   public final BooleanSetting ip = this.add(new BooleanSetting("IP", false, () -> this.page.is(HUD.Page.Element)));
   public final BooleanSetting time = this.add(new BooleanSetting("Time", false, () -> this.page.is(HUD.Page.Element)));
   public final BooleanSetting speed = this.add(new BooleanSetting("Speed", true, () -> this.page.is(HUD.Page.Element)));
   public final BooleanSetting brand = this.add(new BooleanSetting("Brand", false, () -> this.page.is(HUD.Page.Element)));
   public final BooleanSetting potions = this.add(new BooleanSetting("Potions", true, () -> this.page.is(HUD.Page.Element)));
   public final BooleanSetting coords = this.add(new BooleanSetting("Coords", true, () -> this.page.is(HUD.Page.Element)));
   public final BooleanSetting colorSync = this.add(new BooleanSetting("ColorSync", true, () -> this.page.is(HUD.Page.Color)));
   public final ColorSetting color = this.add(new ColorSetting("Color", new Color(208, 0, 0), () -> this.page.is(HUD.Page.Color)));
   private final EnumSetting<HUD.ColorMode> colorMode = this.add(new EnumSetting<>("ColorMode", HUD.ColorMode.Pulse, () -> this.page.is(HUD.Page.Color)));
   private final SliderSetting rainbowSpeed = this.add(
      new SliderSetting("RainbowSpeed", 4.0, 1.0, 10.0, 0.1, () -> this.page.is(HUD.Page.Color) && this.colorMode.getValue() == HUD.ColorMode.Rainbow)
   );
   private final SliderSetting saturation = this.add(
      new SliderSetting("Saturation", 130.0, 1.0, 255.0, () -> this.page.is(HUD.Page.Color) && this.colorMode.getValue() == HUD.ColorMode.Rainbow)
   );
   private final SliderSetting rainbowDelay = this.add(
      new SliderSetting("Delay", 350, 0, 1000, () -> this.page.is(HUD.Page.Color) && this.colorMode.getValue() == HUD.ColorMode.Rainbow)
   );
   private final ColorSetting endColor = this.add(
      new ColorSetting("SecondColor", new Color(255, 0, 0, 255), () -> this.page.is(HUD.Page.Color) && this.colorMode.getValue() == HUD.ColorMode.Pulse)
         .injectBoolean(true)
   );
   private final SliderSetting pulseSpeed = this.add(
      new SliderSetting("PulseSpeed", 1.0, 0.0, 5.0, 0.1, () -> this.page.is(HUD.Page.Color))
   );
   private final SliderSetting pulseCounter = this.add(
      new SliderSetting("Counter", 10, 1, 50, () -> this.page.is(HUD.Page.Color))
   );
   public final BooleanSetting blur = this.add(new BooleanSetting("Blur", false, () -> this.page.is(HUD.Page.Color)).setParent());
   public final SliderSetting radius = this.add(new SliderSetting("Radius", 10.0, 0.0, 100.0, () -> this.page.is(HUD.Page.Color) && this.blur.isOpen()));
   private final BooleanSetting backGround = this.add(new BooleanSetting("BackGround", false, () -> this.page.is(HUD.Page.Color)).setParent());
   public final SliderSetting width = this.add(
      new SliderSetting("Width", 0.0, 0.0, 15.0, () -> this.page.is(HUD.Page.Color) && this.backGround.isOpen())
   );
   private final ColorSetting bgColor = this.add(
      new ColorSetting("BGColor", new Color(0, 0, 0, 100), () -> this.page.is(HUD.Page.Color) && this.backGround.isOpen())
   );
   private final ColorSetting rect = this.add(new ColorSetting("Rect", new Color(208, 0, 0), () -> this.page.is(HUD.Page.Color)).injectBoolean(false));
   private final ColorSetting glow = this.add(new ColorSetting("Glow", new Color(208, 0, 0), () -> this.page.is(HUD.Page.Color)).injectBoolean(false));
   private final DecimalFormat decimal = new DecimalFormat("0.0");
   private final ArrayList<HUD.Info> infoList = new ArrayList<>();
   private final ArrayList<HUD.Info> moduleList = new ArrayList<>();

   public HUD() {
      super("HUD", Module.Category.Client);
      this.setChinese("界面");
      INSTANCE = this;
      Alien.EVENT_BUS.subscribe(new HUD.InitHandler());

      for (Holder<MobEffect> potionEffect : ((ISimpleRegistry<MobEffect>) BuiltInRegistries.MOB_EFFECT).getValueToEntry().values()) {
         MobEffect effect = potionEffect.value();
         this.infoList.add(new HUD.Info("potions", 1.0F, 0.70F, () -> {
            if (mc.player == null) {
               return "";
            }
            MobEffectInstance potion = mc.player.getEffect(potionEffect);
            if (potion == null) {
               return "";
            }
            String name = effect.getDisplayName().getString() + " " + (potion.getAmplifier() + 1);
            String duration = getDuration(potion);
            return name + " §f" + duration;
         }, () -> mc.player != null && mc.player.hasEffect(potionEffect) && this.potions.getValue()));
      }

      this.infoList.add(new HUD.Info("brand", 1.0F, 0.74F, () -> {
         String s = mc.getConnection() != null && mc.getConnection().serverBrand() != null
            ? mc.getConnection().serverBrand().replaceAll("\\(.*?\\)", "")
            : "Vanilla";
         return "ServerBrand §f" + s;
      }, this.brand::getValue));

      this.infoList.add(new HUD.Info("ip", 1.0F, 0.78F, () -> {
         String s = mc.isLocalServer() ? "SinglePlayer" : (mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "Unknown");
         return "Server §f" + s;
      }, this.ip::getValue));

      this.infoList.add(new HUD.Info("tps", 1.0F, 0.90F, () -> {
         return "TPS §f" + Alien.SERVER.getTPS() + " [" + Alien.SERVER.getCurrentTPS() + "]";
      }, this.tps::getValue));

      this.infoList.add(new HUD.Info("speed", 1.0F, 0.86F, () -> {
         double x = mc.player == null ? 0.0 : mc.player.getX() - mc.player.xo;
         double z = mc.player == null ? 0.0 : mc.player.getZ() - mc.player.zo;
         double dist = Math.sqrt(x * x + z * z) / 1000.0;
         double div = 1.388888888888889E-5;
         float timer = Alien.TIMER.get();
         double kmh = dist / div * timer;
         return String.format(Locale.ENGLISH, "Speed §f%skm/h", this.decimal.format(kmh));
      }, this.speed::getValue));

      this.infoList.add(new HUD.Info("time", 1.0F, 0.82F, () -> {
         return "Time §f" + new SimpleDateFormat("h:mm a", Locale.ENGLISH).format(new Date());
      }, this.time::getValue));

      this.infoList.add(new HUD.Info("ping", 1.0F, 0.94F, () -> {
         String p = "Unknown";
         if (mc.getConnection() != null && mc.player != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) {
               p = info.getLatency() + "ms";
            }
         }
         return "Ping §f" + p;
      }, this.ping::getValue));

      this.infoList.add(new HUD.Info("fps", 1.0F, 0.98F, () -> {
         return "FPS §f" + Alien.FPS.getFps();
      }, this.fps::getValue));
   }

   public static String getDuration(MobEffectInstance potion) {
      if (potion.isInfiniteDuration()) {
         return "∞";
      }
      int i = potion.getDuration();
      int j = i / 20;
      int k = j / 60;
      j %= 60;
      return String.format("%d:%02d", k, j);
   }

   @Override
   public void onRender2D(GuiGraphics guiGraphics, float partialTick) {
      int sw = mc.getWindow().getGuiScaledWidth();
      int sh = mc.getWindow().getGuiScaledHeight();

      if (this.waterMark.getValue()) {
         String s = this.waterMarkString.getValue().replaceAll("%version%", "1.21.11+build").replaceAll("%hackname%", "Alien");
         int wmW = Math.max(20, this.getWidth(s));
         int wmH = Math.max(10, this.getHeight());
         double wmX = 2.0;
         double wmY = this.waterMarkOffset.getValueFloat();
         if (HudLayoutModule.INSTANCE != null) {
            wmX = HudLayoutModule.INSTANCE.getScreenX("watermark", 0.01F, 0.01F, sw, sh, wmW, wmH);
            wmY = HudLayoutModule.INSTANCE.getScreenY("watermark", 0.01F, 0.01F, sw, sh, wmW, wmH);
         }
         if (this.pulse.booleanValue && this.colorMode.is(HUD.ColorMode.Pulse)) {
            TextUtil.drawStringPulse(
               guiGraphics, s, wmX, wmY, this.color.getValue(), this.pulse.getValue(), this.pulseSpeed.getValue(), this.pulseCounter.getValueInt(), this.font.getValue(), this.shadow.getValue()
            );
         } else {
            TextUtil.drawString(guiGraphics, s, wmX, wmY, this.getColor(0.0), this.font.getValue(), this.shadow.getValue());
         }
      }

      if (this.coords.getValue() && mc.player != null) {
         String coordsText = this.getCoords();
         int cW = Math.max(20, this.getWidth(coordsText));
         int cH = Math.max(10, this.getHeight());
         int cx = 2;
         int cy = sh - this.getHeight() - (mc.screen instanceof ChatScreen ? 15 : 0);
         if (HudLayoutModule.INSTANCE != null) {
            cx = HudLayoutModule.INSTANCE.getScreenX("coords", 0.01F, 0.96F, sw, sh, cW, cH);
            cy = HudLayoutModule.INSTANCE.getScreenY("coords", 0.01F, 0.96F, sw, sh, cW, cH);
         }
         TextUtil.drawString(guiGraphics, coordsText, cx, cy, this.getColor(0.0), this.font.getValue(), this.shadow.getValue());
      }

      HUD.Info.onRender(guiGraphics, this.infoList, this.renderingUp.getValue(), sw, sh);

      if (this.arrayList.getValue()) {
         int arrW = 90;
         int arrH = 48;
         int defArrX = Math.max(0, sw - arrW);
         int defArrY = 0;
         int arrX = defArrX;
         int arrY = defArrY;
         if (HudLayoutModule.INSTANCE != null) {
            arrX = HudLayoutModule.INSTANCE.getScreenX("array_list", 1.0F, 0.02F, sw, sh, arrW, arrH);
            arrY = HudLayoutModule.INSTANCE.getScreenY("array_list", 1.0F, 0.02F, sw, sh, arrW, arrH);
         }
         int dx = arrX - defArrX;
         int dy = arrY - defArrY;
         guiGraphics.pose().pushMatrix();
         guiGraphics.pose().translate((float) dx, (float) dy);
         HUD.Info.onRender(guiGraphics, this.moduleList, !this.renderingUp.getValue(), sw, sh);
         guiGraphics.pose().popMatrix();
      }
   }

   @EventListener(priority = -999)
   public void onUpdate(ClientTickEvent event) {
      if (!nullCheck()) {
         if (event.isPost()) {
            HUD.Info.onUpdate(this.infoList, this.sort.getValue());
            if (this.arrayList.getValue()) {
               HUD.Info.onUpdate(this.moduleList, this.listSort.getValue());
            }
         }
      }
   }

   private String getCoords() {
      boolean inNether = mc.level != null && mc.level.dimension() == Level.NETHER;
      int posX = mc.player.getBlockX();
      int posY = mc.player.getBlockY();
      int posZ = mc.player.getBlockZ();
      float factor = !inNether ? 0.125F : 8.0F;
      int anotherWorldX = (int) (mc.player.getX() * factor);
      int anotherWorldZ = (int) (mc.player.getZ() * factor);
      String coordsString = posX + ", " + posY + ", " + posZ + " §7[§f" + anotherWorldX + ", " + anotherWorldZ + "§7]§f";
      return "XYZ §f" + coordsString;
   }

   private int getWidth(String s) {
      return this.font.getValue() ? (int) FontManager.ui.getWidth(s) : mc.font.width(s);
   }

   private int getHeight() {
      return this.font.getValue() ? (int) FontManager.ui.getFontHeight() : 9;
   }

   private void drawCoord(GuiGraphics guiGraphics, String s, int offset) {
      TextUtil.drawString(
         guiGraphics, s, 2.0, mc.getWindow().getGuiScaledHeight() - this.getHeight() - offset, this.getColor(0.0), this.font.getValue(), this.shadow.getValue()
      );
   }

   public int getColor(double counter) {
      if (this.colorMode.getValue() != HUD.ColorMode.Custom) {
         return this.rainbow(counter).getRGB();
      }
      return this.color.getValue().getRGB();
   }

   private Color rainbow(double delay) {
      if (this.colorMode.getValue() == HUD.ColorMode.Pulse) {
         return this.endColor.booleanValue
            ? ColorUtil.pulseColor(this.color.getValue(), this.endColor.getValue(), delay, this.pulseCounter.getValueInt(), this.pulseSpeed.getValue())
            : ColorUtil.pulseColor(this.color.getValue(), delay, this.pulseCounter.getValueInt(), this.pulseSpeed.getValue());
      } else if (this.colorMode.getValue() == HUD.ColorMode.Rainbow) {
         double rainbowState = Math.ceil((System.currentTimeMillis() * this.rainbowSpeed.getValue() + delay * this.rainbowDelay.getValue()) / 20.0);
         return Color.getHSBColor((float) (rainbowState % 360.0 / 360.0), this.saturation.getValueFloat() / 255.0F, 1.0F);
      } else {
         return this.color.getValue();
      }
   }

   private int getFontHeight() {
      return this.font.getValue() ? (int) FontManager.ui.getFontHeight() : 9;
   }

   public static enum ColorMode {
      Custom,
      Pulse,
      Rainbow;
   }

   public class Info {
      public final Callable<String> info;
      public final String layoutId;
      public final float defRelX;
      public final float defRelY;
      public String string;
      public final BooleanSupplier drawn;
      public double currentX = 0.0;
      public boolean isOn;
      public final Animation animation = new Animation();
      public final Animation fadeAnimation = new Animation();
      public double fontHeight;
      public double currentY = 0.0;
      public int windowWidth;
      public boolean fromUp;
      public double counter;

      public Info(Callable<String> info, BooleanSupplier drawn) {
         this(null, 1.0F, 0.5F, info, drawn);
      }

      public Info(String layoutId, float defRelX, float defRelY, Callable<String> info, BooleanSupplier drawn) {
         this.layoutId = layoutId;
         this.defRelX = defRelX;
         this.defRelY = defRelY;
         this.info = info;
         this.drawn = drawn;
         try {
            this.string = this.info.call();
         } catch (Exception ignored) {
         }
      }

      public static void onRender(GuiGraphics context, List<HUD.Info> list, boolean fromUp, int sw, int sh) {
         double y = fromUp ? HUD.INSTANCE.yOffset.getValue() : Wrapper.mc.getWindow().getGuiScaledHeight() - HUD.INSTANCE.yOffset.getValue();
         int fontHeight = HUD.INSTANCE.getFontHeight();
         double interval = HUD.INSTANCE.interval.getValue();
         Map<String, Integer> layoutRows = new HashMap<>();

         for (HUD.Info info : list) {
            if (info.isOn || info.fadeAnimation.get(0.0, HUD.INSTANCE.fadeLength.getValueInt(), HUD.INSTANCE.easing.getValue()) > 0.01) {
               if (info.layoutId != null && HudLayoutModule.INSTANCE != null && info.string != null && !info.string.isEmpty()) {
                  int itemW = Math.max(20, HUD.INSTANCE.getWidth(info.string));
                  int itemH = Math.max(10, fontHeight);
                  int lx = HudLayoutModule.INSTANCE.getScreenX(info.layoutId, info.defRelX, info.defRelY, sw, sh, itemW, itemH);
                  int ly = HudLayoutModule.INSTANCE.getScreenY(info.layoutId, info.defRelX, info.defRelY, sw, sh, itemW, itemH);
                  int row = layoutRows.getOrDefault(info.layoutId, 0);
                  layoutRows.put(info.layoutId, row + 1);
                  ly = Math.min(Math.max(0, ly + (int) Math.round(row * (fontHeight + interval))), Math.max(0, sh - itemH));
                  info.currentY = ly;
                  info.windowWidth = lx + itemW + HUD.INSTANCE.xOffset.getValueInt();
                  info.fontHeight = fontHeight;
                  info.fromUp = true;
                  info.counter = 1.0;
                  info.draw(context);
                  continue;
               }

               info.fontHeight = fontHeight;
               info.fromUp = fromUp;
               info.currentY = y;
               info.windowWidth = sw;
               if (fromUp) {
                  y += (fontHeight + interval) * info.fadeAnimation.get(info.isOn ? 1.0 : 0.0, HUD.INSTANCE.fadeLength.getValueInt(), HUD.INSTANCE.easing.getValue());
               } else {
                  y -= (fontHeight + interval) * info.fadeAnimation.get(info.isOn ? 1.0 : 0.0, HUD.INSTANCE.fadeLength.getValueInt(), HUD.INSTANCE.easing.getValue());
               }
               info.counter = y / Math.max(1.0, fontHeight + interval);
               info.draw(context);
            }
         }
      }

      public static void onUpdate(List<HUD.Info> list, boolean sort) {
         for (HUD.Info info : list) {
            info.onUpdate();
         }
         if (sort) {
            list.sort(Comparator.comparingInt(i -> i.string == null ? 0 : -HUD.INSTANCE.getWidth(i.string)));
         }
      }

      public void onUpdate() {
         this.isOn = this.drawn.getAsBoolean();
         if (this.isOn) {
            try {
               this.string = HUD.INSTANCE.lowerCase.getValue() ? this.info.call().toLowerCase() : this.info.call();
            } catch (Exception e) {
               e.printStackTrace();
            }
         }
      }

      public void draw(GuiGraphics context) {
         if (this.string == null || this.string.isEmpty()) {
            return;
         }
         this.currentX = this.animation
            .get(
               this.isOn ? HUD.INSTANCE.getWidth(this.string) + HUD.INSTANCE.xOffset.getValue() : -1.0,
               this.isOn ? HUD.INSTANCE.enableLength.getValueInt() : HUD.INSTANCE.disableLength.getValueInt(),
               HUD.INSTANCE.easing.getValue()
            );
         double fade = this.fadeAnimation.get(this.isOn ? 1.0 : 0.0, HUD.INSTANCE.fadeLength.getValueInt(), HUD.INSTANCE.easing.getValue());
         if (fade <= 0.01 && !this.isOn) {
            return;
         }
         int c = ColorUtil.injectAlpha(HUD.INSTANCE.getColor(this.counter), (int) (HUD.INSTANCE.color.getValue().getAlpha() * fade));
         double drawX = this.windowWidth - this.currentX;
         double drawY = this.fromUp ? this.currentY : this.currentY - this.fontHeight;
         double boxW = this.currentX + HUD.INSTANCE.width.getValue();
         double boxH = this.fontHeight + HUD.INSTANCE.interval.getValue();

         if (HUD.INSTANCE.blur.getValue()) {
            Alien.BLUR.applyBlur(HUD.INSTANCE.radius.getValueFloat(), (float) drawX - HUD.INSTANCE.width.getValueFloat(), (float) drawY, (float) boxW, (float) boxH);
         }
         if (HUD.INSTANCE.backGround.getValue()) {
            int bg = HUD.INSTANCE.bgColor.sync
               ? ColorUtil.injectAlpha(c, (int) (HUD.INSTANCE.bgColor.getValue().getAlpha() * fade))
               : ColorUtil.injectAlpha(HUD.INSTANCE.bgColor.getValue().getRGB(), (int) (HUD.INSTANCE.bgColor.getValue().getAlpha() * fade));
            Render2DUtil.drawRect(context.pose(), (float) drawX - HUD.INSTANCE.width.getValueFloat(), (float) drawY, (float) boxW, (float) boxH, bg);
         }
         if (HUD.INSTANCE.glow.booleanValue) {
            int g = ColorUtil.injectAlpha(HUD.INSTANCE.glow.getValue().getRGB(), (int) (HUD.INSTANCE.glow.getValue().getAlpha() * fade));
            Render2DUtil.drawGlow(context.pose(), (float) drawX - HUD.INSTANCE.width.getValueFloat(), (float) drawY, (float) boxW, (float) boxH, g);
         }
         TextUtil.drawString(
            context, this.string, drawX, drawY + HUD.INSTANCE.textOffset.getValue(), c, HUD.INSTANCE.font.getValue(), HUD.INSTANCE.shadow.getValue()
         );
         if (HUD.INSTANCE.rect.booleanValue) {
            int r = HUD.INSTANCE.rect.sync
               ? c
               : ColorUtil.injectAlpha(HUD.INSTANCE.rect.getValue().getRGB(), (int) (HUD.INSTANCE.rect.getValue().getAlpha() * fade));
            Render2DUtil.drawRect(context.pose(), this.windowWidth - 1.0F, (float) drawY, 1.0F, (float) boxH, r);
         }
      }
   }

   public class InitHandler {
      @EventListener
      public void onInit(InitEvent event) {
         for (Module module : Alien.MODULE.getModules()) {
            HUD.this.moduleList.add(HUD.this.new Info(module::getArrayName, () -> module.isOn() && module.drawn.getValue()));
         }
         Alien.EVENT_BUS.unsubscribe(this);
      }
   }

   public static enum Page {
      General,
      Element,
      Color;
   }
}
