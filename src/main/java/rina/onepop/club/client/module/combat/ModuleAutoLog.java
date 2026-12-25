package rina.onepop.club.client.module.combat;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;

@Registry(name = "Auto-Log", tag = "AutoLog", description = "Automatically logs on combat...", category = ModuleCategory.COMBAT)
public class ModuleAutoLog extends Module {
    public static ValueNumber settingHealth = new ValueNumber("Health", "Health", "Logs when health is at or below this.", 8f, 1f, 36f);
    public static ValueBoolean settingNoTotems = new ValueBoolean("No Totems", "NoTotems", "Also log when no totems remain.", true);
    public static ValueBoolean settingDisable = new ValueBoolean("Disable", "Disable", "Disable module after logging attempt.", true);

    private boolean logged = false;

    public ModuleAutoLog() {
        this.registry(settingHealth);
        this.registry(settingNoTotems);
        this.registry(settingDisable);
    }

    @Override
    public void onEnable() {
        logged = false;
    }

    public void onUpdate() {
        if (logged) return;
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null) return;
        if (mc.getConnection() == null) return;

        float health = mc.player.getHealth() + mc.player.getAbsorptionAmount();
        boolean shouldLog = health <= settingHealth.getValue().floatValue();

        if (!shouldLog && settingNoTotems.getValue()) {
            int totems = countTotems();
            // Only trigger "no totems" if health is already moderately low to avoid instant log
            if (totems == 0 && health <= Math.max(12f, settingHealth.getValue().floatValue() + 4f)) {
                shouldLog = true;
            }
        }

        if (shouldLog) {
            logged = true;
            if (settingDisable.getValue()) this.setDisabled();
            try {
                if (mc.getConnection() != null && mc.getConnection().getConnection() != null) {
                    mc.getConnection().getConnection().disconnect(Component.literal("[Onepop] AutoLog: health " + (int) health));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private int countTotems() {
        int count = 0;
        if (mc.player == null) return 0;
        try {
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack stack = mc.player.getInventory().getItem(i);
                if (stack != null && !stack.isEmpty() && stack.getItem() == Items.TOTEM_OF_UNDYING) {
                    count += stack.getCount();
                }
            }
            ItemStack off = mc.player.getOffhandItem();
            if (off != null && !off.isEmpty() && off.getItem() == Items.TOTEM_OF_UNDYING) {
                // offhand is already included in inventory in some mappings? be safe: check identity
                // In modern mappings offhand is separate; containerSize usually covers main+armor+offhand? depends.
                // We'll avoid double-count by only adding if not found by scanning; but easiest is just scan main+offhand.
            }
        } catch (Throwable ignored) {}
        // Fallback/explicit offhand check (safe even if duplicate small risk)
        try {
            ItemStack off = mc.player.getOffhandItem();
            if (off != null && !off.isEmpty() && off.getItem() == Items.TOTEM_OF_UNDYING) {
                // If inventory didn't include it, this ensures we see it. Avoid double count by rescanning below.
            }
        } catch (Throwable ignored) {}
        // Simpler: manual main+hotbar+offhand
        count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack != null && !stack.isEmpty() && stack.getItem() == Items.TOTEM_OF_UNDYING) {
                count += stack.getCount();
            }
        }
        ItemStack off = mc.player.getOffhandItem();
        if (off != null && !off.isEmpty() && off.getItem() == Items.TOTEM_OF_UNDYING) {
            count += off.getCount();
        }
        return count;
    }
}
