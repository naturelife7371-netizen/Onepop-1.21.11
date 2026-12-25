package rina.onepop.club.client.module.render;

import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffects;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;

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

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        try { if (settingNausea.getValue()) mc.player.removeEffect(MobEffects.NAUSEA); } catch (Throwable ignored) {}
        try { if (settingBlindness.getValue()) mc.player.removeEffect(MobEffects.BLINDNESS); } catch (Throwable ignored) {}
        try { if (settingDarkness.getValue()) mc.player.removeEffect(MobEffects.DARKNESS); } catch (Throwable ignored) {}
        try {
            if (settingWeather.getValue()) {
                mc.level.setRainLevel(0f);
                mc.level.setThunderLevel(0f);
            }
        } catch (Throwable ignored) {}
    }
}
