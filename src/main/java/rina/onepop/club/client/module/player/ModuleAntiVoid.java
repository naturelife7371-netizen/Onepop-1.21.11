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
@Registry(name = "Anti-Void", tag = "AntiVoid", description = "Prevents fall from void.", category = ModuleCategory.PLAYER)
public class ModuleAntiVoid extends Module {
    public static ValueNumber settingHeight = new ValueNumber("Height", "Height", "Y level to trigger void protection.", 0, -64, 128);

    public ModuleAntiVoid() {
        this.registry(settingHeight);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        double triggerY = settingHeight.getValue().doubleValue();
        if (ISLClass.mc.player.getY() <= triggerY && ISLClass.mc.player.getDeltaMovement().y < 0.0D) {
            Vec3 motion = ISLClass.mc.player.getDeltaMovement();
            ISLClass.mc.player.setDeltaMovement(motion.x, 0.42D, motion.z);
            ISLClass.mc.player.fallDistance = 0.0f;
            this.status("Saved");
        } else {
            this.status(String.valueOf((int) triggerY));
        }
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
