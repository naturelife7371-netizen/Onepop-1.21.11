package rina.onepop.club.client.module.player;

import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.util.client.NullUtil;

@Registry(name = "Air Jump", tag = "AirJump", description = "Jump at air!", category = ModuleCategory.PLAYER)
public class ModuleAirJump extends Module {
    public ModuleAirJump() {}

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        if (ISLClass.mc.options.keyJump.isDown()) {
            ISLClass.mc.player.setOnGround(true);
            ISLClass.mc.player.fallDistance = 0.0f;
        }
    }
}
