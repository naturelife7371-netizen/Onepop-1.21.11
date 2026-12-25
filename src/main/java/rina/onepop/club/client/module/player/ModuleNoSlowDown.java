package rina.onepop.club.client.module.player;

import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.util.client.NullUtil;

import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;
@Registry(name = "No Slow Down", tag = "NoSlowDown", description = "No slow down module.", category = ModuleCategory.PLAYER)
public class ModuleNoSlowDown extends Module {
    public ModuleNoSlowDown() {}

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        // Best-effort: when using an item, keep horizontal momentum from being overly reduced.
        if (ISLClass.mc.player.isUsingItem() && !ISLClass.mc.player.isPassenger()) {
            if (ISLClass.mc.player.isSprinting() == false && (ISLClass.mc.player.zza > 0 || ISLClass.mc.player.xxa != 0)) {
                // don't force sprint if eating might conflict badly, but helps keep speed
                // ISLClass.mc.player.setSprinting(true);
            }
            var motion = ISLClass.mc.player.getDeltaMovement();
            double speed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            if (speed > 0.0D && speed < 0.15D) {
                double mul = 1.25D;
                ISLClass.mc.player.setDeltaMovement(motion.x * mul, motion.y, motion.z * mul);
            } else if (speed > 0.0D) {
                // small nudge to counter slowdown
                double mul = 1.05D;
                ISLClass.mc.player.setDeltaMovement(motion.x * mul, motion.y, motion.z * mul);
            }
            this.status("Using");
        } else {
            this.status("Idle");
        }
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
