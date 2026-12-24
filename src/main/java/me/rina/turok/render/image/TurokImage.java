package me.rina.turok.render.image;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

/**
 * @author SrRina
 * @since 27/09/20 at 12:49pm
 */
public class TurokImage {
    private String path;

    private BufferedImage bufferedImage;
    private Identifier resourceLocation;

    private DynamicTexture dynamicTexture;

    public TurokImage(String path) {
        this.path = path;

        try {
            this.bufferedImage = ImageIO.read(TurokImage.class.getResourceAsStream(this.path));
        } catch (Exception exc) {
            exc.printStackTrace();
        }

        try {
            NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, this.bufferedImage.getWidth(), this.bufferedImage.getHeight(), true);
            for (int y = 0; y < this.bufferedImage.getHeight(); y++) {
                for (int x = 0; x < this.bufferedImage.getWidth(); x++) {
                    nativeImage.setPixelRGBA(x, y, argbToAbgr(this.bufferedImage.getRGB(x, y)));
                }
            }
            this.dynamicTexture = new DynamicTexture(nativeImage);
            this.resourceLocation = Minecraft.getInstance().getTextureManager().register("turok/textures/" + Integer.toHexString(this.path.hashCode()), this.dynamicTexture);
        } catch (Exception exc) {
            exc.printStackTrace();
        }
    }

    private static int argbToAbgr(int argb) {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return (a << 24) | (b << 16) | (g << 8) | r;
    }

    public int getWidth() {
        return this.bufferedImage == null ? 0 : this.bufferedImage.getWidth();
    }

    public int getHeight() {
        return this.bufferedImage == null ? 0 : this.bufferedImage.getHeight();
    }

    public String getPath() {
        return path;
    }

    public BufferedImage getBufferedImage() {
        return bufferedImage;
    }

    public Identifier getIdentifier() {
        return resourceLocation;
    }

    public DynamicTexture getDynamicTexture() {
        return dynamicTexture;
    }
}