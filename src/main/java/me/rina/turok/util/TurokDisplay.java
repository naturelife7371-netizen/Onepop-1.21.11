package me.rina.turok.util;

import net.minecraft.client.Minecraft;

/**
 * @author SrRina
 * @since 02/10/20 at 1:36pm
 */
public class TurokDisplay {
    private Minecraft mc;

    private int scaleFactor = 1;
    private float partialTicks;

    public TurokDisplay(Minecraft mc) {
        this.mc = mc;
        this.onUpdate();
    }

    private boolean hasWindow() {
        return this.mc != null && this.mc.getWindow() != null;
    }

    public int getWidth() {
        return hasWindow() ? this.mc.getWindow().getWidth() : 854;
    }

    public int getHeight() {
        return hasWindow() ? this.mc.getWindow().getHeight() : 480;
    }

    public int getScaledWidth() {
        return hasWindow() ? this.mc.getWindow().getGuiScaledWidth() : 427;
    }

    public int getScaledHeight() {
        return hasWindow() ? this.mc.getWindow().getGuiScaledHeight() : 240;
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
        if (!hasWindow()) {
            this.scaleFactor = 1;
            return;
        }
        this.scaleFactor = Math.max(1, (int) this.mc.getWindow().getGuiScale());
    }
}
