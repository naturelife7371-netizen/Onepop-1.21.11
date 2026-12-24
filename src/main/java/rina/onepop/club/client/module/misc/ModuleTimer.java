package rina.onepop.club.client.module.misc;

import net.minecraft.client.Minecraft;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Registry(name = "Timer", tag = "Timer", description = "Change all ticks in your Minecraft!", category = ModuleCategory.MISC)
public class ModuleTimer extends Module {
    /* Misc. */
    public static ValueNumber settingSpeed = new ValueNumber("Speed", "Speed", "Timer multiplier.", 1.2f, 0.1f, 20f);

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        applyTimer(getTargetMsPerTick());
    }

    @Override
    public void onDisable() {
        applyTimer(50.0f);
    }

    private float getTargetMsPerTick() {
        float speed = settingSpeed.getValue().floatValue();
        if (speed <= 0.0f) speed = 0.1f;
        return 50.0f / speed;
    }

    private void applyTimer(float msPerTick) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null) return;

            Object timer = null;
            try {
                Method m = mc.getClass().getMethod("getTimer");
                timer = m.invoke(mc);
            } catch (Throwable ignored) {
            }

            if (timer == null) {
                // try common field names
                for (String name : new String[]{"timer", "deltaTracker"}) {
                    Field f = findField(mc.getClass(), name);
                    if (f != null) {
                        f.setAccessible(true);
                        Object v = f.get(mc);
                        if (v != null) {
                            timer = v;
                            break;
                        }
                    }
                }
            }

            if (timer == null) return;

            // direct msPerTick field
            Field msField = findField(timer.getClass(), "msPerTick");
            if (msField != null) {
                msField.setAccessible(true);
                msField.setFloat(timer, msPerTick);
                return;
            }

            // some versions nest a timer object
            for (String name : new String[]{"timer", "delegate"}) {
                Field inner = findField(timer.getClass(), name);
                if (inner != null) {
                    inner.setAccessible(true);
                    Object innerObj = inner.get(timer);
                    if (innerObj != null) {
                        Field innerMs = findField(innerObj.getClass(), "msPerTick");
                        if (innerMs != null) {
                            innerMs.setAccessible(true);
                            innerMs.setFloat(innerObj, msPerTick);
                            return;
                        }
                    }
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
