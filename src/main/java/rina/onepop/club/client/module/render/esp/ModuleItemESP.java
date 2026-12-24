package rina.onepop.club.client.module.render.esp;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.core.BlockPos;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.module.render.esp.impl.ModeRender;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.awt.*;
import java.util.HashSet;
import java.util.Set;

/**
 * @author SrRina
 * @since 19/07/2021 at 19:09
 **/
@Registry(name = "Item ESP", tag = "ItemESP", description = "ESP item.", category = ModuleCategory.RENDER)
public class ModuleItemESP extends Module {
    // Misc.
    public static ValueBoolean settingChunk = new ValueBoolean("Chunk", "Chunk", "Render everything on chunk.", false);
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Sets range.", 50, 1, 500);

    public static ValueColor settingColor = new ValueColor("Color", "Color", "Sets color of render.", Color.WHITE);
    public static ValueNumber settingLineSize = new ValueNumber("Line Size", "LineSize", "Sets line size.", 1.0f, 1f, 3.0f);
    public static ValueNumber settingLineAlpha = new ValueNumber("Line Alpha", "LineAlpha", "Sets line alpha color.", 255, 0, 255);

    public static ValueBoolean settingFullBlock = new ValueBoolean("Full Block", "FullBlock", "Render full block.", false);
    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Mode for render.", ModeRender.TOUCH);

    private final Set<ItemEntity> itemSet = new HashSet<>();
    private final Set<BlockPos> itemPosition = new HashSet<>();

    @Override
    public void onSetting() {
        settingColor.setEnabled(settingMode.getValue() != ModeRender.MINECRAFT);
        settingLineSize.setEnabled(settingMode.getValue() != ModeRender.MINECRAFT);
        settingLineAlpha.setEnabled(settingMode.getValue() != ModeRender.MINECRAFT);
        settingFullBlock.setEnabled(settingMode.getValue() == ModeRender.TOUCH);

        settingRange.setEnabled(!settingChunk.getValue());
    }

    @Override
    public void onRender3D() {
        if (NullUtil.isPlayerWorld() || mc.level == null || mc.player == null) {
            return;
        }

        // Render pipeline utilities are stubbed in this port; keep safe tracking logic.
        // (Boxes would be drawn here when RenderUtil/Cube implementations are available.)
        this.status(this.itemSet.size() + "i");
    }

    @Listener
    public void onTick(RunTickEvent event) {
        if (NullUtil.isPlayerWorld() || mc.level == null || mc.player == null) {
            this.itemSet.clear();
            this.itemPosition.clear();
            return;
        }

        this.itemSet.clear();
        this.itemPosition.clear();

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof ItemEntity item)) continue;
            if (!settingChunk.getValue() && mc.player.distanceTo(item) > settingRange.getValue().floatValue()) continue;
            this.itemSet.add(item);
            this.itemPosition.add(item.blockPosition());
        }
    }
}
