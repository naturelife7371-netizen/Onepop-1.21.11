package rina.onepop.club.client.module.player;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;

import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;
@Registry(name = "Hole Pusher", tag = "HolePusher", description = "Get pushed by a close hole.", category = ModuleCategory.PLAYER)
public class ModuleHolePusher extends Module {
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Range to search for holes.", 3.0f, 1.0f, 6.0f);
    public static ValueNumber settingSpeed = new ValueNumber("Speed", "Speed", "Push speed.", 0.1f, 0.01f, 0.5f);

    public ModuleHolePusher() {
        this.registry(settingRange);
        this.registry(settingSpeed);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null || ISLClass.mc.level == null) {
            return;
        }

        if (!ISLClass.mc.player.onGround()) {
            this.status("Air");
            return;
        }

        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        int range = (int) Math.ceil(settingRange.getValue().doubleValue());
        BlockPos playerPos = ISLClass.mc.player.blockPosition();

        for (int x = -range; x <= range; x++) {
            for (int z = -range; z <= range; z++) {
                for (int y = -1; y <= 1; y++) {
                    BlockPos pos = playerPos.offset(x, y, z);
                    if (!isHole(pos)) continue;
                    double dist = ISLClass.mc.player.position().distanceTo(Vec3.atCenterOf(pos));
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = pos;
                    }
                }
            }
        }

        if (best != null && bestDist > 0.3D) {
            Vec3 center = Vec3.atCenterOf(best);
            Vec3 player = ISLClass.mc.player.position();
            Vec3 dir = new Vec3(center.x - player.x, 0.0D, center.z - player.z);
            double len = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
            if (len > 0.0001D) {
                double speed = settingSpeed.getValue().doubleValue();
                Vec3 motion = ISLClass.mc.player.getDeltaMovement();
                ISLClass.mc.player.setDeltaMovement(motion.x + (dir.x / len) * speed, motion.y, motion.z + (dir.z / len) * speed);
                this.status("Push");
                return;
            }
        }

        this.status("Idle");
    }

    private boolean isHole(BlockPos pos) {
        if (ISLClass.mc.level == null) return false;
        if (!isAir(pos) || !isAir(pos.above())) return false;
        if (!isSolid(pos.below())) return false;
        return isSolid(pos.north()) && isSolid(pos.south()) && isSolid(pos.east()) && isSolid(pos.west());
    }

    private boolean isAir(BlockPos pos) {
        BlockState state = ISLClass.mc.level.getBlockState(pos);
        return state.getCollisionShape(ISLClass.mc.level, pos).isEmpty();
    }

    private boolean isSolid(BlockPos pos) {
        BlockState state = ISLClass.mc.level.getBlockState(pos);
        return !state.getCollisionShape(ISLClass.mc.level, pos).isEmpty();
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
