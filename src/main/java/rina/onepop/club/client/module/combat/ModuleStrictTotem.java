package rina.onepop.club.client.module.combat;

import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;

@Registry(name = "Strict Totem", tag = "StrictTotem", description = "Auto-Totem strict.", category = ModuleCategory.COMBAT)
public class ModuleStrictTotem extends Module {
    public static ValueNumber settingHealth = new ValueNumber("Health", "Health", "Only swap when health <= this (set high to always).", 20.0f, 1.0f, 36.0f);
    public static ValueBoolean settingOnlyWhenNoTotem = new ValueBoolean("Only When Missing", "OnlyWhenMissing", "Only swap when offhand is not a totem.", true);

    private int ticks = 0;

    public ModuleStrictTotem() {
        this.registry(settingHealth);
        this.registry(settingOnlyWhenNoTotem);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        if (mc.player.containerMenu != null && mc.player.containerMenu != mc.player.inventoryMenu) return;

        if (ticks++ % 2 != 0) return; // small throttle

        ItemStack off = mc.player.getOffhandItem();
        boolean hasTotem = off.getItem() == Items.TOTEM_OF_UNDYING;
        if (settingOnlyWhenNoTotem.getValue() && hasTotem) return;

        float health = mc.player.getHealth() + mc.player.getAbsorptionAmount();
        if (health > settingHealth.getValue().floatValue() && hasTotem) return;
        if (health > settingHealth.getValue().floatValue() && !hasTotem && settingHealth.getValue().floatValue() < 36.0f) {
            // only enforce based on health threshold
            return;
        }

        int totemSlot = findTotemSlot();
        if (totemSlot == -1) return;

        // Player inventory menu: offhand is container slot 45
        // Click totem slot then offhand then totem slot (swap)
        try {
            int containerId = mc.player.inventoryMenu.containerId;
            mc.gameMode.handleInventoryMouseClick(containerId, totemSlot, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(containerId, 45, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(containerId, totemSlot, 0, ClickType.PICKUP, mc.player);
        } catch (Throwable ignored) {
        }
    }

    private int findTotemSlot() {
        if (mc.player == null) return -1;
        // container slots: 9-35 main inv, 36-44 hotbar
        for (int i = 9; i <= 44; i++) {
            ItemStack stack = mc.player.inventoryMenu.getSlot(i).getItem();
            if (!stack.isEmpty() && stack.getItem() == Items.TOTEM_OF_UNDYING) {
                return i;
            }
        }
        return -1;
    }
}
