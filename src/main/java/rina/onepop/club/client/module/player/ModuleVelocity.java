package rina.onepop.club.client.module.player;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.network.PacketEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

@Registry(name = "Velocity", tag = "Velocity", description = "Cancel entity velocity.", category = ModuleCategory.PLAYER)
public class ModuleVelocity extends Module {
    public static ModuleVelocity INSTANCE;
    public static ValueNumber settingHorizontal = new ValueNumber("Horizontal", "Horizontal", "Horizontal %", 0, 0, 100);
    public static ValueNumber settingVertical = new ValueNumber("Vertical", "Vertical", "Vertical %", 0, 0, 100);
    public static ValueBoolean settingGrim = new ValueBoolean("Grim", "Grim", "Grim mode", false);

    public ModuleVelocity(){ INSTANCE = this; }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || mc.player == null) return;
        if (settingGrim.getValue() && mc.player.hurtTime > 0) {
            double h = settingHorizontal.getValue().doubleValue() / 100.0;
            double v = settingVertical.getValue().doubleValue() / 100.0;
            Vec3 m = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(m.x * h, m.y * v, m.z * h);
        }
    }

    @Listener
    public void onPacketReceive(PacketEvent.Receive event) {
        if (NullUtil.isPlayerWorld() || mc.player == null) return;
        if (event.getPacket() instanceof ClientboundSetEntityMotionPacket p) {
            try {
                if (p.getId() != mc.player.getId()) return;
            } catch (Throwable ignored) { return; }
            float h = settingHorizontal.getValue().floatValue() / 100f;
            float v = settingVertical.getValue().floatValue() / 100f;
            if (h == 0f && v == 0f) {
                event.setCanceled(true);
            }
            // partial scaling would require packet rewrite; keep simple/reliable
        }
    }
}
