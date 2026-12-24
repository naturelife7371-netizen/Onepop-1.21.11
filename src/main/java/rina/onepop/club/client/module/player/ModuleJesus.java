package rina.onepop.club.client.module.player;

import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.util.client.NullUtil;

@Registry(name = "Jesus", tag = "Jesus", description = "Make you walks on water/lava. Deprecated...", category = ModuleCategory.PLAYER)
public class ModuleJesus extends Module {
    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        if (ISLClass.mc.player.isInLava() || ISLClass.mc.player.isInWater()) {
            Vec3 vel = ISLClass.mc.player.getDeltaMovement();
            double y = ISLClass.mc.options.keyJump.isDown() ? 0.12D : 0.02D;
            if (ISLClass.mc.player.horizontalCollision) {
                y = 0.2D;
            }
            ISLClass.mc.player.setDeltaMovement(vel.x, y, vel.z);
            ISLClass.mc.player.fallDistance = 0.0f;
            this.status("Liquid");
        } else {
            this.status("Idle");
        }
    }
}
