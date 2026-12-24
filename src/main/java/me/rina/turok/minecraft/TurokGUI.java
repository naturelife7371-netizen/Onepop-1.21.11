package me.rina.turok.minecraft;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class TurokGUI extends Screen {
    protected TurokGUI(Component title) { super(title); }
    protected TurokGUI() { super(Component.literal("")); }

    public void closeGUI() { this.onClose(); }
}
