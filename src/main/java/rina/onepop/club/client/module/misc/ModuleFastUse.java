package rina.onepop.club.client.module.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.lang.reflect.Field;

@Registry(name = "Fast Use", tag = "FastUse", description = "Fast use stuff.", category = ModuleCategory.MISC)
public class ModuleFastUse extends Module {
    public static ValueBoolean settingXP = new ValueBoolean("XP", "XP", "Fast XP bottles.", true);
    public static ValueBoolean settingAll = new ValueBoolean("All", "All", "Remove use delay for everything.", false);
    public static ValueNumber settingDelay = new ValueNumber("Delay", "Delay", "Use delay ticks.", 0, 0, 4);

    @Override
    public void onSetting() {
        settingDelay.setEnabled(!settingAll.getValue());
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        boolean should = settingAll.getValue();
        if (!should && settingXP.getValue()) {
            ItemStack main = mc.player.getMainHandItem();
            ItemStack off = mc.player.getOffhandItem();
            should = main.is(Items.EXPERIENCE_BOTTLE) || off.is(Items.EXPERIENCE_BOTTLE);
        }
        if (!should) return;

        try {
            Field f = findField(mc.getClass(), "rightClickDelay");
            if (f != null) {
                f.setAccessible(true);
                int current = f.getInt(mc);
                int target = Math.max(0, settingDelay.getValue().intValue());
                if (current > target) {
                    f.setInt(mc, target);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static Field findField(Class<?> clazz, String name) {
        Class<?> c = clazz;
        while (c != null && c != Object.class) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            }
        }
        return null;
    }
}
