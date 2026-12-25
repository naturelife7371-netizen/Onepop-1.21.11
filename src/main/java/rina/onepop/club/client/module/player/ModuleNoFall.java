package rina.onepop.club.client.module.player;

import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;

import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;
@Registry(name = "No Fall", tag = "NoFall", description = "Prevent fall.", category = ModuleCategory.PLAYER)
public class ModuleNoFall extends Module {
    public static ValueNumber settingDistance = new ValueNumber("Distance", "Distance", "Fall distance before handling.", 2.5f, 1.0f, 10.0f);

    public ModuleNoFall() {
        this.registry(settingDistance);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        if (ISLClass.mc.player.fallDistance >= settingDistance.getValue().floatValue()) {
            // Best-effort without packet mappings: dampen fall and reset distance.
            Vec3 motion = ISLClass.mc.player.getDeltaMovement();
            if (motion.y < -0.08D) {
                ISLClass.mc.player.setDeltaMovement(motion.x, -0.08D, motion.z);
            }
            ISLClass.mc.player.fallDistance = 0.0f;
            ISLClass.mc.player.setOnGround(true);
            this.status("Protect");
        } else {
            this.status("Idle");
        }
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
