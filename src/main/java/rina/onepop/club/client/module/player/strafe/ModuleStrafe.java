package rina.onepop.club.client.module.player.strafe;

import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

@Registry(name = "Strafe", tag = "Strafe", description = "Allows you control air movement.", category = ModuleCategory.PLAYER)
public class ModuleStrafe extends Module {

    public static ValueEnum settingSpeedMode = new ValueEnum("Speed Mode", "SpeedMode", "Speed mode.", SpeedMode.NONE);
    public static ValueEnum settingJumpMode = new ValueEnum("Jump Mode", "JumpMode", "Jump mode.", JumpMode.AUTO);
    public static ValueNumber settingSpeed = new ValueNumber("Speed", "Speed", "Ground/air speed.", 0.28f, 0.1f, 1.0f);
    public static ValueBoolean settingOnlyMove = new ValueBoolean("Only Move", "OnlyMove", "Only strafe when moving.", true);

    public ModuleStrafe() {
        this.registry(settingSpeedMode);
        this.registry(settingJumpMode);
        this.registry(settingSpeed);
        this.registry(settingOnlyMove);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        if (ISLClass.mc.player.isInWater() || ISLClass.mc.player.isInLava() || ISLClass.mc.player.onClimbable() || ISLClass.mc.player.isFallFlying()) {
            this.status("Ignored");
            return;
        }

        boolean moving = isMoving();
        if (settingOnlyMove.getValue() && !moving) {
            this.status("Idle");
            return;
        }

        float speed = settingSpeed.getValue().floatValue();
        if (settingSpeedMode.getValue() == SpeedMode.FLAG) {
            speed *= 1.15f;
        }

        if (ISLClass.mc.player.onGround() && moving) {
            if (settingJumpMode.getValue() == JumpMode.AUTO || ISLClass.mc.options.keyJump.isDown()) {
                ISLClass.mc.player.jumpFromGround();
            }
        }

        applyStrafe(speed);
        this.status(settingJumpMode.getValue().name());
    }

    private boolean isMoving() {
        return ISLClass.mc.player.zza != 0.0f || ISLClass.mc.player.xxa != 0.0f
                || ISLClass.mc.options.keyUp.isDown() || ISLClass.mc.options.keyDown.isDown()
                || ISLClass.mc.options.keyLeft.isDown() || ISLClass.mc.options.keyRight.isDown();
    }

    private void applyStrafe(double speed) {
        double forward = ISLClass.mc.player.zza;
        double strafe = ISLClass.mc.player.xxa;
        float yaw = ISLClass.mc.player.getYRot();

        if (forward == 0.0D && strafe == 0.0D) {
            // still allow key-based motion
            forward = (ISLClass.mc.options.keyUp.isDown() ? 1 : 0) - (ISLClass.mc.options.keyDown.isDown() ? 1 : 0);
            strafe = (ISLClass.mc.options.keyLeft.isDown() ? 1 : 0) - (ISLClass.mc.options.keyRight.isDown() ? 1 : 0);
        }

        if (forward == 0.0D && strafe == 0.0D) {
            Vec3 m = ISLClass.mc.player.getDeltaMovement();
            ISLClass.mc.player.setDeltaMovement(0.0D, m.y, 0.0D);
            return;
        }

        if (forward != 0.0D) {
            if (strafe > 0.0D) {
                yaw += (forward > 0.0D ? -45 : 45);
            } else if (strafe < 0.0D) {
                yaw += (forward > 0.0D ? 45 : -45);
            }
            strafe = 0.0D;
            if (forward > 0.0D) forward = 1.0D;
            else if (forward < 0.0D) forward = -1.0D;
        }

        double rad = Math.toRadians(yaw);
        double x = forward * -Math.sin(rad) * speed + strafe * Math.cos(rad) * speed;
        double z = forward * Math.cos(rad) * speed + strafe * Math.sin(rad) * speed;
        Vec3 motion = ISLClass.mc.player.getDeltaMovement();
        ISLClass.mc.player.setDeltaMovement(x, motion.y, z);
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
