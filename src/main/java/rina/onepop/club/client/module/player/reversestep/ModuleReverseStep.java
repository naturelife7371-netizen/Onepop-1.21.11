package rina.onepop.club.client.module.player.reversestep;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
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

@Registry(name = "Reverse Step", tag = "ReverseStep", description = "Step down blocks.", category = ModuleCategory.PLAYER)
public class ModuleReverseStep extends Module {

    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Reverse step mode.", Mode.NORMAL);
    public static ValueNumber settingHeight = new ValueNumber("Height", "Height", "Maximum fall pull distance.", 2.0f, 0.5f, 4.0f);

    public ModuleReverseStep() {
        this.registry(settingMode);
        this.registry(settingHeight);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null || ISLClass.mc.level == null) {
            return;
        }

        this.status(this.settingMode.getValue().name());

        if (ISLClass.mc.player.isInWater() || ISLClass.mc.player.isInLava() || ISLClass.mc.player.onClimbable()
                || ISLClass.mc.player.isFallFlying() || ISLClass.mc.player.getAbilities().flying) {
            return;
        }

        if (!ISLClass.mc.player.onGround() || ISLClass.mc.player.getDeltaMovement().y > 0.0D) {
            return;
        }

        if (ISLClass.mc.options.keyJump.isDown()) {
            return;
        }

        double maxDrop = settingHeight.getValue().doubleValue();
        if (!hasGroundBelow(maxDrop)) {
            return;
        }

        // Don't pull if already stepping down a slab-like small drop naturally.
        BlockPos below = BlockPos.containing(ISLClass.mc.player.getX(), ISLClass.mc.player.getY() - 0.1D, ISLClass.mc.player.getZ());
        BlockState belowState = ISLClass.mc.level.getBlockState(below);
        boolean directlySupported = !belowState.getCollisionShape(ISLClass.mc.level, below).isEmpty();
        if (directlySupported) {
            return;
        }

        Mode mode = (Mode) settingMode.getValue();
        double pull;
        switch (mode) {
            case SMOOTH:
                pull = -0.6D;
                break;
            case BYPASS:
                pull = -Math.max(0.8D, Math.min(maxDrop, 2.5D));
                break;
            case NORMAL:
            default:
                pull = -1.0D;
                break;
        }

        Vec3 motion = ISLClass.mc.player.getDeltaMovement();
        ISLClass.mc.player.setDeltaMovement(motion.x, Math.min(motion.y, pull), motion.z);
    }

    private boolean hasGroundBelow(double maxDrop) {
        double startY = ISLClass.mc.player.getY() - 0.1D;
        int minY = (int) Math.floor(startY - maxDrop);
        int start = (int) Math.floor(startY);
        for (int y = start; y >= minY; y--) {
            BlockPos pos = new BlockPos((int) Math.floor(ISLClass.mc.player.getX()), y, (int) Math.floor(ISLClass.mc.player.getZ()));
            BlockState state = ISLClass.mc.level.getBlockState(pos);
            if (!state.getCollisionShape(ISLClass.mc.level, pos).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
