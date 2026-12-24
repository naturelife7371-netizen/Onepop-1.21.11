package rina.onepop.club.client.module.misc;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
@Registry(name = "Auto-Kill Message", tag = "AutoKillMessage", description = "Automatically send one message when you kill some player.", category = ModuleCategory.MISC)
public class ModuleAutoKillMessage extends Module { public ModuleAutoKillMessage(){} }
