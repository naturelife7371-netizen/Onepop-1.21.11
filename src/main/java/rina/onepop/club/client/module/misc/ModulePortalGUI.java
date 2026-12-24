package rina.onepop.club.client.module.misc;

import net.minecraft.client.Minecraft;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.lang.reflect.Field;

@Registry(name = "Portal GUI", tag = "PortalGUI", description = "Allows open guis while in portal.", category = ModuleCategory.MISC)
public class ModulePortalGUI extends Module {

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // Best effort without mixins: clear portal effect state so portal doesn't block/overlay as aggressively.
        setFloatField(mc.player, "portalEffectIntensity", 0.0f);
        setFloatField(mc.player, "oPortalEffectIntensity", 0.0f);
        setBooleanField(mc.player, "isInsidePortal", false);

        // Older mappings fallback names
        setFloatField(mc.player, "portalTime", 0.0f);
        setFloatField(mc.player, "oPortalTime", 0.0f);
        setIntField(mc.player, "portalCooldown", 0);
    }

    private static void setFloatField(Object target, String name, float value) {
        try {
            Field f = findField(target.getClass(), name);
            if (f != null && (f.getType() == float.class || f.getType() == Float.class)) {
                f.setAccessible(true);
                f.setFloat(target, value);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void setIntField(Object target, String name, int value) {
        try {
            Field f = findField(target.getClass(), name);
            if (f != null && (f.getType() == int.class || f.getType() == Integer.class)) {
                f.setAccessible(true);
                f.setInt(target, value);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void setBooleanField(Object target, String name, boolean value) {
        try {
            Field f = findField(target.getClass(), name);
            if (f != null && (f.getType() == boolean.class || f.getType() == Boolean.class)) {
                f.setAccessible(true);
                f.setBoolean(target, value);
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
