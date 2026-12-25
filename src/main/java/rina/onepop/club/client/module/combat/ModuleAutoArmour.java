package rina.onepop.club.client.module.combat;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;

@Registry(name = "Auto-Armor", tag = "AutoArmor", description = "Auto equip armour, and no, the name module is not in british.", category = ModuleCategory.COMBAT)
public class ModuleAutoArmour extends Module {
    public static ValueNumber settingDelay = new ValueNumber("Delay", "Delay", "Ticks between equip actions.", 2, 0, 20);
    public static ValueBoolean settingOnlyEmpty = new ValueBoolean("Only Empty", "OnlyEmpty", "Only equip when slot is empty.", false);

    private int ticks = 0;

    public ModuleAutoArmour() {
        this.registry(settingDelay);
        this.registry(settingOnlyEmpty);
    }

    @Override
    public void onEnable() {
        ticks = 0;
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        if (mc.player.containerMenu != null && mc.player.containerMenu != mc.player.inventoryMenu) return;
        if (!mc.player.containerMenu.getCarried().isEmpty()) return;

        if (ticks++ < settingDelay.getValue().intValue()) return;
        ticks = 0;

        // Armor slots in player inventory menu: 5 helmet,6 chest,7 legs,8 boots
        if (tryEquip(5, EquipmentSlot.HEAD)) return;
        if (tryEquip(6, EquipmentSlot.CHEST)) return;
        if (tryEquip(7, EquipmentSlot.LEGS)) return;
        if (tryEquip(8, EquipmentSlot.FEET)) return;
    }

    private boolean tryEquip(int armorContainerSlot, EquipmentSlot slot) {
        if (mc.player == null || mc.gameMode == null) return false;
        if (armorContainerSlot < 0 || armorContainerSlot >= mc.player.inventoryMenu.slots.size()) return false;

        ItemStack current = mc.player.inventoryMenu.getSlot(armorContainerSlot).getItem();
        boolean empty = current == null || current.isEmpty() || current.getItem() == Items.AIR;

        if (!empty && settingOnlyEmpty.getValue()) return false;

        int bestSlot = -1;
        int bestScore = empty ? -1 : score(current);

        for (int i = 9; i <= 44 && i < mc.player.inventoryMenu.slots.size(); i++) {
            ItemStack stack = mc.player.inventoryMenu.getSlot(i).getItem();
            if (stack == null || stack.isEmpty()) continue;
            if (!isArmorForSlot(stack, slot)) continue;
            int sc = score(stack);
            if (sc > bestScore) {
                bestScore = sc;
                bestSlot = i;
            }
        }

        if (bestSlot == -1) return false;

        if (!empty) {
            if (bestScore <= score(current)) return false;
            // Move current armor out first (to free slot)
            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, armorContainerSlot, 0, ClickType.QUICK_MOVE, mc.player);
            return true; // one action per tick
        }

        mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, bestSlot, 0, ClickType.QUICK_MOVE, mc.player);
        return true;
    }

    private boolean isArmorForSlot(ItemStack stack, EquipmentSlot slot) {
        if (stack == null || stack.isEmpty()) return false;
        String n = stack.getItem().toString().toLowerCase();
        return switch (slot) {
            case HEAD -> n.contains("helmet") || n.contains("cap") || n.contains("turtle_helmet");
            case CHEST -> n.contains("chestplate") || n.contains("tunic") || n.contains("elytra");
            case LEGS -> n.contains("leggings") || n.contains("pants");
            case FEET -> n.contains("boots");
            default -> false;
        };
    }

    private int score(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return -1;
        String name = stack.getItem().toString().toLowerCase();
        int material = 0;
        if (name.contains("netherite")) material = 6;
        else if (name.contains("diamond")) material = 5;
        else if (name.contains("iron")) material = 4;
        else if (name.contains("chain")) material = 3;
        else if (name.contains("gold")) material = 2;
        else if (name.contains("leather") || name.contains("turtle")) material = 1;
        else if (name.contains("elytra")) material = 0;

        int durabilityBonus = 0;
        try {
            durabilityBonus = Math.max(0, stack.getMaxDamage() - stack.getDamageValue()) / 50;
        } catch (Throwable ignored) {}

        int ench = stack.isEnchanted() ? 5 : 0;
        return material * 100 + durabilityBonus + ench;
    }
}
