package me.rina.turok.render.image;

import net.minecraft.resources.Identifier;

import java.awt.image.BufferedImage;

public class TurokImage {
    private String path;
    private BufferedImage bufferedImage;
    private Identifier resourceLocation;
    private Object dynamicTexture;

    public TurokImage(String path) {
        this.path = path;
        this.bufferedImage = new BufferedImage(1,1,BufferedImage.TYPE_INT_ARGB);
        this.resourceLocation = null;
        this.dynamicTexture = null;
    }

    public int getWidth() { return this.bufferedImage == null ? 0 : this.bufferedImage.getWidth(); }
    public int getHeight() { return this.bufferedImage == null ? 0 : this.bufferedImage.getHeight(); }
    public String getPath() { return path; }
    public BufferedImage getBufferedImage() { return bufferedImage; }
    public Identifier getResourceLocation() { return resourceLocation; }
    public Object getDynamicTexture() { return dynamicTexture; }
}
