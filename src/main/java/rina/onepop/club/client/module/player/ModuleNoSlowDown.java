package rina.onepop.club.client.module.player;

import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.util.client.NullUtil;

@Registry(name = "No Slow Down", tag = "NoSlowDown", description = "No slow down module.", category = ModuleCategory.PLAYER)
public class ModuleNoSlowDown extends Module {
    public ModuleNoSlowDown() {}

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        // Best-effort: when using an item, keep horizontal momentum from being overly reduced.
        if (ISLClass.mc.player.isUsingItem() && !ISLClass.mc.player.isPassenger()) {
            double mul = 1.2D;
            var motion = ISLClass.mc.player.getDeltaMovement();
            double speed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            if (speed > 0.0D && speed < 0.15D) {
                ISLClass.mc.player.setDeltaMovement(motion.x * mul, motion.y, motion.z * mul);
            }
            this.status("Using");
        } else {
            this.status("Idle");
        }
    }
}
