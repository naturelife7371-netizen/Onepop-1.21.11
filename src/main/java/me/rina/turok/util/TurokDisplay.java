package me.rina.turok.util;

import net.minecraft.client.Minecraft;

/**
 * @author SrRina
 * @since 02/10/20 at 1:36pm
 */
public class TurokDisplay {
    private Minecraft mc;

    private int scaleFactor;
    private float partialTicks;

    public TurokDisplay(Minecraft mc) {
        this.mc = mc;
        this.onUpdate();
    }

    public int getWidth() {
        return this.mc.getWindow().getWidth();
    }

    public int getHeight() {
        return this.mc.getWindow().getHeight();
    }

    public int getScaledWidth() {
        return this.mc.getWindow().getGuiScaledWidth();
    }

    public int getScaledHeight() {
        return this.mc.getWindow().getGuiScaledHeight();
    }

    public int getScaleFactor() {
        return scaleFactor;
    }

    public void setPartialTicks(float partialTicks) {
        this.partialTicks = partialTicks;
    }

    public float getPartialTicks() {
        return partialTicks;
    }

    protected void onUpdate() {
        this.scaleFactor = Math.max(1, (int) this.mc.getWindow().getGuiScale());
    }
}
