package rina.onepop.club.client.module.combat;

import net.minecraft.world.item.BowItem;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.core.BlockPos;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * @author SrRina
 * @since 04/10/2021 at 22:19
 **/
@Registry(name = "Fast Bow", tag = "FastBow", description = "Fast bow.", category = ModuleCategory.COMBAT)
public class ModuleFastBow extends Module {
    public static ValueNumber settingStage = new ValueNumber("Stage", "Stage", "Stage for release arrow.", 3, 1, 6);

    @Listener
    public void onClientTickEvent(ClientTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        if ((mc.player.inventory.getCurrentItem().getItem() instanceof BowItem && mc.player.isUsingItem() && mc.player.getTicksUsingItem() >= settingStage.getValue().intValue())) {
            mc.player.connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, mc.player.getDirection(), 0));
            mc.player.connection.send(new ServerboundUseItemPacket(mc.player.getUsedItemHand(), 0, mc.player.getYRot(), mc.player.getXRot()));
            mc.player.stopUsingItem();
        }
    }
}
