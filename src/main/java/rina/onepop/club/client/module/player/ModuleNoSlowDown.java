package rina.onepop.club.client.module.player;

import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * @author SrRina
 * @since 24/02/2021 at 16:01
 **/
@Registry(name = "No Slow Down", tag = "NoSlowDown", description = "No slow down module.", category = ModuleCategory.PLAYER)
public class ModuleNoSlowDown extends Module {
    public static ValueBoolean settingStrict = new ValueBoolean("Strict", "Strict", "Strict option.", false);

    @Listener
    public void onTick(ClientTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        if (mc.player.isUsingItem() && !mc.player.isPassenger()) {
            if (settingStrict.getValue()) {
                mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY));
                mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));
            } else {
                mc.player.input.leftImpulse *= 5f;
                mc.player.input.forwardImpulse *= 5f;
            }
        }
    }
}
