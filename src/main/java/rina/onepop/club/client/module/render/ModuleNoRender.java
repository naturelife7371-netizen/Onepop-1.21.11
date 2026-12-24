package rina.onepop.club.client.module.render;

import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;

@Registry(name = "No Render", tag = "NoRender", description = "Prevents rendering of some things.", category = ModuleCategory.RENDER)
public class ModuleNoRender extends Module {
    public static ModuleNoRender INSTANCE;
    public ModuleNoRender(){ INSTANCE = this; }
    public void onUpdate() {}
}
