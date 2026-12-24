package me.rina.turok.render.font.hal;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CFontRenderer extends CFont {
    protected CharData[] boldChars = new CharData[256];
    protected CharData[] italicChars = new CharData[256];
    protected CharData[] boldItalicChars = new CharData[256];
    private final int[] colorCode = new int[32];
    protected Object texBold;
    protected Object texItalic;
    protected Object texItalicBold;

    public CFontRenderer(Font font, boolean antiAlias, boolean fractionalMetrics) {
        super(font, antiAlias, fractionalMetrics);
        setupMinecraftColorcodes();
    }

    public float drawString(String text, float x, float y, int color) { return drawString(text, x, y, color, false); }
    public float drawString(String text, double x, double y, int color) { return drawString(text, x, y, color, false); }
    public float drawStringWithShadow(String text, float x, float y, int color) { float i = drawString(text, x + 1, y + 1, color, true); return Math.max(i, drawString(text, x, y, color, false)); }
    public float drawStringWithShadow(String text, double x, double y, int color) { float i = drawString(text, x + 1, y + 1, color, true); return Math.max(i, drawString(text, x, y, color, false)); }
    public float drawCenteredString(String text, float x, float y, int color) { return drawString(text, x - getStringWidth(text) / 2f, y, color); }
    public float drawCenteredString(String text, double x, double y, int color) { return drawString(text, (float)(x - getStringWidth(text) / 2f), (float)y, color); }
    public float drawCenteredStringWithShadow(String text, float x, float y, int color) { return drawStringWithShadow(text, x - getStringWidth(text) / 2f, y, color); }
    public float drawString(String text, double x, double y, int color, boolean shadow) { return drawString(text, (float)x, (float)y, color, shadow); }
    public float drawString(String text, float x, float y, int color, boolean shadow) { return x + getStringWidth(text); }
    public int getStringWidth(String text) {
        if (text == null) return 0;
        int width = 0;
        for (char c : text.toCharArray()) if (c < this.charData.length && this.charData[c] != null) width += this.charData[c].width - 8 + this.charOffset;
        return Math.max(width / 2, text.length() * (font.getSize()/3));
    }
    public int getStringWidthCust(String text) { return getStringWidth(text); }
    public int getStringHeight(String text) { return (int) getHeight(); }
    public void setFont(Font font) { super.setFont(font); }
    public void setAntiAlias(boolean antiAlias) { super.setAntiAlias(antiAlias); }
    public void setFractionalMetrics(boolean fractionalMetrics) { super.setFractionalMetrics(fractionalMetrics); }
    public List<String> wrapWords(String text, double width) {
        ArrayList<String> finalWords = new ArrayList<>();
        if (text == null) return finalWords;
        if (getStringWidth(text) > width) {
            String[] words = text.split(" ");
            StringBuilder currentWord = new StringBuilder();
            char lastColorCode = 65535;
            for (String word : words) {
                for (int i = 0; i < word.toCharArray().length; i++) { char c = word.toCharArray()[i]; if (c == '\u00a7' && i < word.toCharArray().length - 1) { lastColorCode = word.toCharArray()[i + 1]; } }
                StringBuilder stringBuilder = new StringBuilder();
                if (getStringWidth(stringBuilder.append(currentWord).append(word).append(" ").toString()) < width) { currentWord.append(word).append(" "); }
                else { finalWords.add(currentWord.toString()); currentWord = new StringBuilder("\u00a7" + lastColorCode + word + " "); }
            }
            if (currentWord.length() > 0) {
                if (getStringWidth(currentWord.toString()) < width) finalWords.add("\u00a7" + lastColorCode + currentWord + " ");
                else finalWords.addAll(formatString(currentWord.toString(), width));
            }
        } else { finalWords.add(text); }
        return finalWords;
    }
    public List<String> formatString(String string, double width) {
        ArrayList<String> finalWords = new ArrayList<>();
        StringBuilder currentWord = new StringBuilder();
        char lastColorCode = 65535;
        char[] chars = string.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char c = chars[i];
            if (c == '\u00a7' && i < chars.length - 1) lastColorCode = chars[i + 1];
            StringBuilder stringBuilder = new StringBuilder();
            if (getStringWidth(stringBuilder.append(currentWord.toString()).append(c).toString()) < width) currentWord.append(c);
            else { finalWords.add(currentWord.toString()); currentWord = new StringBuilder("\u00a7" + lastColorCode + String.valueOf(c)); }
        }
        if (currentWord.length() > 0) finalWords.add(currentWord.toString());
        return finalWords;
    }
    private void setupMinecraftColorcodes() {
        for (int index = 0; index < 32; ++index) {
            int noClue = (index >> 3 & 1) * 85;
            int red = (index >> 2 & 1) * 170 + noClue;
            int green = (index >> 1 & 1) * 170 + noClue;
            int blue = (index & 1) * 170 + noClue;
            if (index == 6) red += 85;
            if (index >= 16) { red /= 4; green /= 4; blue /= 4; }
            this.colorCode[index] = (red & 255) << 16 | (green & 255) << 8 | blue & 255;
        }
    }
}
