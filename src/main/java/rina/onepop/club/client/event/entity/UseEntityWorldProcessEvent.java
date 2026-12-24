package rina.onepop.club.client.event.entity;

import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.level.Level;
import rina.onepop.club.api.event.Event;
import rina.onepop.club.api.event.impl.EventStage;

/**
 * @author SrRina
 * @since 30/06/2021 at 15:46
 **/
public class UseEntityWorldProcessEvent extends Event {
    private ServerboundInteractPacket packet;
    private Level world;

    public UseEntityWorldProcessEvent(Level world, ServerboundInteractPacket packet) {
        super(EventStage.PRE);

        this.packet = packet;
        this.world = world;
    }

    public Level getWorld() {
        return world;
    }

    public ServerboundInteractPacket getPacket() {
        return packet;
    }
}
