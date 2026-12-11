package dev.luminous.mod.modules.impl.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.luminous.mod.gui.HudEditorScreen;
import dev.luminous.mod.modules.Module;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.gui.GuiGraphics;

public class HudLayoutModule extends Module {
    public static HudLayoutModule INSTANCE;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public record Pos(int x, int y) {}

    public static final class WidgetState {
        public float relX;
        public float relY;
        public int width;
        public int height;

        public WidgetState(float relX, float relY, int width, int height) {
            this.relX = relX;
            this.relY = relY;
            this.width = width;
            this.height = height;
        }
    }

    private final Map<String, WidgetState> widgets = new ConcurrentHashMap<>();
    private String activeDragId = null;

    public HudLayoutModule() {
        super("HudLayout", Category.Client);
        INSTANCE = this;
        load();
    }

    @Override
    public void onEnable() {
        activeDragId = null;
        if (mc != null && mc.player != null) {
            mc.setScreen(new HudEditorScreen());
        }
    }

    @Override
    public void onDisable() {
        activeDragId = null;
        save();
    }

    public WidgetState getOrCreate(String id, float defaultRelX, float defaultRelY, int w, int h) {
        WidgetState state = widgets.computeIfAbsent(id, k -> new WidgetState(defaultRelX, defaultRelY, w, h));
        state.width = Math.max(20, w);
        state.height = Math.max(12, h);
        return state;
    }

    public int getScreenX(String id, int screenWidth, float defaultRelX, int w) {
        WidgetState state = getOrCreate(id, defaultRelX, 0.05F, w, 16);
        int maxX = Math.max(0, screenWidth - state.width);
        return Math.max(0, Math.min(maxX, Math.round(state.relX * screenWidth)));
    }

    public int getScreenY(String id, int screenHeight, float defaultRelY, int h) {
        WidgetState state = getOrCreate(id, 0.02F, defaultRelY, 100, h);
        int maxY = Math.max(0, screenHeight - state.height);
        return Math.max(0, Math.min(maxY, Math.round(state.relY * screenHeight)));
    }

    public Pos getScreenPos(String id, int defaultX, int defaultY, int w, int h) {
        if (mc == null) {
            return new Pos(defaultX, defaultY);
        }
        int sw = Math.max(1, mc.getWindow().getGuiScaledWidth());
        int sh = Math.max(1, mc.getWindow().getGuiScaledHeight());
        float defRx = (float) defaultX / (float) sw;
        float defRy = (float) defaultY / (float) sh;
        return new Pos(getScreenX(id, sw, defRx, w), getScreenY(id, sh, defRy, h));
    }

    public void beginDrag(String id) {
        activeDragId = id;
    }

    public void updateDrag(String id, int pixelX, int pixelY, int screenWidth, int screenHeight) {
        if (!id.equals(activeDragId) || screenWidth <= 0 || screenHeight <= 0) {
            return;
        }
        WidgetState state = widgets.get(id);
        if (state == null) {
            return;
        }
        int maxX = Math.max(1, screenWidth - state.width);
        int maxY = Math.max(1, screenHeight - state.height);
        int clampedX = Math.max(0, Math.min(maxX, pixelX));
        int clampedY = Math.max(0, Math.min(maxY, pixelY));

        int centerX = (screenWidth - state.width) / 2;
        if (Math.abs(clampedX - centerX) <= 5) {
            clampedX = centerX;
        } else if (clampedX <= 5) {
            clampedX = 4;
        } else if (Math.abs(clampedX - (screenWidth - state.width - 4)) <= 5) {
            clampedX = Math.max(0, screenWidth - state.width - 4);
        }

        state.relX = (float) clampedX / (float) screenWidth;
        state.relY = (float) clampedY / (float) screenHeight;
    }

    public void endDrag(String id) {
        if (id.equals(activeDragId)) {
            activeDragId = null;
            save();
        }
    }

    public boolean beginRenderOffset(GuiGraphics context, String id, int defaultX, int defaultY, int w, int h) {
        if (!isOn() || mc == null) {
            return false;
        }
        Pos pos = getScreenPos(id, defaultX, defaultY, w, h);
        context.pose().pushMatrix();
        context.pose().translate((float) (pos.x() - defaultX), (float) (pos.y() - defaultY));
        return true;
    }

    public void endRenderOffset(GuiGraphics context, boolean pushed) {
        if (pushed) {
            context.pose().popMatrix();
        }
    }

    private File getConfigFile() {
        File dir = mc != null && mc.gameDirectory != null ? mc.gameDirectory : new File(".");
        return new File(dir, "alien_hud_layout.json");
    }

    public void save() {
        try (FileWriter writer = new FileWriter(getConfigFile(), StandardCharsets.UTF_8)) {
            JsonObject root = new JsonObject();
            for (Map.Entry<String, WidgetState> entry : widgets.entrySet()) {
                JsonObject obj = new JsonObject();
                obj.addProperty("x", entry.getValue().relX);
                obj.addProperty("y", entry.getValue().relY);
                root.add(entry.getKey(), obj);
            }
            GSON.toJson(root, writer);
        } catch (Exception ignored) {
        }
    }

    public void load() {
        File file = getConfigFile();
        if (!file.exists()) {
            return;
        }
        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            JsonElement parsed = JsonParser.parseReader(reader);
            if (!parsed.isJsonObject()) {
                return;
            }
            JsonObject root = parsed.getAsJsonObject();
            for (String key : root.keySet()) {
                JsonObject obj = root.getAsJsonObject(key);
                float x = obj.has("x") ? obj.get("x").getAsFloat() : 0.02F;
                float y = obj.has("y") ? obj.get("y").getAsFloat() : 0.02F;
                widgets.put(key, new WidgetState(x, y, 100, 16));
            }
        } catch (Exception ignored) {
        }
    }
}
