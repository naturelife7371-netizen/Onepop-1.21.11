package rina.onepop.club.client.module.misc.autoeat;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

@Registry(name = "Auto-Eat", tag = "AutoEat", description = "Find an food in hot bar if is hunger and automatically eat.", category = ModuleCategory.MISC)
public class ModuleAutoEat extends Module {
    /* General */
    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "When to eat.", Mode.FOOD);
    public static ValueNumber settingHealth = new ValueNumber("Health", "Health", "Eat when health is at or below this.", 14, 1, 36);
    public static ValueNumber settingFood = new ValueNumber("Food", "Food", "Eat when food level is at or below this.", 16, 0, 20);
    public static ValueBoolean settingReturn = new ValueBoolean("Return", "Return", "Return to previous hotbar slot after eating.", true);

    private int previousSlot = -1;
    private boolean eating;

    @Override
    public void onDisable() {
        stopEating();
        previousSlot = -1;
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) {
            stopEating();
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) {
            stopEating();
            return;
        }

        // don't fight with other use actions (like offhand gapple use in combat modules)
        if (mc.screen != null) {
            // allow eating in inventory? better not force key use
            if (eating) stopEating();
            return;
        }

        boolean shouldEat = shouldEat(mc);
        if (!shouldEat) {
            if (eating) {
                stopEating();
                if (settingReturn.getValue() && previousSlot != -1 && previousSlot >= 0 && previousSlot < 9) {
                    rina.onepop.club.api.util.item.SlotUtil.setCurrentItem(previousSlot);
                }
                previousSlot = -1;
            }
            return;
        }

        int foodSlot = findFoodSlot(mc);
        if (foodSlot == -1) {
            stopEating();
            return;
        }

        if (previousSlot == -1) {
            previousSlot = rina.onepop.club.api.util.item.SlotUtil.getCurrentItemSlotHotBar();
        }

        if (rina.onepop.club.api.util.item.SlotUtil.getCurrentItemSlotHotBar() != foodSlot) {
            rina.onepop.club.api.util.item.SlotUtil.setCurrentItem(foodSlot);
        }

        ItemStack main = mc.player.getMainHandItem();
        if (!isFood(main)) {
            // selected but not food? bail
            stopEating();
            return;
        }

        // don't override active attacking/mining in a weird way; only start use when not using or using item already
        mc.options.keyUse.setDown(true);
        eating = true;
        this.status(settingMode.getValue().name());
    }

    private boolean shouldEat(Minecraft mc) {
        if (mc.player == null) return false;
        if (mc.player.isCreative() || mc.player.isSpectator()) return false;

        float health = mc.player.getHealth() + mc.player.getAbsorptionAmount();
        int food = mc.player.getFoodData().getFoodLevel();

        Mode mode = (Mode) settingMode.getValue();
        if (mode == Mode.HEALTH) {
            return health <= settingHealth.getValue().floatValue() || food <= 6;
        }
        return food <= settingFood.getValue().intValue();
    }

    private int findFoodSlot(Minecraft mc) {
        if (mc.player == null) return -1;
        // prefer hotbar
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (isFood(stack)) return i;
        }
        return -1;
    }

    private boolean isFood(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        FoodProperties food = stack.getItem().components().get(net.minecraft.core.component.DataComponents.FOOD);
        if (food == null) return false;
        // avoid golden apples in combat? not specified; keep simple
        return true;
    }

    private void stopEating() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.options != null) {
                // only release if we were the ones eating; safe to release
                mc.options.keyUse.setDown(false);
            }
        } catch (Throwable ignored) {
        }
        eating = false;
        this.status(null);
    }
}

