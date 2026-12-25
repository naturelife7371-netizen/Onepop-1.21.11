package rina.onepop.club.client.module.combat;

import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;

@Registry(name = "Auto City Mine", tag = "AutoCityMine", description = "Automatically mines enemy city.", category = ModuleCategory.COMBAT)
public class ModuleAutoCityMine extends Module {
    public void onUpdate() {}
}
