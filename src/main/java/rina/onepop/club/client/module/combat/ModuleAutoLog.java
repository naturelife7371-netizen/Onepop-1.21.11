package rina.onepop.club.client.module.combat;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.item.SlotUtil;

@Registry(name = "Auto-Log", tag = "AutoLog", description = "Automatically logs on combat...", category = ModuleCategory.COMBAT)
public class ModuleAutoLog extends Module {
    public static ValueNumber settingHealth = new ValueNumber("Health", "Health", "Logs when health is at or below this.", 8f, 1f, 36f);
    public static ValueBoolean settingNoTotems = new ValueBoolean("No Totems", "NoTotems", "Also log when no totems remain.", true);
    public static ValueBoolean settingDisable = new ValueBoolean("Disable", "Disable", "Disable module after logging attempt.", true);

    public ModuleAutoLog() {
        this.registry(settingHealth);
        this.registry(settingNoTotems);
        this.registry(settingDisable);
    }

    public void onUpdate() {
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
            if (settingDisable.getValue()) this.setDisabled();
            try {
                mc.player.connection.getConnection().disconnect(Component.literal("[Onepop] AutoLog: health " + (int) health));
            } catch (Throwable ignored) {
                // fallback
                if (mc.getConnection() != null) {
                    mc.getConnection().getConnection().disconnect(Component.literal("[Onepop] AutoLog"));
                }
            }
        }
    }

    private int countTotems() {
        int count = 0;
        if (mc.player == null) return 0;
        for (int i = 0; i < 36; i++) {
            if (SlotUtil.getItemStack(i).getItem() == Items.TOTEM_OF_UNDYING) {
                count += SlotUtil.getItemStack(i).getCount();
            }
        }
        if (SlotUtil.getItemStackOffhand().getItem() == Items.TOTEM_OF_UNDYING) {
            count += SlotUtil.getItemStackOffhand().getCount();
        }
        return count;
    }
}
