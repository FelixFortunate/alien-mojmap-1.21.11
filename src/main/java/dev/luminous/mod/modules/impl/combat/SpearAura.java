package dev.luminous.mod.modules.impl.combat;

import dev.luminous.mod.modules.Module;
import dev.luminous.mod.modules.settings.impl.BooleanSetting;
import dev.luminous.mod.modules.settings.impl.SliderSetting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class SpearAura extends Module {
    public static SpearAura INSTANCE;

    public final SliderSetting range = add(new SliderSetting("Range", 3.5, 1.0, 6.0, 0.1));
    public final SliderSetting cooldownTicks = add(new SliderSetting("Cooldown", 6.0, 0.0, 20.0, 1.0));
    public final BooleanSetting requireSpear = add(new BooleanSetting("RequireSpear", true));
    public final BooleanSetting withCriticals = add(new BooleanSetting("WithCriticals", true));
    public final BooleanSetting autoSwap = add(new BooleanSetting("AutoSwap", false));

    private int tickTimer = 0;
    private Entity currentTarget = null;

    public SpearAura() {
        super("SpearAura", Category.Combat);
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        tickTimer = 0;
        currentTarget = null;
    }

    @Override
    public void onDisable() {
        tickTimer = 0;
        currentTarget = null;
    }

    public void tickCooldown() {
        if (tickTimer > 0) {
            tickTimer--;
        }
    }

    public boolean shouldAttack(Entity target) {
        if (!isOn() || mc.player == null || target == null) {
            return false;
        }
        if (!(target instanceof LivingEntity living) || !living.isAlive() || living.isRemoved()) {
            return false;
        }
        if (tickTimer > 0) {
            return false;
        }
        double maxDist = range.getValue();
        if (mc.player.distanceToSqr(target) > maxDist * maxDist) {
            return false;
        }
        ItemStack held = mc.player.getItemInHand(InteractionHand.MAIN_HAND);
        if (requireSpear.getValue() && !isSpear(held)) {
            return false;
        }
        currentTarget = target;
        return true;
    }

    public void recordAttack() {
        tickTimer = Math.max(0, (int) Math.round(cooldownTicks.getValue()));
    }

    public boolean canChainCriticals() {
        return isOn() && withCriticals.getValue();
    }

    public Entity getCurrentTarget() {
        return currentTarget;
    }

    public static boolean isSpear(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.getItem().toString().toLowerCase().contains("spear");
    }
}
        }
        return stack.getItem().toString().toLowerCase().contains("spear");
    }
}
