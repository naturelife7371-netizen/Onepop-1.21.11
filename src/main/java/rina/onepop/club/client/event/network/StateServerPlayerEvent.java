package rina.onepop.club.client.event.network;

import net.minecraft.client.multiplayer.PlayerInfo;
import rina.onepop.club.api.event.Event;
import rina.onepop.club.api.event.impl.EventStage;

/**
 * @author SrRina
 * @since 13/07/2021 at 01:42
 **/
public class StateServerPlayerEvent extends Event {
    private final PlayerInfo player;

    public StateServerPlayerEvent(EventStage stage, PlayerInfo player) {
        super(stage);

        this.player = player;
    }

    public PlayerInfo getPlayer() {
        return player;
    }
}
