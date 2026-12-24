package rina.onepop.club.client.module.combat;

import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;

@Registry(name = "Obsidian Place", tag = "ObsidianPlace", description = "Automatically places obsidian to target.", category = ModuleCategory.COMBAT)
public class ModuleObsidianPlace extends Module {
    public void onUpdate() {}
}
