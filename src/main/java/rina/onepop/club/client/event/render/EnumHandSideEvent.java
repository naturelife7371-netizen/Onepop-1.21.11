package rina.onepop.club.client.event.render;

import rina.onepop.club.api.event.Event;
import net.minecraft.world.entity.HumanoidArm;

public class EnumHandSideEvent extends Event {

    private final HumanoidArm handSide;

    public EnumHandSideEvent(HumanoidArm handSide) {
        this.handSide = handSide;
    }

    public HumanoidArm getHandSide() {
        return handSide;
    }
}
