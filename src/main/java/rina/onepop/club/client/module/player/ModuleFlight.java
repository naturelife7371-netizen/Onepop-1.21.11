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
@Registry(name = "Flight", tag = "Flight", description = "Make you fly diff.", category = ModuleCategory.PLAYER)
public class ModuleFlight extends Module {
    public static ValueNumber settingSpeed = new ValueNumber("Speed", "Speed", "Flight speed.", 1.0f, 0.1f, 10.0f);

    public ModuleFlight() {
        this.registry(settingSpeed);
    }

    @Override
    public void onEnable() {
        if (ISLClass.mc.player == null) return;
        ISLClass.mc.player.getAbilities().mayfly = true;
        ISLClass.mc.player.getAbilities().flying = true;
        ISLClass.mc.player.setOnGround(false);
    }

    @Override
    public void onDisable() {
        if (ISLClass.mc.player == null) return;
        boolean creative = ISLClass.mc.player.isCreative() || ISLClass.mc.player.isSpectator();
        ISLClass.mc.player.getAbilities().mayfly = creative;
        ISLClass.mc.player.getAbilities().flying = creative && ISLClass.mc.player.getAbilities().flying;
        ISLClass.mc.player.setDeltaMovement(Vec3.ZERO);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        float speed = settingSpeed.getValue().floatValue() * 0.2f;
        ISLClass.mc.player.getAbilities().mayfly = true;
        ISLClass.mc.player.getAbilities().flying = true;
        ISLClass.mc.player.fallDistance = 0.0f;

        double y = 0.0D;
        if (ISLClass.mc.options.keyJump.isDown()) y += speed;
        if (ISLClass.mc.options.keyShift.isDown()) y -= speed;

        double forward = ISLClass.mc.player.zza;
        double strafe = ISLClass.mc.player.xxa;
        float yaw = ISLClass.mc.player.getYRot();
        double x = 0.0D;
        double z = 0.0D;

        if (forward != 0.0D || strafe != 0.0D) {
            double rad = Math.toRadians(yaw);
            x = (forward * -Math.sin(rad) + strafe * Math.cos(rad)) * speed * 3.0D;
            z = (forward * Math.cos(rad) + strafe * Math.sin(rad)) * speed * 3.0D;
        }

        ISLClass.mc.player.setDeltaMovement(x, y, z);
        this.status(String.format("%.1f", settingSpeed.getValue().floatValue()));
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}

