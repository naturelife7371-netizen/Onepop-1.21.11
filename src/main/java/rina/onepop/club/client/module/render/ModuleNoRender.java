package rina.onepop.club.client.module.render;

import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffects;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Registry(name = "No Render", tag = "NoRender", description = "Prevents rendering of some things.", category = ModuleCategory.RENDER)
public class ModuleNoRender extends Module {
    public static ModuleNoRender INSTANCE;
    public static ValueBoolean settingNausea = new ValueBoolean("Nausea", "Nausea", "Remove nausea", true);
    public static ValueBoolean settingBlindness = new ValueBoolean("Blindness", "Blindness", "Remove blindness", true);
    public static ValueBoolean settingDarkness = new ValueBoolean("Darkness", "Darkness", "Remove darkness", true);
    public static ValueBoolean settingFire = new ValueBoolean("Fire", "Fire", "Hide fire overlay flag", true);
    public static ValueBoolean settingWeather = new ValueBoolean("Weather", "Weather", "Clear rain", true);
    public static ValueNumber settingTime = new ValueNumber("Time", "Time", "Client time (-1 disabled)", -1, -1, 24000);

    public ModuleNoRender(){ INSTANCE = this; }

    @Override
    public void onDisable() {
        // nothing to force-restore safely (weather/time are client-side transient)
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        try { if (settingNausea.getValue() && mc.player.hasEffect(MobEffects.NAUSEA)) mc.player.removeEffect(MobEffects.NAUSEA); } catch (Throwable ignored) {}
        try { if (settingBlindness.getValue() && mc.player.hasEffect(MobEffects.BLINDNESS)) mc.player.removeEffect(MobEffects.BLINDNESS); } catch (Throwable ignored) {}
        try { if (settingDarkness.getValue() && mc.player.hasEffect(MobEffects.DARKNESS)) mc.player.removeEffect(MobEffects.DARKNESS); } catch (Throwable ignored) {}

        try {
            if (settingWeather.getValue()) {
                mc.level.setRainLevel(0f);
                mc.level.setThunderLevel(0f);
            }
        } catch (Throwable ignored) {}

        try {
            if (settingFire.getValue()) {
                // best-effort: extinguish visual fire ticks
                mc.player.clearFire();
                // also try to zero remaining fire ticks via reflection
                Field f = findField(mc.player.getClass(), "remainingFireTicks");
                if (f != null) {
                    f.setAccessible(true);
                    if (f.getInt(mc.player) > 0) f.setInt(mc.player, 0);
                }
            }
        } catch (Throwable ignored) {}

        try {
            int time = settingTime.getValue().intValue();
            if (time >= 0) {
                // ClientLevel typically has setDayTime
                boolean set = false;
                try {
                    Method m = mc.level.getClass().getMethod("setDayTime", long.class);
                    m.invoke(mc.level, (long) time);
                    set = true;
                } catch (Throwable ignored) {}
                if (!set) {
                    try {
                        Method m = mc.level.getClass().getMethod("setGameTime", long.class);
                        m.invoke(mc.level, (long) time);
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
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
