package rina.onepop.club.client.module.player;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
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
@Registry(name = "Web", tag = "Web", description = "Special module for webs!", category = ModuleCategory.PLAYER)
public class ModuleWeb extends Module {
    public static ValueNumber settingSpeed = new ValueNumber("Speed", "Speed", "Upward speed while in web.", 0.2f, 0.05f, 1.0f);

    public ModuleWeb() {
        this.registry(settingSpeed);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null || ISLClass.mc.level == null) {
            return;
        }

        BlockPos pos = ISLClass.mc.player.blockPosition();
        BlockState state = ISLClass.mc.level.getBlockState(pos);
        boolean inWeb = state.is(Blocks.COBWEB);
        if (!inWeb) {
            // also check feet/eye area roughly
            BlockState inside = ISLClass.mc.level.getBlockState(BlockPos.containing(ISLClass.mc.player.getX(), ISLClass.mc.player.getY() + 0.1D, ISLClass.mc.player.getZ()));
            inWeb = inside.is(Blocks.COBWEB);
        }

        if (inWeb) {
            Vec3 vel = ISLClass.mc.player.getDeltaMovement();
            double y = ISLClass.mc.options.keyShift.isDown() ? -settingSpeed.getValue().doubleValue() : settingSpeed.getValue().doubleValue();
            ISLClass.mc.player.setDeltaMovement(vel.x * 1.1D, y, vel.z * 1.1D);
            ISLClass.mc.player.fallDistance = 0.0f;
            this.status("Web");
        } else {
            this.status("Idle");
        }
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
