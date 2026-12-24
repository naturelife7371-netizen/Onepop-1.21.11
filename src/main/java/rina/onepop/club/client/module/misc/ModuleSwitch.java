package rina.onepop.club.client.module.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.InteractionHand;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.util.client.NullUtil;

@Registry(name = "Switch", tag = "Switch", description = "Switch hands to server.", category = ModuleCategory.MISC)
public class ModuleSwitch extends Module {

    @Override
    public void onEnable() {
        if (NullUtil.isPlayerWorld()) {
            this.setDisabled();
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        try {
            if (mc.player != null && mc.getConnection() != null) {
                // server-side swap
                mc.getConnection().send(new ServerboundPlayerActionPacket(
                        ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND,
                        BlockPos.ZERO,
                        Direction.DOWN
                ));

                // client-side visual/sync
                net.minecraft.world.item.ItemStack main = mc.player.getMainHandItem();
                net.minecraft.world.item.ItemStack off = mc.player.getOffhandItem();
                mc.player.setItemInHand(InteractionHand.MAIN_HAND, off);
                mc.player.setItemInHand(InteractionHand.OFF_HAND, main);
            }
        } catch (Throwable ignored) {
        }

        // one-shot module
        this.setDisabled();
    }
}
