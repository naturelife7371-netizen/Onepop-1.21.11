package rina.onepop.club.api.tracker.impl;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import rina.onepop.club.api.tracker.Tracker;

/**
 * @author SrRina
 * @since 30/06/2021 at 04:23
 **/
public class WindowClickTracker extends Tracker {
    private int windowId;
    private int slotId;
    private int mouseButton;

    private ClickType type;
    private Player player;

    public WindowClickTracker(int windowId, int slotId, int mouseButton, ClickType type, Player player) {
        super("Window Click", null);

        this.windowId = windowId;
        this.slotId = slotId;
        this.mouseButton = mouseButton;
        this.type = type;
        this.player = player;
    }

    @Override
    public void onPre() {
        // 1.21 port stub: old 1.12 container transaction / CPacketClickWindow flow was removed.
        // Keep tracker constructable/compilable; packet dispatch is intentionally omitted.
    }
}
