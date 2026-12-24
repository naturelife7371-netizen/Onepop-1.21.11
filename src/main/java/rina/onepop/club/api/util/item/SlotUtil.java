package rina.onepop.club.api.util.item;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import rina.onepop.club.Onepop;

import java.util.HashMap;

/**
 * @author SrRina
 * @since 02/02/2021 at 13:31
 **/
public class SlotUtil {
    public static void setCurrentItem(int slot) {
        if (Onepop.MC.player == null) return;
        if (Onepop.MC.getConnection() != null) {
            Onepop.MC.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
        }
        Onepop.MC.player.getInventory().selected = slot;
    }

    public static void setServerCurrentItem(int slot) {
        if (Onepop.MC.getConnection() != null) {
            Onepop.MC.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
        }
    }

    public static int findFirstSlotAirFromInventory() {
        if (Onepop.MC.player == null) return -1;
        for (int i = 9; i < 36; i++) {
            ItemStack stack = Onepop.MC.player.getInventory().getItem(i);
            if (stack.isEmpty() || stack.getItem() == Items.AIR) {
                return i;
            }
        }
        return -1;
    }

    public static HashMap<Integer, Integer> mapItemCountWithSize(Item item) {
        final HashMap<Integer, Integer> map = new HashMap<>();
        if (Onepop.MC.player == null) return map;

        for (int i = 9; i < 36; i++) {
            ItemStack stack = Onepop.MC.player.getInventory().getItem(i);
            if (stack.getItem() == item) {
                map.put(i, stack.getCount());
            }
        }

        return map;
    }

    public static int[] getTotalStackFromInventory(Item item) {
        int count = 0;
        int totally = 0;
        if (Onepop.MC.player == null) return new int[] {0, 0};

        for (int i = 9; i < 36; i++) {
            ItemStack stack = Onepop.MC.player.getInventory().getItem(i);
            if (stack.getItem() == item) {
                count++;
                totally += stack.getCount();
            }
        }

        return new int[] {count, totally};
    }

    public static Item getArmourItem(int slot) {
        ItemStack stack = getArmourItemStack(slot);
        return stack == null ? Items.AIR : stack.getItem();
    }

    public static ItemStack getArmourItemStack(int slot) {
        if (Onepop.MC.player == null) return ItemStack.EMPTY;
        // legacy slot convention (0 boots .. 3 helmet) mapped to inventory armor list (0 boots .. 3 helmet)
        if (slot < 0 || slot >= Onepop.MC.player.getInventory().armor.size()) return ItemStack.EMPTY;
        return Onepop.MC.player.getInventory().armor.get(slot);
    }

    public static ArmorItem getArmourArmorItem(int slot) {
        Item item = getArmourItem(slot);
        return item instanceof ArmorItem ? (ArmorItem) item : null;
    }

    public static Item getItem(int slot) {
        if (slot == -1 || Onepop.MC.player == null) {
            return Items.AIR;
        }
        return Onepop.MC.player.getInventory().getItem(slot).getItem();
    }

    public static ItemStack getItemStack(int slot) {
        if (Onepop.MC.player == null || slot < 0) return ItemStack.EMPTY;
        return Onepop.MC.player.getInventory().getItem(slot);
    }

    public static boolean isAir(int slot) {
        ItemStack stack = getItemStack(slot);
        return stack.isEmpty() || stack.getItem() == Items.AIR;
    }

    public static boolean isArmourSlotAir(int slot) {
        ItemStack stack = getArmourItemStack(slot);
        return stack.isEmpty() || stack.getItem() == Items.AIR;
    }

    public static int getCurrentItemSlotHotBar() {
        if (Onepop.MC.player == null) return 0;
        return Onepop.MC.player.getInventory().selected;
    }

    public static Item getCurrentItemHotBar() {
        if (Onepop.MC.player == null) return Items.AIR;
        return Onepop.MC.player.getInventory().getSelected().getItem();
    }

    public static int findItemSlot(Item item) {
        if (Onepop.MC.player == null) return -1;
        for (int i = 0; i < 36; i++) {
            Item items = Onepop.MC.player.getInventory().getItem(i).getItem();
            if (items == item) {
                if (i < 9) {
                    i += 36;
                }
                return i;
            }
        }
        return -1;
    }

    public static int findItemSlotFromInventory(Item item) {
        if (Onepop.MC.player == null) return -1;
        for (int i = 9; i < 36; i++) {
            Item items = Onepop.MC.player.getInventory().getItem(i).getItem();
            if (items == item) {
                return i;
            }
        }
        return -1;
    }

    public static int findItemSlotFromHotBar(Item item) {
        if (Onepop.MC.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            Item items = Onepop.MC.player.getInventory().getItem(i).getItem();
            if (items == item) {
                return i;
            }
        }
        return -1;
    }
}
