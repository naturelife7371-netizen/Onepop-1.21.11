package rina.onepop.club.client.module.render.esp;

import net.minecraft.world.level.block.entity.BlockEntity;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @author SrRina
 * @since 15/05/2021 at 17:09
 *
 * Credit for Seth also, because I used his util getColor() from Seppuku Client.
 *
 **/
@Registry(name = "Storage ESP", tag = "StorageESP", description = "Render storages close of you.", category = ModuleCategory.RENDER)
public class ModuleStorageESP extends Module {
    /* Misc. */
    public static ValueBoolean settingChunk = new ValueBoolean("Chunk", "Chunk", "Render all in chunk.", false);
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Range for esp.", 500, 0, 1000);

    // Colors.
    public static ValueColor settingEnchest = new ValueColor("Enchest", "Enchest", "Set color for enchest.", true, new Color(255, 0, 255, 100));
    public static ValueColor settingChest = new ValueColor("Chest", "Chest", "Sets chest color.", true, new Color(255, 255, 0, 100));
    public static ValueColor settingRandom = new ValueColor("Random", "Random", "Furnaces, droppers, dispensers...", true, new Color(190, 190, 190, 100));
    public static ValueBoolean settingShulker = new ValueBoolean("Shulker", "Shulker", "Shulkers.", true);
    public static ValueNumber settingShulkerAlpha = new ValueNumber("Shulker Alpha", "ShulkerAlpha", "Sets alpha color.", 100, 0, 255);

    public static ValueNumber settingLineAlpha = new ValueNumber("Line Alpha", "LineAlpha", "Sets line alpha.", 255, 0, 255);
    public static ValueNumber settingLineSize = new ValueNumber("Line Size", "LineSize", "Sets line size.", 1f, 1f, 5f);

    private final List<BlockEntity> renderList = new ArrayList<>();

    @Override
    public void onSetting() {
        settingRange.setEnabled(!settingChunk.getValue());
        settingShulkerAlpha.setEnabled(settingShulker.getValue());
    }

    @Override
    public void onRender3D() {
        if (NullUtil.isPlayerWorld()) {
            return;
        }
        // Minimal stub: old 1.12 tile-entity rendering removed for 1.21.11 compile.
    }

    @Listener
    public void onClientTickEvent(ClientTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }
        this.renderList.clear();
        // Minimal stub: 1.12 loadedBlockEntityList/tile classes not portable.
    }
}
