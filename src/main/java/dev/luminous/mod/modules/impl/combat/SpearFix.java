package dev.luminous.mod.modules.impl.combat;

import dev.luminous.mod.modules.Module;
import dev.luminous.mod.modules.settings.impl.BooleanSetting;
import dev.luminous.mod.modules.settings.impl.SliderSetting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class SpearFix extends Module {
    public static SpearFix INSTANCE;

    public final BooleanSetting resetOnSwap = add(new BooleanSetting("ResetOnSwap", true));
    public final BooleanSetting blockAirDesync = add(new BooleanSetting("BlockAirDesync", true));
    public final SliderSetting minInterval = add(new SliderSetting("MinInterval", 2.0, 0.0, 10.0, 1.0));

    private long lastActionMs = 0L;

    public SpearFix() {
        super("SpearFix", Category.Combat);
        INSTANCE = this;
    }

    @Override
    public void onDisable() {
        lastActionMs = 0L;
    }

    public boolean allowAction(ItemStack stack) {
        if (!isOn() || mc.player == null) {
            return true;
        }
        if (!SpearAura.isSpear(stack)) {
            return true;
        }
        if (blockAirDesync.getValue() && mc.player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
            return false;
        }
        long now = System.currentTimeMillis();
        long minMs = (long) (minInterval.getValue() * 50.0);
        if (now - lastActionMs < minMs) {
            return false;
        }
        lastActionMs = now;
        return true;
    }
}
