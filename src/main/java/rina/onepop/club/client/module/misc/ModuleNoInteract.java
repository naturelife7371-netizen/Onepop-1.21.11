package rina.onepop.club.client.module.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.network.PacketEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

@Registry(name = "No Interact", tag = "NoInteract", description = "Prevents click on blocks!", category = ModuleCategory.MISC)
public class ModuleNoInteract extends Module {
    /* Filters */
    public static ValueBoolean settingContainers = new ValueBoolean("Containers", "Containers", "Block container interactions (chests, shulkers, furnaces, hoppers, anvils, crafting).", true);
    public static ValueBoolean settingBeds = new ValueBoolean("Beds", "Beds", "Block bed interactions.", true);
    public static ValueBoolean settingDoors = new ValueBoolean("Doors", "Doors", "Block doors/trapdoors/gates.", false);

    @Listener
    public void onPacketSend(PacketEvent.Send event) {
        if (!(event.getPacket() instanceof ServerboundUseItemOnPacket)) return;
        if (NullUtil.isPlayerWorld()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) return;

        Block block = mc.level.getBlockState(blockHit.getBlockPos()).getBlock();
        boolean blockIt = false;

        if (settingContainers.getValue()) {
            BlockEntity be = mc.level.getBlockEntity(blockHit.getBlockPos());
            if (be != null || block instanceof EnderChestBlock || block instanceof AnvilBlock || block instanceof CraftingTableBlock
                    || block instanceof FurnaceBlock || block instanceof HopperBlock || block instanceof ShulkerBoxBlock || block instanceof NoteBlock) {
                // avoid blocking normal block placement context? this only triggers on use-on-block packet
                blockIt = true;
            }
        }

        if (!blockIt && settingBeds.getValue() && block instanceof BedBlock) {
            blockIt = true;
        }

        if (!blockIt && settingDoors.getValue() && (block instanceof DoorBlock || block instanceof TrapDoorBlock || block instanceof FenceGateBlock)) {
            blockIt = true;
        }

        if (blockIt) {
            event.setCanceled(true);
        }
    }
}
