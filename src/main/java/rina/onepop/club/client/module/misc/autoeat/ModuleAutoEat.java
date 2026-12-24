package rina.onepop.club.client.module.misc.autoeat;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
@Registry(name = "Auto-Eat", tag = "AutoEat", description = "Find an food in hot bar if is hunger and automatically eat.", category = ModuleCategory.MISC)
public class ModuleAutoEat extends Module { public ModuleAutoEat(){} }
