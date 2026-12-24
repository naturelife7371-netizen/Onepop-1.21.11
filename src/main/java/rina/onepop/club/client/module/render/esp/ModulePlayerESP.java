package rina.onepop.club.client.module.render.esp;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.render.RenderModelEvent;
import rina.onepop.club.client.module.render.esp.impl.Mode;
import rina.onepop.club.client.module.render.esp.impl.Type;
import rina.onepop.club.client.module.render.esp.process.ProcessESP;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.awt.*;

/**
 * @author SrRina
 * @since 11/07/2021 at 00:30
 **/
@Registry(name = "Player ESP", tag = "PlayerESP", description = "Chams!", category = ModuleCategory.RENDER)
public class ModulePlayerESP extends Module {
    public static ValueColor settingPlayer = new ValueColor("Player", "Player", "Set color and enable.", true, new Color(0, 190, 255, 100));
    public static ValueBoolean settingSelf = new ValueBoolean("Self", "Self", "Render local player.", false);
    public static ValueBoolean settingFrustumNoRender = new ValueBoolean("Frustum No Render", "FrustumNoRender", "Disable ESP on frustum area!", true);
    public static ValueEnum settingLineType = new ValueEnum("Line Type", "LineType", "Sets line type.", Type.SOFT);
    public static ValueNumber settingScale = new ValueNumber("Scale", "Scale", "Scale of entity.", 1000, 0, 2000);
    public static ValueNumber settingOffsetY = new ValueNumber("Offset Y", "OffsetY", "Offset space for Y", 0, -2000, 2000);
    public static ValueEnum settingRenderMode = new ValueEnum("Render Mode", "RenderMode", "Type of render.", Mode.SMOOTH);

    public static ValueNumber settingAlpha = new ValueNumber("Alpha", "Alpha", "Sets alpha value.", 100, 0, 255);
    public static ValueNumber settingLineSize = new ValueNumber("Line Size", "LineSize", "Sets line size.", 1f, 1f, 5f);

    @Override
    public void onSetting() {
        settingAlpha.setEnabled(settingRenderMode.getValue() == Mode.SKIN || settingRenderMode.getValue() == Mode.OUTLINE);
        settingLineSize.setEnabled(settingRenderMode.getValue() == Mode.SMOOTH || settingRenderMode.getValue() == Mode.OUTLINE);
    }

    @Listener
    public void onRenderModel(RenderModelEvent event) {
        if (NullUtil.isPlayerWorld() || event == null || event.getEntity() == null) {
            return;
        }

        final Entity entity = event.getEntity();
        if (!(entity instanceof Player)) {
            return;
        }

        if (entity == ISLClass.mc.player && !settingSelf.getValue()) {
            return;
        }

        if (!settingPlayer.getValue()) {
            return;
        }

        event.setCanceled(true);
        ProcessESP.entityESP(event, settingScale.getValue().floatValue(), settingOffsetY.getValue().floatValue(), settingAlpha.getValue().intValue(), settingLineSize.getValue().floatValue(), settingLineType.getValue() != Type.WIRE, !settingFrustumNoRender.getValue(), settingPlayer, (Mode) settingRenderMode.getValue());
    }
}
