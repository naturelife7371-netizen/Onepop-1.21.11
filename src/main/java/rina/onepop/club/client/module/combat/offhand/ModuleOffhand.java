package rina.onepop.club.client.module.combat.offhand;

import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;

@Registry(name = "Offhand", tag = "Offhand", description = "Automatically set offhand item.", category = ModuleCategory.COMBAT)
public class ModuleOffhand extends Module {
    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Item to keep in offhand.", OffhandMode.TOTEM);
    public static ValueBoolean settingHotbar = new ValueBoolean("Hotbar", "Hotbar", "Allow taking items from hotbar.", true);
    public static ValueNumber settingDelay = new ValueNumber("Delay", "Delay", "Ticks between moves.", 0, 0, 10);

    private int ticks = 0;

    public ModuleOffhand() {
        this.registry(settingMode);
        this.registry(settingHotbar);
        this.registry(settingDelay);
    }

    @Override
    public void onEnable() {
        ticks = 0;
    }

    public void onUpdate() {
        if (mc.player == null || mc.level == null || mc.gameMode == null) {
            return;
        }

        // Don't mess with other container screens
        if (mc.screen != null && !(mc.screen instanceof InventoryScreen)) {
            return;
        }

        // If player is carrying an item on cursor, avoid breaking it
        try {
            if (!mc.player.containerMenu.getCarried().isEmpty()) {
                return;
            }
        } catch (Throwable ignored) {
            return;
        }

        if (ticks < settingDelay.getValue().intValue()) {
            ticks++;
            return;
        }

        OffhandMode mode = (OffhandMode) settingMode.getValue();
        Item desired = this.getDesiredItem(mode);

        if (desired == null) {
            return;
        }

        ItemStack offhand = mc.player.getOffhandItem();
        if (offhand != null && !offhand.isEmpty() && this.matches(mode, offhand)) {
            return;
        }

        int sourceSlot = this.findSourceSlot(mode);
        if (sourceSlot == -1) {
            return;
        }

        int containerId = mc.player.containerMenu.containerId;

        try {
            // Pickup source
            mc.gameMode.handleInventoryMouseClick(containerId, sourceSlot, 0, ClickType.PICKUP, mc.player);
            // Place into offhand (slot 45) / swap
            mc.gameMode.handleInventoryMouseClick(containerId, 45, 0, ClickType.PICKUP, mc.player);
            // Put back whatever was in offhand into source
            if (!mc.player.containerMenu.getCarried().isEmpty()) {
                mc.gameMode.handleInventoryMouseClick(containerId, sourceSlot, 0, ClickType.PICKUP, mc.player);
            }
            ticks = 0;
        } catch (Throwable ignored) {
            // Be defensive: don't crash the client/module
        }
    }

    private Item getDesiredItem(OffhandMode mode) {
        if (mode == null) return Items.TOTEM_OF_UNDYING;
        switch (mode) {
            case TOTEM:
                return Items.TOTEM_OF_UNDYING;
            case CRYSTAL:
                return Items.END_CRYSTAL;
            case GAPPLE:
                return Items.ENCHANTED_GOLDEN_APPLE;
            case BOW:
                return Items.BOW;
            case BED:
                return Items.RED_BED; // representative; matching handles any bed
            case SPLASH:
                return Items.SPLASH_POTION;
            default:
                return Items.TOTEM_OF_UNDYING;
        }
    }

    private boolean matches(OffhandMode mode, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        Item item = stack.getItem();
        if (mode == null) return false;

        switch (mode) {
            case TOTEM:
                return item == Items.TOTEM_OF_UNDYING;
            case CRYSTAL:
                return item == Items.END_CRYSTAL;
            case GAPPLE:
                return item == Items.ENCHANTED_GOLDEN_APPLE || item == Items.GOLDEN_APPLE;
            case BOW:
                return item == Items.BOW;
            case BED:
                return item == Items.RED_BED || item == Items.WHITE_BED || item == Items.BLACK_BED
                        || item == Items.BLUE_BED || item == Items.BROWN_BED || item == Items.CYAN_BED
                        || item == Items.GRAY_BED || item == Items.GREEN_BED || item == Items.LIGHT_BLUE_BED
                        || item == Items.LIGHT_GRAY_BED || item == Items.LIME_BED || item == Items.MAGENTA_BED
                        || item == Items.ORANGE_BED || item == Items.PINK_BED || item == Items.PURPLE_BED
                        || item == Items.YELLOW_BED;
            case SPLASH:
                return item == Items.SPLASH_POTION || item == Items.LINGERING_POTION;
            default:
                return false;
        }
    }

    private int findSourceSlot(OffhandMode mode) {
        if (mc.player == null) return -1;

        // Prefer main inventory (9-35), then hotbar (36-44) if enabled
        for (int i = 9; i <= 35; i++) {
            ItemStack stack = this.getContainerStack(i);
            if (this.matches(mode, stack)) {
                return i;
            }
        }

        if (settingHotbar.getValue()) {
            for (int i = 36; i <= 44; i++) {
                ItemStack stack = this.getContainerStack(i);
                if (this.matches(mode, stack)) {
                    // Don't steal from current held slot if it's the same? not necessary, but safe
                    return i;
                }
            }
        }

        return -1;
    }

    private ItemStack getContainerStack(int slotId) {
        try {
            if (mc.player == null) return ItemStack.EMPTY;
            if (mc.player.containerMenu == null) return ItemStack.EMPTY;
            if (slotId < 0 || slotId >= mc.player.containerMenu.slots.size()) return ItemStack.EMPTY;
            return mc.player.containerMenu.getSlot(slotId).getItem();
        } catch (Throwable ignored) {
            return ItemStack.EMPTY;
        }
    }
}
