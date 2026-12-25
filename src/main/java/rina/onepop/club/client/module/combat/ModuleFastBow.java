package rina.onepop.club.client.module.combat;

import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;

@Registry(name = "Fast Bow", tag = "FastBow", description = "Fast bow.", category = ModuleCategory.COMBAT)
public class ModuleFastBow extends Module {
    public static ValueNumber settingDraw = new ValueNumber("Draw", "Draw", "Ticks to draw before releasing.", 3, 0, 20);

    private int ticks = 0;

    public ModuleFastBow() {
        this.registry(settingDraw);
    }

    @Override
    public void onDisable() {
        ticks = 0;
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null) return;

        ItemStack main = mc.player.getMainHandItem();
        ItemStack off = mc.player.getOffhandItem();
        boolean holdingBow = (main != null && main.getItem() instanceof BowItem) || (off != null && off.getItem() instanceof BowItem);
        if (!holdingBow) {
            ticks = 0;
            return;
        }

        if (!mc.player.isUsingItem()) {
            ticks = 0;
            return;
        }

        ticks++;
        if (ticks >= settingDraw.getValue().intValue()) {
            try {
                if (mc.gameMode != null) {
                    mc.gameMode.releaseUsingItem(mc.player);
                }
            } catch (Throwable ignored) {}
            try {
                mc.player.stopUsingItem();
            } catch (Throwable ignored) {}
            ticks = 0;
        }
    }
}
