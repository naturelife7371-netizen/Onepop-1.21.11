package rina.onepop.club.client.module.misc.middleclick;

import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;

@Registry(name = "Middle Click", tag = "MiddleClick", description = "Middle click action.", category = ModuleCategory.MISC)
public class ModuleMiddleClick extends Module {
    public void onUpdate() {}
}
