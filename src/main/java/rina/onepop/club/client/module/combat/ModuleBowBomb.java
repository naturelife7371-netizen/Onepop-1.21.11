package rina.onepop.club.client.module.combat;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.network.PacketUtil;

@Registry(name = "Bow Bomb", tag = "BowBomb", description = "Spam bow.", category = ModuleCategory.COMBAT)
public class ModuleBowBomb extends Module {
    public static ValueNumber settingPower = new ValueNumber("Power", "Power", "Extra movement packets on release.", 25, 1, 150);
    public static ValueNumber settingDraw = new ValueNumber("Draw", "Draw", "Draw ticks before bomb release.", 5, 3, 20);

    private int ticks = 0;

    public ModuleBowBomb() {
        this.registry(settingPower);
        this.registry(settingDraw);
    }

    @Override
    public void onDisable() {
        ticks = 0;
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null || mc.getConnection() == null) return;

        ItemStack main = mc.player.getMainHandItem();
        ItemStack off = mc.player.getOffhandItem();
        boolean holdingBow = (main != null && main.getItem() instanceof BowItem) || (off != null && off.getItem() instanceof BowItem);
        if (!holdingBow || !mc.player.isUsingItem()) {
            ticks = 0;
            return;
        }

        ticks++;
        if (ticks < settingDraw.getValue().intValue()) return;

        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        int power = settingPower.getValue().intValue();
        for (int i = 0; i < power; i++) {
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y - 0.0625, z, false, false));
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y, z, false, false));
        }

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
