package rina.onepop.club.client.module.render.esp;

import net.minecraft.world.level.block.entity.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.render.RenderUtil;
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
        if (NullUtil.isPlayerWorld() || mc.level == null || mc.player == null) {
            return;
        }

        float line = settingLineSize.getValue().floatValue();
        int lineAlpha = settingLineAlpha.getValue().intValue();
        int count = 0;
        for (BlockEntity be : new ArrayList<>(this.renderList)) {
            if (be == null) continue;
            BlockPos pos = be.getBlockPos();
            if (pos == null) continue;
            Color color = getColor(be);
            if (color == null) continue;
            try {
                RenderUtil.drawSolidBlock(camera, pos, color);
                RenderUtil.drawOutlineBlock(camera, pos, line, new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, lineAlpha))));
                count++;
            } catch (Throwable ignored) {
            }
        }
        this.status(String.valueOf(count));
    }

    @Listener
    public void onClientTickEvent(ClientTickEvent event) {
        if (NullUtil.isPlayerWorld() || mc.level == null || mc.player == null) {
            this.renderList.clear();
            this.status("0");
            return;
        }

        this.renderList.clear();
        final int range = settingChunk.getValue() ? 64 : Math.min(settingRange.getValue().intValue(), 64);
        final var base = mc.player.blockPosition();

        for (int x = -range; x <= range; x += 2) {
            for (int y = -16; y <= 16; y += 2) {
                for (int z = -range; z <= range; z += 2) {
                    final var pos = base.offset(x, y, z);
                    final BlockEntity be = mc.level.getBlockEntity(pos);
                    if (be == null) continue;
                    if (getColor(be) == null) continue;
                    if (!settingChunk.getValue() && pos.distToCenterSqr(mc.player.getX(), mc.player.getY(), mc.player.getZ()) > (double) range * range) continue;
                    this.renderList.add(be);
                }
            }
        }

        this.status(String.valueOf(this.renderList.size()));
    }

    private Color getColor(BlockEntity be) {
        if (be instanceof EnderChestBlockEntity && settingEnchest.getValue()) {
            return settingEnchest.getColor();
        }
        if ((be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity) && settingChest.getValue()) {
            return settingChest.getColor();
        }
        if (be instanceof ShulkerBoxBlockEntity && settingShulker.getValue()) {
            Color c = new Color(255, 120, 200, settingShulkerAlpha.getValue().intValue());
            return c;
        }
        if ((be instanceof FurnaceBlockEntity || be instanceof DispenserBlockEntity || be instanceof HopperBlockEntity || be instanceof BlastFurnaceBlockEntity || be instanceof SmokerBlockEntity || be instanceof BrewingStandBlockEntity) && settingRandom.getValue()) {
            return settingRandom.getColor();
        }
        return null;
    }
}
