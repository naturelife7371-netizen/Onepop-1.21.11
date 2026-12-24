package rina.onepop.club.client.module.misc.armoralert;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
@Registry(name = "Armor Alert", tag = "ArmorAlert", description = "Alerts if armor low durability.", category = ModuleCategory.MISC)
public class ModuleArmorAlert extends Module { public ModuleArmorAlert(){} }
