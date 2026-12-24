package rina.onepop.club.client.module.render;

import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

@Registry(name = "Auto-Crystal Render", tag = "AutoCrystalRender", description = "Better renders.", category = ModuleCategory.RENDER)
public class ModuleAutoCrystalRender extends Module {
    public static ValueBoolean settingScale = new ValueBoolean("Scale", "Scale", "Enable custom scale flag.", true);
    public static ValueNumber settingScaleValue = new ValueNumber("Scale Value", "ScaleValue", "Scale value placeholder.", 1.0f, 0.1f, 2.0f);

    @Listener
    public void onUpdate(ClientTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }
        this.status(settingScale.getValue() ? String.format("%.2f", settingScaleValue.getValue().floatValue()) : "off");
    }
}
