package rina.onepop.club.client.module.player;

import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;

@Registry(name = "Velocity", tag = "Velocity", description = "No kinetic force for Minecraft.", category = ModuleCategory.PLAYER)
public class ModuleVelocity extends Module {

    public enum Mode {
        NORMAL,
        GRIM
    }

    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Velocity handling mode.", Mode.NORMAL);
    public static ValueNumber settingHorizontal = new ValueNumber("Horizontal", "Horizontal", "Horizontal knockback percent.", 0, 0, 100);
    public static ValueNumber settingVertical = new ValueNumber("Vertical", "Vertical", "Vertical knockback percent.", 0, 0, 100);

    private int lastHurtTime;

    public ModuleVelocity() {}

    @Override
    public void onDisable() {
        this.lastHurtTime = 0;
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            this.lastHurtTime = 0;
            return;
        }

        this.status(this.settingMode.getValue().name() + " " + settingHorizontal.getValue().intValue() + "%/" + settingVertical.getValue().intValue() + "%");

        int hurtTime = ISLClass.mc.player.hurtTime;
        if (hurtTime > 0 && hurtTime > this.lastHurtTime) {
            applyVelocity();
        }
        this.lastHurtTime = hurtTime;
    }

    private void applyVelocity() {
        if (ISLClass.mc.player == null) return;

        double h = settingHorizontal.getValue().doubleValue() / 100.0;
        double v = settingVertical.getValue().doubleValue() / 100.0;

        Vec3 motion = ISLClass.mc.player.getDeltaMovement();
        if (motion == null) return;

        if (this.settingMode.getValue() == Mode.GRIM) {
            // Grim-friendly: reduce horizontal knockback; avoid forcing vertical in air.
            double newY = motion.y;
            if (ISLClass.mc.player.onGround()) {
                newY = motion.y * v;
            }
            ISLClass.mc.player.setDeltaMovement(motion.x * h, newY, motion.z * h);
        } else {
            ISLClass.mc.player.setDeltaMovement(motion.x * h, motion.y * v, motion.z * h);
        }
    }
}
