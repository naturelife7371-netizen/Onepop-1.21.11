package rina.onepop.club.client.gui.module;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
public class ModuleClickGUI extends Screen {
    public ModuleClickGUI(){ super(Component.literal("ClickGUI")); }
    @Override public boolean isPauseScreen(){ return false; }
}
