package rina.onepop.club.client.module.combat.critical;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.network.PacketUtil;

@Registry(name="Critical", tag="Critical", description="Critical hits.", category=ModuleCategory.COMBAT)
public class ModuleCritical extends Module {
    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Critical mode.", Mode.PACKET);

    private int cooldown = 0;

    public ModuleCritical() {
        this.registry(settingMode);
    }

    @Override
    public void onDisable() {
        cooldown = 0;
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (!mc.options.keyAttack.isDown()) return;
        if (mc.player.isInLava() || mc.player.isInWater() || mc.player.onClimbable() || mc.player.isPassenger()) return;
        if (!mc.player.onGround()) return;
        if (mc.player.getAttackStrengthScale(0.0f) < 0.9f) return;

        HitResult hit = mc.hitResult;
        if (!(hit instanceof EntityHitResult ehr)) return;
        if (!(ehr.getEntity() instanceof LivingEntity)) return;

        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();

        Mode mode = (Mode) settingMode.getValue();
        if (mode == Mode.PACKET) {
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.0625, z, false, false));
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y, z, false, false));
        } else if (mode == Mode.JUMP) {
            // Small legit-ish hop packets (no real jump to avoid rubberband in some cases)
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.42, z, false, false));
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.3332, z, false, false));
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.2468, z, false, false));
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y, z, false, false));
        } else { // LOWHOP
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.11, z, false, false));
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.1100013579, z, false, false));
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.0000013579, z, false, false));
        }

        cooldown = 2;
    }
}
