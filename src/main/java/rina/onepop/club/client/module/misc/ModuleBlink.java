package rina.onepop.club.client.module.misc;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
@Registry(name = "Blink", tag = "Blink", description = "Cancels packets then sends on disable.", category = ModuleCategory.MISC)
public class ModuleBlink extends Module { public ModuleBlink(){} }
