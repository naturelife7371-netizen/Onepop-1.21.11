package rina.onepop.club.client.module.misc;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.entity.Dimension;
import rina.onepop.club.api.util.entity.PlayerUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import me.rina.turok.util.TurokTick;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * @author SrRina
 * @since 02/02/2021 at 00:07
 **/
@Registry(name = "Auto-Respawn", tag = "AutoRespawn", description = "Automatically respawn after you die.", category = ModuleCategory.MISC)
public class ModuleAutoRespawn extends Module {
    /* Misc. */
    public static ValueNumber settingDelay = new ValueNumber("Delay", "Delay", "The seconds delay for respawn.", 0, 0, 10);
    public static ValueBoolean settingDeathPosition = new ValueBoolean("Death Position", "DeathPosition", "Notify your last position before you die.", true);
    public static ValueBoolean settingSync = new ValueBoolean("Sync", "Sync", "Respawn only if death GUI screen is shown.", true);

    private boolean hasSentMessage;
    private final TurokTick tick = new TurokTick();

    @Override
    public void onSetting() {
        settingSync.setEnabled(false);
    }

    @Listener
    public void onListen(RunTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        boolean flag = mc.screen instanceof DeathScreen;

        if (flag) {
            if (this.tick.isPassedMS(settingDelay.getValue().floatValue() * 1000)) {
                this.doRequest();
            }
        } else {
            this.hasSentMessage = true;
            this.tick.reset();
        }
    }

    public void doRequest() {
        if (settingDeathPosition.getValue()) {
            double[] pos = PlayerUtil.getPos();
            String position = "[" + ((int) pos[0]) + ", " + ((int) pos[1]) + ", " + ((int) pos[2]) + "]";
            if (this.hasSentMessage) {
                this.print("You died at " + this.getColorBasedDimension() + position);
                this.hasSentMessage = false;
            }
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.respawn();
        }
    }

    public ChatFormatting getColorBasedDimension() {
        Dimension dimension = PlayerUtil.getCurrentDimension();
        switch (dimension) {
            case NETHER: return ChatFormatting.RED;
            case END: return ChatFormatting.DARK_PURPLE;
            default: return ChatFormatting.GREEN;
        }
    }
}
