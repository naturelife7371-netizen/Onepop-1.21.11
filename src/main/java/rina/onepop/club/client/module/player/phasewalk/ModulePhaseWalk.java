package rina.onepop.club.client.module.player.phasewalk;

import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

@Registry(name = "Phase Walk", tag = "PhaseWalk", description = "Phase whilst walking!", category = ModuleCategory.PLAYER)
public class ModulePhaseWalk extends Module {

    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Phase mode.", Mode.SMOOTH);
    public static ValueNumber settingSpeed = new ValueNumber("Speed", "Speed", "Phase speed.", 0.2f, 0.05f, 1.0f);

    public ModulePhaseWalk() {
        this.registry(settingMode);
        this.registry(settingSpeed);
    }

    @Override
    public void onDisable() {
        if (ISLClass.mc.player != null) {
            ISLClass.mc.player.noPhysics = false;
        }
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        Mode mode = (Mode) settingMode.getValue();
        this.status(mode.name());

        ISLClass.mc.player.noPhysics = true;
        ISLClass.mc.player.fallDistance = 0.0f;
        ISLClass.mc.player.setOnGround(true);

        double speed = settingSpeed.getValue().doubleValue();
        if (mode == Mode.CLIP) speed *= 0.5D;

        double forward = (ISLClass.mc.options.keyUp.isDown() ? 1 : 0) - (ISLClass.mc.options.keyDown.isDown() ? 1 : 0);
        double strafe = (ISLClass.mc.options.keyLeft.isDown() ? 1 : 0) - (ISLClass.mc.options.keyRight.isDown() ? 1 : 0);
        float yaw = ISLClass.mc.player.getYRot();

        double x = 0.0D;
        double z = 0.0D;
        if (forward != 0.0D || strafe != 0.0D) {
            double rad = Math.toRadians(yaw);
            x = forward * -Math.sin(rad) * speed + strafe * Math.cos(rad) * speed;
            z = forward * Math.cos(rad) * speed + strafe * Math.sin(rad) * speed;
        }

        double y = 0.0D;
        if (ISLClass.mc.options.keyJump.isDown()) y = speed * 0.5D;
        else if (ISLClass.mc.options.keyShift.isDown()) y = -speed * 0.5D;

        if (mode == Mode.CLIP && (forward != 0.0D || strafe != 0.0D) && ISLClass.mc.player.horizontalCollision) {
            // small clip forward into wall
            ISLClass.mc.player.setPos(ISLClass.mc.player.getX() + x, ISLClass.mc.player.getY() + y, ISLClass.mc.player.getZ() + z);
            ISLClass.mc.player.setDeltaMovement(0.0D, 0.0D, 0.0D);
        } else {
            ISLClass.mc.player.setDeltaMovement(x, y, z);
        }
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
