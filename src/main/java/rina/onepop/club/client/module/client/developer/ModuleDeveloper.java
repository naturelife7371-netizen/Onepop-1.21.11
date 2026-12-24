package rina.onepop.club.client.module.client.developer;

import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

@Registry(name = "Developer", tag = "Developer", description = "Developer mode.", category = ModuleCategory.CLIENT)
public class ModuleDeveloper extends Module {
    public static ModuleDeveloper INSTANCE;

    public static ValueBoolean settingVerbose = new ValueBoolean("Verbose", "Verbose", "Enable verbose developer logging behavior.", false);

    public ModuleDeveloper() {
        INSTANCE = this;
    }

    public void onUpdate() {
        if (!settingVerbose.getValue() || NullUtil.isPlayerWorld()) {
            return;
        }
        // Safe no-op tick hook for developer diagnostics toggles.
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
