package rina.onepop.club.api.util.item;

import rina.onepop.club.Onepop;
import java.lang.reflect.Field;

public class PlayerInventoryUtil {
    private static Field selectedField;
    static {
        try { selectedField = net.minecraft.world.entity.player.Inventory.class.getDeclaredField("selected"); selectedField.setAccessible(true); } catch (Exception ignored) {}
    }
    public static void setSelectedSlot(final int slotIn) {
        try { if (selectedField != null) selectedField.setInt(Onepop.MC.player.getInventory(), slotIn); } catch (Exception ignored) {}
    }
}
