package rina.onepop.club.client.module.combat.quiver;

import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.item.SlotUtil;

@Registry(name = "Quiver", tag = "Quiver", description = "Automatically quivers arrow to your self.", category = ModuleCategory.COMBAT)
public class ModuleQuiver extends Module {
    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Mode.", Mode.TOGGLE);
    public static ValueNumber settingTicks = new ValueNumber("Ticks", "Ticks", "Bow pull ticks before release.", 5, 3, 20);
    public static ValueBoolean settingAutoSwitch = new ValueBoolean("Auto Switch", "AutoSwitch", "Switch to bow automatically.", true);
    public static ValueBoolean settingLookUp = new ValueBoolean("Look Up", "LookUp", "Aim straight up while shooting.", true);

    private int oldSlot = -1;
    private int ticks = 0;
    private boolean switched = false;

    public ModuleQuiver() {
        this.registry(settingMode);
        this.registry(settingTicks);
        this.registry(settingAutoSwitch);
        this.registry(settingLookUp);
    }

    @Override
    public void onEnable() {
        this.oldSlot = -1;
        this.ticks = 0;
        this.switched = false;
    }

    @Override
    public void onDisable() {
        if (mc.options != null) mc.options.keyUse.setDown(false);
        if (mc.player != null && switched && oldSlot != -1 && SlotUtil.getCurrentItemSlotHotBar() != oldSlot) {
            SlotUtil.setCurrentItem(oldSlot);
        }
        this.oldSlot = -1;
        this.ticks = 0;
        this.switched = false;
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;

        int bowSlot = findBowHotbar();
        if (bowSlot == -1) {
            this.setDisabled();
            return;
        }

        if (!hasArrows()) {
            this.setDisabled();
            return;
        }

        if (settingAutoSwitch.getValue() && SlotUtil.getCurrentItemSlotHotBar() != bowSlot) {
            if (oldSlot == -1) oldSlot = SlotUtil.getCurrentItemSlotHotBar();
            SlotUtil.setCurrentItem(bowSlot);
            switched = true;
        }

        ItemStack main = mc.player.getMainHandItem();
        if (main == null || !(main.getItem() instanceof BowItem)) {
            return;
        }

        if (settingLookUp.getValue()) {
            mc.player.setXRot(-90f);
        }

        // Hold use
        mc.options.keyUse.setDown(true);
        ticks++;

        if (ticks >= settingTicks.getValue().intValue()) {
            // Release
            mc.options.keyUse.setDown(false);
            try {
                mc.gameMode.releaseUsingItem(mc.player);
            } catch (Throwable ignored) {}
            try {
                mc.player.stopUsingItem();
            } catch (Throwable ignored) {}
            ticks = 0;

            if (switched && oldSlot != -1) {
                SlotUtil.setCurrentItem(oldSlot);
            }
            oldSlot = -1;
            switched = false;

            if (settingMode.getValue() == Mode.TOGGLE) {
                this.setDisabled();
            }
        }
    }

    private boolean hasArrows() {
        if (mc.player == null) return false;
        for (int i = 0; i < 36; i++) {
            ItemStack s = SlotUtil.getItemStack(i);
            if (s == null || s.isEmpty()) continue;
            if (s.getItem() == Items.ARROW || s.getItem() == Items.TIPPED_ARROW || s.getItem() == Items.SPECTRAL_ARROW) {
                return true;
            }
        }
        ItemStack off = mc.player.getOffhandItem();
        return off != null && (off.getItem() == Items.ARROW || off.getItem() == Items.TIPPED_ARROW || off.getItem() == Items.SPECTRAL_ARROW);
    }

    private int findBowHotbar() {
        if (mc.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack != null && !stack.isEmpty() && stack.getItem() instanceof BowItem) return i;
        }
        return -1;
    }
}
