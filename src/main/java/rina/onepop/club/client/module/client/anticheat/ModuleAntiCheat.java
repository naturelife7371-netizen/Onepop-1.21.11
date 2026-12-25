package rina.onepop.club.client.module.client.anticheat;

import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.ISLClass;

/**
 * @author smwwrina
 * @since 27/02/2021 at 16:19
 **/
@Registry(name = "Anti-Cheat", tag = "AntiCheat", description = "Enable if you know what anti-cheat is on.", category = ModuleCategory.CLIENT)
public class ModuleAntiCheat extends Module {
    public static ModuleAntiCheat INSTANCE;

    public static ValueBoolean settingNewerVersionAC = new ValueBoolean("Newer 1.13+ Version", "Newer1.13+Version", "Make all client works with new version", false);
    public static ValueEnum settingType = new ValueEnum("Type", "Type", "Type of anti-cheat.", Type.NCP);

    public ModuleAntiCheat() {
        INSTANCE = this;
    }

    public static float getRange() {
        float range = 4.5f;
        try {
            final Type type = (Type)(Object) settingType.getValue();
            if (type == Type.NCP) {
                range = 4.3f;
            } else if (type == Type.VANILLA) {
                range = 4.5f;
            }
        } catch (Throwable ignored) {
        }
        return range;
    }
}
