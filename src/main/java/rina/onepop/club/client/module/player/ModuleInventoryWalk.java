package rina.onepop.club.client.module.player;

import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;

@Registry(name = "Inventory Walk", tag = "InventoryWalk", description = "Allows walk in any GUI.", category = ModuleCategory.PLAYER)
public class ModuleInventoryWalk extends Module {
    public void onUpdate() {}
}
