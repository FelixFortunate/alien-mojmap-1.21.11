package dev.luminous.mod.modules.impl.client;

import dev.luminous.mod.gui.HudEditorScreen;
import dev.luminous.mod.modules.Module;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class HudLayoutModule extends Module {
    public static HudLayoutModule INSTANCE;

    public record Pos(int x, int y) {}

    private final Map<String, Pos> widgetPos = new ConcurrentHashMap<>();
    private String activeDragId = null;

    public HudLayoutModule() {
        super("HudLayout", Category.Client);
        INSTANCE = this;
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
    }

    public Pos getPos(String id, int defaultX, int defaultY) {
        return widgetPos.computeIfAbsent(id, k -> new Pos(defaultX, defaultY));
    }

    public boolean beginDrag(String id) {
        if (!isOn()) {
            return false;
        }
        if (activeDragId != null && !activeDragId.equals(id)) {
            return false;
        }
        activeDragId = id;
        return true;
    }

    public void updateDrag(String id, int rawX, int rawY) {
        if (!id.equals(activeDragId)) {
            return;
        }
        widgetPos.put(id, new Pos(Math.max(0, rawX), Math.max(0, rawY)));
    }

    public void endDrag(String id) {
        if (id.equals(activeDragId)) {
            activeDragId = null;
        }
    }
}
