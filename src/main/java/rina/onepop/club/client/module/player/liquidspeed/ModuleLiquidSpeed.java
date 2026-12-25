package rina.onepop.club.client.module.player.liquidspeed;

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

@Registry(name = "Liquid Speed", tag = "LiquidSpeed", description = "Improves your movements in water/lava.", category = ModuleCategory.PLAYER)
public class ModuleLiquidSpeed extends Module {

    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Liquid speed mode.", Mode.BOOST);
    public static ValueNumber settingSpeed = new ValueNumber("Speed", "Speed", "Movement speed.", 0.4f, 0.1f, 2.0f);
    public static ValueNumber settingVertical = new ValueNumber("Vertical", "Vertical", "Vertical boost when jumping/sneaking in liquid.", 0.1f, 0.0f, 1.0f);

    public ModuleLiquidSpeed() {
        this.registry(settingMode);
        this.registry(settingSpeed);
        this.registry(settingVertical);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        if (!ISLClass.mc.player.isInWater() && !ISLClass.mc.player.isInLava()) {
            this.status("Idle");
            return;
        }

        Mode mode = (Mode) settingMode.getValue();
        double speed = settingSpeed.getValue().doubleValue();
        if (mode == Mode.STATIC) {
            speed *= 0.6D;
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
        }

        double y = ISLClass.mc.player.getDeltaMovement().y;
        double v = settingVertical.getValue().doubleValue();
        if (ISLClass.mc.options.keyJump.isDown()) y = v;
        else if (ISLClass.mc.options.keyShift.isDown()) y = -v;
        else if (mode == Mode.BOOST) y = Math.max(y, 0.02D);

        ISLClass.mc.player.setDeltaMovement(x, y, z);
        this.status(mode.name());
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
