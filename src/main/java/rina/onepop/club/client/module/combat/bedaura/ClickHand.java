package rina.onepop.club.client.module.combat.bedaura;

import net.minecraft.world.InteractionHand;

/**
 * @author SrRina
 * @since 04/10/2021 at 18:34
 **/
public enum ClickHand {
    AUTO(null), OFF(InteractionHand.OFF_HAND), MAIN(InteractionHand.MAIN_HAND);

    InteractionHand hand;

    ClickHand(InteractionHand hand) {
        this.hand = hand;
    }

    public InteractionHand getHand() {
        return hand;
    }
}
