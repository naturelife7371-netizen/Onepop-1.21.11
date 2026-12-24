package rina.onepop.club.client.module.client.developer;

import me.rina.turok.util.TurokTick;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueString;

@Registry(name = "Developer", tag = "Developer", description = "Developer mode.", category = ModuleCategory.CLIENT)
public class ModuleDeveloper extends Module  {
}
