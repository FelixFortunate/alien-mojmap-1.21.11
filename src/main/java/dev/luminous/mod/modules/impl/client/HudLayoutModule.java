package dev.luminous.mod.modules.impl.client;

import dev.luminous.mod.modules.Module;
import dev.luminous.mod.modules.settings.impl.BooleanSetting;
import dev.luminous.mod.modules.settings.impl.SliderSetting;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class HudLayoutModule extends Module {
    public static HudLayoutModule INSTANCE;

    public record Pos(int x, int y) {}

    public final SliderSetting infoX = this.add(new SliderSetting("InfoX", 4.0, 0.0, 1920.0, 1.0));
    public final SliderSetting infoY = this.add(new SliderSetting("InfoY", 4.0, 0.0, 1080.0, 1.0));
    public final BooleanSetting independentDrag = this.add(new BooleanSetting("IndependentDrag", true));
    public final BooleanSetting snapToGrid = this.add(new BooleanSetting("SnapGrid", true));
    public final SliderSetting gridSize = this.add(new SliderSetting("GridSize", 4.0, 1.0, 16.0, 1.0));

    private final Map<String, Pos> widgetPos = new ConcurrentHashMap<>();
    private String activeDragId = null;

    public HudLayoutModule() {
        super("HudLayout", Category.Client);
        INSTANCE = this;
    }

    @Override
    public void onDisable() {
        activeDragId = null;
    }

    public Pos getPos(String id, int defaultX, int defaultY) {
        if ("hud_info".equals(id)) {
            int x = (int) Math.round(infoX.getValue());
            int y = (int) Math.round(infoY.getValue());
            return new Pos(x, y);
        }
        return widgetPos.computeIfAbsent(id, k -> new Pos(defaultX, defaultY));
    }

    public boolean beginDrag(String id) {
        if (!isOn() || !independentDrag.getValue()) {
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
        int x = Math.max(0, rawX);
        int y = Math.max(0, rawY);
        if (snapToGrid.getValue()) {
            int step = Math.max(1, (int) Math.round(gridSize.getValue()));
            x = Math.round((float) x / step) * step;
            y = Math.round((float) y / step) * step;
        }
        widgetPos.put(id, new Pos(x, y));
        if ("hud_info".equals(id)) {
            infoX.setValue(x);
            infoY.setValue(y);
        }
    }

    public void endDrag(String id) {
        if (id.equals(activeDragId)) {
            activeDragId = null;
        }
    }
}
