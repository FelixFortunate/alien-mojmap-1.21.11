package dev.luminous.mod.modules.impl.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.luminous.mod.gui.HudEditorScreen;
import dev.luminous.mod.modules.Module;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class HudLayoutModule extends Module {
   public static HudLayoutModule INSTANCE;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private final Map<String, WidgetState> widgets = new LinkedHashMap<>();
   private boolean loaded = false;

   public HudLayoutModule() {
      super("HudLayout", Category.Client);
      this.setChinese("界面布局");
      INSTANCE = this;
      this.load();
   }

   @Override
   public void onEnable() {
      if (mc != null && mc.mouseHandler != null && mc.getWindow() != null) {
         mc.setScreen(new HudEditorScreen());
      }
      this.disable();
   }

   private Path getConfigPath() {
      return mc.gameDirectory.toPath().resolve("alien_hud_layout.json");
   }

   public synchronized WidgetState getOrCreate(
      String id, String displayName, float defaultRelX, float defaultRelY, int boxW, int boxH
   ) {
      if (!this.loaded) {
         this.load();
      }
      WidgetState state = this.widgets.get(id);
      if (state == null) {
         state = new WidgetState();
         state.id = id;
         state.displayName = displayName;
         state.relX = clamp01(defaultRelX);
         state.relY = clamp01(defaultRelY);
         state.defaultRelX = state.relX;
         state.defaultRelY = state.relY;
         this.widgets.put(id, state);
      } else {
         state.displayName = displayName;
         state.defaultRelX = clamp01(defaultRelX);
         state.defaultRelY = clamp01(defaultRelY);
      }
      return state;
   }

   public synchronized int getScreenX(
      String id, float defaultRelX, float defaultRelY, int screenWidth, int screenHeight, int boxW, int boxH
   ) {
      WidgetState state = this.getOrCreate(id, id, defaultRelX, defaultRelY, boxW, boxH);
      int maxX = Math.max(0, screenWidth - Math.max(1, boxW));
      return Math.round(clamp01(state.relX) * maxX);
   }

   public synchronized int getScreenY(
      String id, float defaultRelX, float defaultRelY, int screenWidth, int screenHeight, int boxW, int boxH
   ) {
      WidgetState state = this.getOrCreate(id, id, defaultRelX, defaultRelY, boxW, boxH);
      int maxY = Math.max(0, screenHeight - Math.max(1, boxH));
      return Math.round(clamp01(state.relY) * maxY);
   }

   public synchronized void updateDrag(
      String id, double pixelX, double pixelY, int screenWidth, int screenHeight, int boxW, int boxH
   ) {
      WidgetState state = this.widgets.get(id);
      if (state == null) {
         return;
      }
      int maxX = Math.max(0, screenWidth - Math.max(1, boxW));
      int maxY = Math.max(0, screenHeight - Math.max(1, boxH));
      double clampedX = Math.max(0.0, Math.min(maxX, pixelX));
      double clampedY = Math.max(0.0, Math.min(maxY, pixelY));
      state.relX = maxX > 0 ? clamp01((float) (clampedX / maxX)) : 0.0F;
      state.relY = maxY > 0 ? clamp01((float) (clampedY / maxY)) : 0.0F;
   }

   public synchronized void resetAll() {
      for (WidgetState state : this.widgets.values()) {
         state.relX = state.defaultRelX;
         state.relY = state.defaultRelY;
      }
      this.save();
   }

   public synchronized void save() {
      if (mc == null || mc.gameDirectory == null) {
         return;
      }
      try {
         JsonObject root = new JsonObject();
         for (Map.Entry<String, WidgetState> entry : this.widgets.entrySet()) {
            WidgetState s = entry.getValue();
            JsonObject obj = new JsonObject();
            obj.addProperty("relX", s.relX);
            obj.addProperty("relY", s.relY);
            root.add(entry.getKey(), obj);
         }
         Files.writeString(this.getConfigPath(), GSON.toJson(root), StandardCharsets.UTF_8);
      } catch (IOException ignored) {
      }
   }

   public synchronized void load() {
      this.loaded = true;
      if (mc == null || mc.gameDirectory == null) {
         return;
      }
      Path path = this.getConfigPath();
      if (!Files.exists(path)) {
         return;
      }
      try {
         String raw = Files.readString(path, StandardCharsets.UTF_8);
         JsonElement parsed = JsonParser.parseString(raw);
         if (!parsed.isJsonObject()) {
            return;
         }
         JsonObject root = parsed.getAsJsonObject();
         for (String key : root.keySet()) {
            JsonElement el = root.get(key);
            if (!el.isJsonObject()) {
               continue;
            }
            JsonObject obj = el.getAsJsonObject();
            WidgetState state = this.widgets.computeIfAbsent(key, k -> {
               WidgetState ws = new WidgetState();
               ws.id = k;
               ws.displayName = k;
               return ws;
            });
            if (obj.has("relX")) {
               state.relX = clamp01(obj.get("relX").getAsFloat());
            }
            if (obj.has("relY")) {
               state.relY = clamp01(obj.get("relY").getAsFloat());
            }
         }
      } catch (Exception ignored) {
      }
   }

   private static float clamp01(float v) {
      return Math.max(0.0F, Math.min(1.0F, v));
   }

   public static class WidgetState {
      public String id;
      public String displayName;
      public float relX;
      public float relY;
      public float defaultRelX;
      public float defaultRelY;
   }
}
