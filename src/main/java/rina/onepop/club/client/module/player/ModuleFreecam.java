package rina.onepop.club.client.module.player;

import net.minecraft.client.KeyMapping;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.entity.PlayerMoveEvent;
import rina.onepop.club.client.event.network.PacketEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import rina.onepop.club.client.event.client.RunTickEvent;
@Registry(name = "Freecam", tag = "Freecam", description = "Cancel your server movements and fly client.", category = ModuleCategory.PLAYER)
public class ModuleFreecam extends Module {
    public static ValueNumber settingSpeed = new ValueNumber("Speed", "Speed", "Speed fly.", 50, 0, 100);
    public static ValueBoolean settingRotate = new ValueBoolean("Rotate", "Rotate", "Enable rotation for you watch your player rotating at freecam.", true);
    public static ValueBoolean settingRotateHead = new ValueBoolean("Rotate Head", "RotateHead", "Enable head rotate to your main player at freecam.", true);
    public static ValueBoolean settingMoveDirection = new ValueBoolean("Move Direction", "MoveDirection", "Moves y by direction pitch/looking.", false);

    

    public ModuleFreecam() {
        this.registry(settingSpeed);
        this.registry(settingRotate);
        this.registry(settingRotateHead);
        this.registry(settingMoveDirection);
    }

private double startX;
    private double startY;
    private double startZ;
    private float startYaw;
    private float startPitch;
    private boolean wasFlying;
    private boolean wasMayfly;

    @Override
    public void onShutdown() {
        this.setDisabled();
    }

    @Override
    public void onEnable() {
        if (ISLClass.mc.player == null) return;
        this.startX = ISLClass.mc.player.getX();
        this.startY = ISLClass.mc.player.getY();
        this.startZ = ISLClass.mc.player.getZ();
        this.startYaw = ISLClass.mc.player.getYRot();
        this.startPitch = ISLClass.mc.player.getXRot();
        this.wasFlying = ISLClass.mc.player.getAbilities().flying;
        this.wasMayfly = ISLClass.mc.player.getAbilities().mayfly;
        ISLClass.mc.player.getAbilities().mayfly = true;
        ISLClass.mc.player.getAbilities().flying = true;
        ISLClass.mc.player.noPhysics = true;
    }

    @Override
    public void onDisable() {
        if (ISLClass.mc.player == null) return;
        ISLClass.mc.player.noPhysics = false;
        boolean creative = ISLClass.mc.player.isCreative() || ISLClass.mc.player.isSpectator();
        ISLClass.mc.player.getAbilities().mayfly = creative || this.wasMayfly;
        ISLClass.mc.player.getAbilities().flying = creative ? this.wasFlying : false;
        ISLClass.mc.player.setDeltaMovement(Vec3.ZERO);
        // Return local camera/player to original position (server stayed there due to packet cancel).
        ISLClass.mc.player.setPos(this.startX, this.startY, this.startZ);
        ISLClass.mc.player.setYRot(this.startYaw);
        ISLClass.mc.player.setXRot(this.startPitch);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        ISLClass.mc.player.noPhysics = true;
        ISLClass.mc.player.getAbilities().mayfly = true;
        ISLClass.mc.player.getAbilities().flying = true;
        ISLClass.mc.player.fallDistance = 0.0f;

        double speed = Math.max(0.05D, settingSpeed.getValue().doubleValue() / 100.0D);
        double y = 0.0D;
        if (ISLClass.mc.options.keyJump.isDown()) y += speed;
        if (ISLClass.mc.options.keyShift.isDown()) y -= speed;

        double forward = 0.0D;
        double strafe = 0.0D;
        if (ISLClass.mc.options.keyUp.isDown()) forward += 1.0D;
        if (ISLClass.mc.options.keyDown.isDown()) forward -= 1.0D;
        if (ISLClass.mc.options.keyLeft.isDown()) strafe += 1.0D;
        if (ISLClass.mc.options.keyRight.isDown()) strafe -= 1.0D;

        double x = 0.0D;
        double z = 0.0D;
        if (forward != 0.0D || strafe != 0.0D) {
            float yaw = ISLClass.mc.player.getYRot();
            double rad = Math.toRadians(yaw);
            double nx = (forward * -Math.sin(rad) + strafe * Math.cos(rad));
            double nz = (forward * Math.cos(rad) + strafe * Math.sin(rad));
            double len = Math.sqrt(nx * nx + nz * nz);
            if (len > 0.0001D) {
                x = (nx / len) * speed;
                z = (nz / len) * speed;
            }
        }

        if (settingMoveDirection.getValue() && forward > 0.0D) {
            double pitchRad = Math.toRadians(ISLClass.mc.player.getXRot());
            y = -Math.sin(pitchRad) * speed;
        }

        ISLClass.mc.player.setDeltaMovement(x, y, z);
        this.status(String.format("%.2f", speed));
    }

    @Listener
    public void onListenEvent(PacketEvent.Send event) {
        if (event.getPacket() instanceof ServerboundMovePlayerPacket) {
            event.setCanceled(true);
        }
    }

    @Listener
    public void onListenPlayerMove(PlayerMoveEvent event) {
        if (ISLClass.mc.player != null) {
            ISLClass.mc.player.noPhysics = true;
        }
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
