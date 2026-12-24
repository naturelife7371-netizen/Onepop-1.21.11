package rina.onepop.club.client.module.misc.armoralert;

import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueNumber;

@Registry(name = "Armor Alert", tag = "ArmorAlert", description = "Alerts you when armor is low.", category = ModuleCategory.MISC)
public class ModuleArmorAlert extends Module {
    public static ValueNumber settingDurability = new ValueNumber("Durability","Durability","", 20, 1, 100);
    public void onUpdate() {}
}
