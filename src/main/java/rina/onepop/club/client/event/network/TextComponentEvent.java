package rina.onepop.club.client.event.network;

import net.minecraft.network.chat.Component;
import rina.onepop.club.api.event.Event;
import rina.onepop.club.api.event.impl.EventStage;

/**
 * @author SrRina
 * @since 01/07/2021 at 16:28
 **/
public class TextComponentEvent extends Event {
    public static class Disconnect extends TextComponentEvent {
        public Disconnect(EventStage stage, Component textComponent) {
            super(stage, textComponent);
        }
    }

    private Component textComponent;

    public TextComponentEvent(EventStage stage, Component textComponent) {
        super(stage);

        this.textComponent = textComponent;
    }

    public void setTextComponent(Component textComponent) {
        this.textComponent = textComponent;
    }

    public Component getTextComponent() {
        return textComponent;
    }
}
