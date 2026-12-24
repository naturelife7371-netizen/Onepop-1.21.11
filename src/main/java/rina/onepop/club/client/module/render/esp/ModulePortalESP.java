package rina.onepop.club.client.module.render.esp;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.render.RenderUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.awt.*;
import java.util.HashSet;
import java.util.Set;

@Registry(name = "Portal ESP", tag = "PortalESP", description = "Render portals close of you.", category = ModuleCategory.RENDER)
public class ModulePortalESP extends Module {
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Scan range.", 16, 4, 64);
    public static ValueColor settingColor = new ValueColor("Color", "Color", "Sets color.", new Color(120, 0, 255, 90));
    public static ValueNumber settingLineAlpha = new ValueNumber("Line Alpha", "LineAlpha", "Sets line alpha.", 255, 0, 255);
    public static ValueNumber settingLineSize = new ValueNumber("Line Size", "LineSize", "Sets line size.", 1.0f, 1f, 3f);

    private final Set<BlockPos> portals = new HashSet<>();

    @Listener
    public void onUpdate(ClientTickEvent event) {
        this.portals.clear();
        if (NullUtil.isPlayerWorld() || mc.player == null || mc.level == null) {
            this.status("0");
            return;
        }

        final int range = settingRange.getValue().intValue();
        final BlockPos base = mc.player.blockPosition();
        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    BlockPos pos = base.offset(x, y, z);
                    BlockState state = mc.level.getBlockState(pos);
                    if (state == null) continue;
                    if (state.is(Blocks.NETHER_PORTAL) || state.is(Blocks.END_PORTAL) || state.is(Blocks.END_PORTAL_FRAME) || state.is(Blocks.END_GATEWAY)) {
                        this.portals.add(pos.immutable());
                    }
                }
            }
        }

        this.status(String.valueOf(this.portals.size()));
    }

    @Override
    public void onRender3D() {
        if (NullUtil.isPlayerWorld() || mc.player == null || mc.level == null) return;

        for (BlockPos pos : new HashSet<>(this.portals)) {
            if (pos == null) continue;
            RenderUtil.drawSolidBlock(camera, pos.getX(), pos.getY(), pos.getZ(), 1, 1, 1, settingColor.getColor());
            RenderUtil.drawOutlineBlock(camera, pos.getX(), pos.getY(), pos.getZ(), 1, 1, 1, settingLineSize.getValue().floatValue(), settingColor.getColor(settingLineAlpha.getValue().intValue()));
        }
    }
}
