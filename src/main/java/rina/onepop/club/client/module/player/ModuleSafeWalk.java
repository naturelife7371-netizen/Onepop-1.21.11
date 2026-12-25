package rina.onepop.club.client.module.player;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.util.client.NullUtil;

import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;
@Registry(name = "Safe Walk", tag = "SafeWalk", description = "Sneak on normal speed.", category = ModuleCategory.PLAYER)
public class ModuleSafeWalk extends Module {
    public static ModuleSafeWalk INSTANCE;

    public ModuleSafeWalk() {
        INSTANCE = this;
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null || ISLClass.mc.level == null) {
            return;
        }

        if (!ISLClass.mc.player.onGround()) {
            this.status("Air");
            return;
        }

        double dx = ISLClass.mc.player.getDeltaMovement().x;
        double dz = ISLClass.mc.player.getDeltaMovement().z;
        double dy = ISLClass.mc.player.getDeltaMovement().y;
        double margin = 0.05D;

        // Nudge movement away from edges by clamping against unsupported steps.
        AABB bb = ISLClass.mc.player.getBoundingBox();
        if (dx != 0.0D && !hasSupport(bb.move(dx, -1.0D, 0.0D))) {
            while (dx != 0.0D && !hasSupport(bb.move(dx, -1.0D, 0.0D))) {
                if (dx > 0 && dx < margin) { dx = 0; break; }
                if (dx < 0 && dx > -margin) { dx = 0; break; }
                dx += dx > 0 ? -margin : margin;
            }
        }
        if (dz != 0.0D && !hasSupport(bb.move(0.0D, -1.0D, dz))) {
            while (dz != 0.0D && !hasSupport(bb.move(0.0D, -1.0D, dz))) {
                if (dz > 0 && dz < margin) { dz = 0; break; }
                if (dz < 0 && dz > -margin) { dz = 0; break; }
                dz += dz > 0 ? -margin : margin;
            }
        }
        if (dx != 0.0D && dz != 0.0D && !hasSupport(bb.move(dx, -1.0D, dz))) {
            while (dx != 0.0D && dz != 0.0D && !hasSupport(bb.move(dx, -1.0D, dz))) {
                if (Math.abs(dx) < margin) { dx = 0; }
                else { dx += dx > 0 ? -margin : margin; }
                if (Math.abs(dz) < margin) { dz = 0; }
                else { dz += dz > 0 ? -margin : margin; }
            }
        }

        if (dx != ISLClass.mc.player.getDeltaMovement().x || dz != ISLClass.mc.player.getDeltaMovement().z) {
            ISLClass.mc.player.setDeltaMovement(dx, dy, dz);
            this.status("Edge");
        } else {
            this.status("Safe");
        }
    }

    private boolean hasSupport(AABB bb) {
        if (ISLClass.mc.level == null) return false;
        int minX = (int) Math.floor(bb.minX);
        int maxX = (int) Math.floor(bb.maxX - 1.0E-4D);
        int minY = (int) Math.floor(bb.minY);
        int maxY = (int) Math.floor(bb.maxY - 1.0E-4D);
        int minZ = (int) Math.floor(bb.minZ);
        int maxZ = (int) Math.floor(bb.maxZ - 1.0E-4D);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = ISLClass.mc.level.getBlockState(pos);
                    if (!state.getCollisionShape(ISLClass.mc.level, pos).isEmpty()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
