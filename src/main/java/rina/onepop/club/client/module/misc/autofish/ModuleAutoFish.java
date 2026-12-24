package rina.onepop.club.client.module.misc.autofish;

import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;

@Registry(name = "Auto Fish", tag = "AutoFish", description = "Automatically fishes.", category = ModuleCategory.MISC)
public class ModuleAutoFish extends Module {
    public void onUpdate() {}
}
