package me.rina.turok.render.font.management;

import me.rina.turok.render.font.TurokFont;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;

import java.awt.*;

public class TurokFontManager {
    public static void render(TurokFont fontRenderer, String string, float x, float y, boolean shadow, int factor) {}
    public static void render(String string, float x, float y, boolean shadow, int factor) {}
    public static void render(String string, float x, float y, boolean shadow, Color color) {}
    public static void renderNative(TurokFont fontRenderer, String string, float x, float y, boolean shadow, Color color) {}
    public static void render(TurokFont fontRenderer, String string, float x, float y, boolean shadow, Color color) {}
    public static int getStringWidth(TurokFont fontRenderer, String string) { return string == null ? 0 : string.length() * 6; }
    public static int getStringWidth(String string) { return string == null ? 0 : string.length() * 6; }
    public static int getStringHeight(TurokFont fontRenderer, String string) { return 9; }
    public static int getStringHeight(String string) { return 9; }
    private static GuiGraphics createGuiGraphics() { return null; }
    private static void flushGuiGraphics(GuiGraphics graphics) {}
}
