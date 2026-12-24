package rina.onepop.club.api.util.item;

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
        try{java.lang.reflect.Field f=net.minecraft.world.entity.player.Inventory.class.getDeclaredField("selected");f.setAccessible(true);f.setInt(Onepop.MC.player.getInventory(),slot);}catch(Exception ignored){}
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
        // legacy slot convention (0 boots .. 3 helmet)
        switch (slot) {
            case 0: return Onepop.MC.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET);
            case 1: return Onepop.MC.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS);
            case 2: return Onepop.MC.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
            case 3: return Onepop.MC.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
            default: return ItemStack.EMPTY;
        }
    }

    public static Item getArmourArmorItem(int slot) {
        Item item = getArmourItem(slot);
        return ItemUtil.isArmor(item) ? item : null;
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
        try{java.lang.reflect.Field f=net.minecraft.world.entity.player.Inventory.class.getDeclaredField("selected");f.setAccessible(true);return f.getInt(Onepop.MC.player.getInventory());}catch(Exception ignored){} return 0;
    }

    public static Item getCurrentItemHotBar() {
        if (Onepop.MC.player == null) return Items.AIR;
        return Onepop.MC.player.getMainHandItem().getItem();
    }

    public static boolean isNaked() {
        return isArmourSlotAir(0) && isArmourSlotAir(1) && isArmourSlotAir(2) && isArmourSlotAir(3);
    }

    public static ItemStack getItemStackOffhand() {
        if (Onepop.MC.player == null) return ItemStack.EMPTY;
        return Onepop.MC.player.getOffhandItem();
    }

    public static Item getItemOffhand() {
        return getItemStackOffhand().getItem();
    }

    public static Item getMainHandItem() {
        if (Onepop.MC.player == null) return Items.AIR;
        return Onepop.MC.player.getMainHandItem().getItem();
    }

    public static boolean isWearingDiamondArmor() {
        ItemStack boots = getArmourItemStack(0);
        ItemStack leggings = getArmourItemStack(1);
        ItemStack chest = getArmourItemStack(2);
        ItemStack helmet = getArmourItemStack(3);
        return boots.getItem() == Items.DIAMOND_BOOTS && leggings.getItem() == Items.DIAMOND_LEGGINGS
                && chest.getItem() == Items.DIAMOND_CHESTPLATE && helmet.getItem() == Items.DIAMOND_HELMET;
    }
}
