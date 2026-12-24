package me.rina.turok.render.font.hal;

import java.awt.*;
import java.awt.image.BufferedImage;

public class CFont {
    protected float imgSize = 512;
    protected CharData[] charData = new CharData[256];
    protected Font font;
    protected boolean antiAlias;
    protected boolean fractionalMetrics;
    protected int fontHeight = -1;
    protected int charOffset = 0;
    protected Object tex;

    public CFont(Font font, boolean antiAlias, boolean fractionalMetrics) {
        this.font = font;
        this.antiAlias = antiAlias;
        this.fractionalMetrics = fractionalMetrics;
        for (int i = 0; i < 256; i++) this.charData[i] = new CharData();
    }

    protected Object setupTexture(Font font, boolean antiAlias, boolean fractionalMetrics, CharData[] chars) { return null; }
    protected BufferedImage generateFontImage(Font font, boolean antiAlias, boolean fractionalMetrics, CharData[] chars) { return new BufferedImage(1,1,BufferedImage.TYPE_INT_ARGB); }
    public void drawChar(CharData[] chars, char c, float x, float y) throws ArrayIndexOutOfBoundsException {}
    protected void drawQuad(float x, float y, float width, float height, float srcX, float srcY, float srcWidth, float srcHeight) {}
    public int getStringHeight(String text) { return (int) getHeight(); }
    public int getHeight() { return fontHeight == -1 ? font.getSize() / 2 : (fontHeight - 8) / 2; }
    public int getStringWidth(String text) {
        if (text == null) return 0;
        int width = 0;
        for (char c : text.toCharArray()) if (c < charData.length && charData[c] != null) width += charData[c].width - 8 + charOffset;
        return Math.max(width / 2, text.length() * (font.getSize()/3));
    }
    public boolean isAntiAlias() { return antiAlias; }
    public void setAntiAlias(boolean antiAlias) { this.antiAlias = antiAlias; }
    public boolean isFractionalMetrics() { return fractionalMetrics; }
    public void setFractionalMetrics(boolean fractionalMetrics) { this.fractionalMetrics = fractionalMetrics; }
    public Font getFont() { return font; }
    public void setFont(Font font) { this.font = font; }

    public static class CharData {
        public int width;
        public int height;
        public int storedX;
        public int storedY;
    }
}
