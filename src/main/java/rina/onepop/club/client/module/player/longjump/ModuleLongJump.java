package rina.onepop.club.client.module.player.longjump;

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

@Registry(name = "Long Jump", tag = "LongJump", description = "Uses damage to long jump.", category = ModuleCategory.PLAYER)
public class ModuleLongJump extends Module {

    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Long jump mode.", Mode.MOTION);
    public static ValueEnum settingCalculate = new ValueEnum("Calculate", "Calculate", "Calculation mode.", CalculateMode.BASE);
    public static ValueNumber settingSpeed = new ValueNumber("Speed", "Speed", "Horizontal boost speed.", 1.2f, 0.2f, 5.0f);
    public static ValueNumber settingY = new ValueNumber("Y", "Y", "Vertical boost.", 0.42f, 0.1f, 1.5f);
    public static ValueBoolean settingAutoDisable = new ValueBoolean("Auto Disable", "AutoDisable", "Disable after jump.", true);

    private boolean jumped;

    public ModuleLongJump() {
        this.registry(settingMode);
        this.registry(settingCalculate);
        this.registry(settingSpeed);
        this.registry(settingY);
        this.registry(settingAutoDisable);
    }

    @Override
    public void onEnable() {
        this.jumped = false;
    }

    @Override
    public void onDisable() {
        this.jumped = false;
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            this.setDisabled();
            return;
        }

        if (ISLClass.mc.player.isInWater() || ISLClass.mc.player.isInLava() || ISLClass.mc.player.onClimbable() || ISLClass.mc.player.isFallFlying()) {
            this.status("Ignored");
            if (settingAutoDisable.getValue()) this.setDisabled();
            return;
        }

        Mode mode = (Mode) settingMode.getValue();
        double speed = settingSpeed.getValue().doubleValue();
        if (settingCalculate.getValue() == CalculateMode.AIR) {
            speed *= 0.85D;
        }

        if (!this.jumped) {
            if (!ISLClass.mc.player.onGround() && mode == Mode.MOTION) {
                this.status("WaitGround");
                return;
            }

            double[] dir = moveDir(Math.max(0.1D, speed));
            double y = settingY.getValue().doubleValue();
            if (mode == Mode.INSTANT) {
                // stronger immediate burst
                ISLClass.mc.player.setDeltaMovement(dir[0] * 1.4D, y, dir[1] * 1.4D);
            } else {
                if (ISLClass.mc.player.onGround()) {
                    ISLClass.mc.player.jumpFromGround();
                }
                ISLClass.mc.player.setDeltaMovement(dir[0], y, dir[1]);
            }
            this.jumped = true;
            this.status("Jumped");
            return;
        }

        // after jump: keep a bit of horizontal momentum
        if (this.jumped && !ISLClass.mc.player.onGround()) {
            Vec3 m = ISLClass.mc.player.getDeltaMovement();
            double horiz = Math.sqrt(m.x * m.x + m.z * m.z);
            double target = Math.max(horiz, speed * 0.35D);
            double[] dir = moveDir(target);
            if (Math.abs(dir[0]) > 0.0001D || Math.abs(dir[1]) > 0.0001D) {
                ISLClass.mc.player.setDeltaMovement(dir[0], m.y, dir[1]);
            }
            this.status("Air");
        }

        if (this.jumped && settingAutoDisable.getValue() && ISLClass.mc.player.onGround()) {
            this.setDisabled();
        }
    }

    private double[] moveDir(double speed) {
        float forward = ISLClass.mc.player.zza;
        float strafe = ISLClass.mc.player.xxa;
        float yaw = ISLClass.mc.player.getYRot();

        // fallback to key input
        if (forward == 0.0f && strafe == 0.0f) {
            forward = (ISLClass.mc.options.keyUp.isDown() ? 1 : 0) - (ISLClass.mc.options.keyDown.isDown() ? 1 : 0);
            strafe = (ISLClass.mc.options.keyLeft.isDown() ? 1 : 0) - (ISLClass.mc.options.keyRight.isDown() ? 1 : 0);
            if (forward == 0 && strafe == 0) {
                forward = 1; // default forward
            }
        }

        if (forward != 0.0f) {
            if (strafe > 0.0f) yaw += (forward > 0.0f ? -45 : 45);
            else if (strafe < 0.0f) yaw += (forward > 0.0f ? 45 : -45);
            strafe = 0.0f;
            forward = forward > 0.0f ? 1.0f : -1.0f;
        }

        double rad = Math.toRadians(yaw);
        double x = forward * -Math.sin(rad) * speed + strafe * Math.cos(rad) * speed;
        double z = forward * Math.cos(rad) * speed + strafe * Math.sin(rad) * speed;
        return new double[]{x, z};
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
