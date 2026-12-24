package rina.onepop.club.client.module.render.esp;

import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;

@Registry(name = "Void ESP", tag = "VoidESP", description = "Highlights void holes.", category = ModuleCategory.RENDER)
public class ModuleVoidESP extends Module {
    public void onUpdate() {}
}
