package rina.onepop.club.api.tracker.impl;

import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.tracker.Tracker;

/**
 * @author SrRina
 * @since 05/02/2021 at 13:16
 **/
public class RightMouseClickTracker extends Tracker {
    private InteractionHand hand;

    public RightMouseClickTracker(InteractionHand hand) {
        super("Right Mouse Click Tracker", new ServerboundUseItemPacket(hand == null ? InteractionHand.MAIN_HAND : hand, 0, 0f, 0f));

        this.hand = hand;
    }

    public void setHand(InteractionHand hand) {
        this.hand = hand;
    }

    public InteractionHand getHand() {
        return hand;
    }

    @Override
    public void onPre() {
        if (this.hand != null) {
            Onepop.MC.player.swing(this.hand);
        }
    }

    @Override
    public void onPost() {
    }
}
