package rina.onepop.club.client.module.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

@Registry(name = "Auto-Refill", tag = "AutoRefill", description = "Automatically fills hot bar items!", category = ModuleCategory.MISC)
public class ModuleAutoRefill extends Module {
    /* General */
    public static ValueNumber settingThreshold = new ValueNumber("Threshold", "Threshold", "Refill when stack count is at or below this.", 8, 1, 64);
    public static ValueNumber settingDelay = new ValueNumber("Delay", "Delay", "Delay in ticks between refill actions.", 2, 0, 20);

    private int delayTicks;

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        if (mc.screen != null) return; // don't mess with open GUIs

        if (delayTicks > 0) {
            delayTicks--;
            return;
        }

        int threshold = settingThreshold.getValue().intValue();

        // check hotbar slots (0-8 in inventory, 36-44 in menu)
        for (int hotbar = 0; hotbar < 9; hotbar++) {
            ItemStack stack = mc.player.getInventory().getItem(hotbar);
            if (stack.isEmpty()) continue;
            if (!stack.isStackable()) continue;
            if (stack.getCount() > threshold) continue;
            if (stack.getCount() >= stack.getMaxStackSize()) continue;

            int source = findSourceSlot(mc, hotbar, stack);
            if (source != -1) {
                int containerId = mc.player.inventoryMenu.containerId;
                int hotbarMenuSlot = 36 + hotbar;
                try {
                    // pick up source then place into hotbar then put back if needed
                    mc.gameMode.handleInventoryMouseClick(containerId, source, 0, ClickType.PICKUP, mc.player);
                    mc.gameMode.handleInventoryMouseClick(containerId, hotbarMenuSlot, 0, ClickType.PICKUP, mc.player);
                    mc.gameMode.handleInventoryMouseClick(containerId, source, 0, ClickType.PICKUP, mc.player);
                    delayTicks = settingDelay.getValue().intValue();
                    this.status(stack.getHoverName().getString());
                    return;
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private int findSourceSlot(Minecraft mc, int hotbarSlot, ItemStack target) {
        int best = -1;
        int bestCount = -1;

        // main inventory slots 9-35 (menu slots same numbers)
        for (int i = 9; i <= 35; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.isEmpty()) continue;
            if (!canMerge(target, stack)) continue;
            if (stack.getCount() > bestCount) {
                bestCount = stack.getCount();
                best = i; // menu slot index matches inventory slot index for main inv
            }
        }
        return best;
    }

    private boolean canMerge(ItemStack target, ItemStack other) {
        if (other.isEmpty() || target.isEmpty()) return false;
        if (!other.is(target.getItem())) return false;
        // basic compatibility: ignore full component mismatch complexity but avoid obvious mismatch
        return ItemStack.isSameItemSameComponents(target, other);
    }
}
