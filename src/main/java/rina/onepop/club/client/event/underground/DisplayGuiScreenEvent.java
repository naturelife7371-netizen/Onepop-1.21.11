package rina.onepop.club.client.event.underground;

import rina.onepop.club.api.event.Event;
import rina.onepop.club.api.event.impl.EventStage;
import net.minecraft.client.gui.screens.Screen;

/**
 * @author SrRina
 * @since 07/06/2021 at 20:58
 **/
public class DisplayGuiScreenEvent extends Event {
    private Screen guiScreen;

    public DisplayGuiScreenEvent(final Screen guiScreen) {
        super(EventStage.POST);

        this.guiScreen = guiScreen;
    }

    public Screen getScreen() {
        return guiScreen;
    }

    public void setScreen(Screen guiScreen) {
        this.guiScreen = guiScreen;
    }
}
