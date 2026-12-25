package rina.onepop.club.client.module.player.straferewrite;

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

@Registry(name = "Strafe Rewrite", tag = "StrafeRewrite", description = "Make your strafing better.", category = ModuleCategory.PLAYER)
public class ModuleStrafeRewrite extends Module {

    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Strafe mode.", Mode.HOP);
    public static ValueEnum settingCalculate = new ValueEnum("Calculate", "Calculate", "Calculation mode.", CalculateMode.MINIMAL);
    public static ValueEnum settingBoost = new ValueEnum("Boost", "Boost", "Boost mode.", Boost.OFF);
    public static ValueNumber settingSpeed = new ValueNumber("Speed", "Speed", "Base speed.", 0.28f, 0.1f, 1.0f);
    public static ValueBoolean settingAutoJump = new ValueBoolean("Auto Jump", "AutoJump", "Automatically jump when moving on ground.", true);

    public ModuleStrafeRewrite() {
        this.registry(settingMode);
        this.registry(settingCalculate);
        this.registry(settingBoost);
        this.registry(settingSpeed);
        this.registry(settingAutoJump);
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
        this.status(((Mode) settingMode.getValue()).name());
        if (!moving) {
            Vec3 m = ISLClass.mc.player.getDeltaMovement();
            ISLClass.mc.player.setDeltaMovement(0.0D, m.y, 0.0D);
            return;
        }

        double speed = settingSpeed.getValue().doubleValue();
        if (settingCalculate.getValue() == CalculateMode.LARGE) speed *= 1.2D;
        if (settingBoost.getValue() == Boost.HERMES) speed *= 1.1D;
        if (settingBoost.getValue() == Boost.CONTROL) speed *= 1.05D;

        Mode mode = (Mode) settingMode.getValue();
        if (ISLClass.mc.player.onGround()) {
            if (mode == Mode.HOP && (settingAutoJump.getValue() || ISLClass.mc.options.keyJump.isDown())) {
                ISLClass.mc.player.jumpFromGround();
            } else if (mode == Mode.CROUCH && ISLClass.mc.options.keyShift.isDown()) {
                speed *= 0.8D;
            } else if (mode == Mode.LEGIT && ISLClass.mc.options.keyJump.isDown()) {
                ISLClass.mc.player.jumpFromGround();
            }
        }

        strafe(speed);
    }

    private boolean isMoving() {
        return ISLClass.mc.player.zza != 0.0f || ISLClass.mc.player.xxa != 0.0f
                || ISLClass.mc.options.keyUp.isDown() || ISLClass.mc.options.keyDown.isDown()
                || ISLClass.mc.options.keyLeft.isDown() || ISLClass.mc.options.keyRight.isDown();
    }

    private void strafe(double speed) {
        double forward = (ISLClass.mc.options.keyUp.isDown() ? 1 : 0) - (ISLClass.mc.options.keyDown.isDown() ? 1 : 0);
        double strafe = (ISLClass.mc.options.keyLeft.isDown() ? 1 : 0) - (ISLClass.mc.options.keyRight.isDown() ? 1 : 0);
        if (forward == 0 && strafe == 0) {
            forward = ISLClass.mc.player.zza;
            strafe = ISLClass.mc.player.xxa;
        }
        if (forward == 0 && strafe == 0) return;

        float yaw = ISLClass.mc.player.getYRot();
        if (forward != 0) {
            if (strafe > 0) yaw += (forward > 0 ? -45 : 45);
            else if (strafe < 0) yaw += (forward > 0 ? 45 : -45);
            strafe = 0;
            forward = forward > 0 ? 1 : -1;
        } else {
            strafe = strafe > 0 ? 1 : -1;
        }

        double rad = Math.toRadians(yaw);
        double x = forward * -Math.sin(rad) * speed + strafe * Math.cos(rad) * speed;
        double z = forward * Math.cos(rad) * speed + strafe * Math.sin(rad) * speed;
        Vec3 m = ISLClass.mc.player.getDeltaMovement();
        ISLClass.mc.player.setDeltaMovement(x, m.y, z);
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
