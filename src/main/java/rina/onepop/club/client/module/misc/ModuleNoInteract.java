package rina.onepop.club.client.module.misc;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
@Registry(name = "No Interact", tag = "NoInteract", description = "Prevents click on blocks!", category = ModuleCategory.MISC)
public class ModuleNoInteract extends Module { public ModuleNoInteract(){} }
