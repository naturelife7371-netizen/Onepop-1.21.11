package rina.onepop.club.client.module.player.elyraflight;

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

@Registry(name = "Elytra Flight", tag = "ElytraFlight", description = "A better fly to elytra.", category = ModuleCategory.PLAYER)
public class ModuleElytraFlight extends Module {

    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Elytra flight mode.", Mode.NORMAL);
    public static ValueEnum settingFly = new ValueEnum("Fly", "Fly", "Fly handling.", Fly.LEGIT);
    public static ValueNumber settingSpeed = new ValueNumber("Speed", "Speed", "Horizontal speed.", 1.6f, 0.1f, 5.0f);
    public static ValueNumber settingVertical = new ValueNumber("Vertical", "Vertical", "Vertical speed.", 0.8f, 0.0f, 3.0f);

    public ModuleElytraFlight() {
        this.registry(settingMode);
        this.registry(settingFly);
        this.registry(settingSpeed);
        this.registry(settingVertical);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        if (!ISLClass.mc.player.isFallFlying()) {
            this.status("NoElytra");
            return;
        }

        Mode mode = (Mode) settingMode.getValue();
        Fly fly = (Fly) settingFly.getValue();
        double speed = settingSpeed.getValue().doubleValue();
        double vspeed = settingVertical.getValue().doubleValue();

        if (mode == Mode.STATIC) {
            speed *= 0.7D;
            vspeed *= 0.7D;
        }

        double forward = (ISLClass.mc.options.keyUp.isDown() ? 1 : 0) - (ISLClass.mc.options.keyDown.isDown() ? 1 : 0);
        double strafe = (ISLClass.mc.options.keyLeft.isDown() ? 1 : 0) - (ISLClass.mc.options.keyRight.isDown() ? 1 : 0);
        float yaw = ISLClass.mc.player.getYRot();

        double x = 0.0D;
        double z = 0.0D;
        if (forward != 0.0D || strafe != 0.0D) {
            double rad = Math.toRadians(yaw);
            x = forward * -Math.sin(rad) * speed + strafe * Math.cos(rad) * speed;
            z = forward * Math.cos(rad) * speed + strafe * Math.sin(rad) * speed;
        } else if (fly != Fly.NONE) {
            // keep some glide momentum
            Vec3 m = ISLClass.mc.player.getDeltaMovement();
            x = m.x;
            z = m.z;
        }

        double y = ISLClass.mc.player.getDeltaMovement().y;
        if (ISLClass.mc.options.keyJump.isDown()) y = vspeed;
        else if (ISLClass.mc.options.keyShift.isDown()) y = -vspeed;
        else if (mode == Mode.STATIC) y = 0.0D;
        else y = Math.max(y, -0.02D); // gentle glide

        // Avoid insane values
        x = clamp(x, -5.0D, 5.0D);
        z = clamp(z, -5.0D, 5.0D);
        y = clamp(y, -3.0D, 3.0D);

        ISLClass.mc.player.setDeltaMovement(x, y, z);
        this.status(mode.name() + "/" + fly.name());
    }

    private double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
