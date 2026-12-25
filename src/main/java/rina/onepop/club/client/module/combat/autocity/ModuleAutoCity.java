package rina.onepop.club.client.module.combat.autocity;

import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;

@Registry(name = "Auto City", tag = "AutoCity", description = "Automatically break blocks to city target.", category = ModuleCategory.COMBAT)
public class ModuleAutoCity extends Module {
    public void onUpdate() {}
}
