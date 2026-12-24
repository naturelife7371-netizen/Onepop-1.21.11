package me.rina.turok.render.font.management;

import net.minecraft.ChatFormatting;
import me.rina.turok.render.font.TurokFont;
import me.rina.turok.render.opengl.TurokGL;
import me.rina.turok.util.TurokMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.systems.RenderSystem;
import org.apache.commons.lang3.CharUtils;
import org.lwjgl.opengl.GL11;

import java.awt.*;

/**
 * @author SrRina
 * @since 26/09/20 at 1:23pm
 */
public class TurokFontManager {
	public static void render(TurokFont fontRenderer, String string, float x, float y, boolean shadow, int factor) {
		float[] currentColor360 = {
				(System.currentTimeMillis() % (360 * 32)) / (360f * 32)
		};

		int cycleColor = Color.HSBtoRGB(currentColor360[0], 1, 1);

		Color currentColor = new Color(((cycleColor >> 16) & 0xFF), ((cycleColor >> 8) & 0xFF), ((cycleColor) & 0xFF));

		float hueIncrement = 1.0f / factor;
		float currentHue = Color.RGBtoHSB(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), null)[0];
		float saturation = Color.RGBtoHSB(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), null)[1];
		float brightness = Color.RGBtoHSB(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), null)[2];

		float currentWidth = 0;

		boolean shouldRainbow = true;
		boolean shouldContinue = false;

		ChatFormatting colorCache = ChatFormatting.GRAY;

		for (int i = 0; i < string.length(); ++i) {
			char currentChar = string.charAt(i);
			char nextChar = string.charAt(TurokMath.clamp(i + 1, 0, string.length() - 1));

			String nextChatFormatting = (String.valueOf(currentChar) + nextChar);

			if (nextChatFormatting.equals("\u00a7r") && !shouldRainbow) {
				shouldRainbow = true;
			} else {
				if (String.valueOf(currentChar).equals("\u00a7")) {
					shouldRainbow = false;
				}
			}
			if (shouldContinue) {
				shouldContinue = false;

				continue;
			}

			if (String.valueOf(currentChar).equals("\u00a7")) {
				shouldContinue = true;

				colorCache = ChatFormatting.getByChar(CharUtils.toChar(nextChatFormatting.replaceAll("\u00a7", "")));

				continue;
			}

			render(fontRenderer, (!shouldRainbow ? colorCache : "") + String.valueOf(currentChar), x + currentWidth, y, shadow, currentColor);

			currentWidth += getStringWidth(fontRenderer, String.valueOf(currentChar));

			if (String.valueOf(currentChar).equals(" ")) {
				continue;
			}

			currentColor = new Color(Color.HSBtoRGB(currentHue, saturation, brightness));
			currentHue += hueIncrement;
		}
	}

	public static void render(String string, float x, float y, boolean shadow, int factor) {
		float[] currentColor360 = {
				(System.currentTimeMillis() % (360 * 32)) / (360f * 32)
		};

		int cycleColor = Color.HSBtoRGB(currentColor360[0], 1, 1);

		Color currentColor = new Color(((cycleColor >> 16) & 0xFF), ((cycleColor >> 8) & 0xFF), ((cycleColor) & 0xFF));

		float hueIncrement = 1.0f / factor;
		float currentHue = Color.RGBtoHSB(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), null)[0];
		float saturation = Color.RGBtoHSB(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), null)[1];
		float brightness = Color.RGBtoHSB(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), null)[2];

		float currentWidth = 0;

		boolean shouldRainbow = true;
		boolean shouldContinue = false;

		ChatFormatting colorCache = ChatFormatting.GRAY;

		for (int i = 0; i < string.length(); ++i) {
			char currentChar = string.charAt(i);
			char nextChar = string.charAt(TurokMath.clamp(i + 1, 0, string.length() - 1));

			String nextChatFormatting = (String.valueOf(currentChar) + nextChar);

			if (nextChatFormatting.equals("\u00a7r") && !shouldRainbow) {
				shouldRainbow = true;
			} else {
				if (String.valueOf(currentChar).equals("\u00a7")) {
					shouldRainbow = false;
				}
			}
			if (shouldContinue) {
				shouldContinue = false;
				continue;
			}

			if (String.valueOf(currentChar).equals("\u00a7")) {
				shouldContinue = true;

				colorCache = ChatFormatting.getByChar(CharUtils.toChar(nextChatFormatting.replaceAll("\u00a7", "")));

				continue;
			}

			render((!shouldRainbow ? colorCache : "") + String.valueOf(currentChar), x + currentWidth, y, shadow, currentColor);

			currentWidth += getStringWidth(String.valueOf(currentChar));

			if (String.valueOf(currentChar).equals(" ")) {
				continue;
			}

			currentColor = new Color(Color.HSBtoRGB(currentHue, saturation, brightness));
			currentHue += hueIncrement;
		}
	}

	public static void render(String string, float x, float y, boolean shadow, Color color) {
		Minecraft mc = Minecraft.getInstance();
		Font font = mc.font;
		if (font == null) return;

		GuiGraphics graphics = createGuiGraphics();
		if (graphics != null) {
			if (shadow) {
				graphics.drawString(font, string, (int) x, (int) y, color.getRGB(), true);
			} else {
				graphics.drawString(font, string, (int) x, (int) y, color.getRGB(), false);
			}
			flushGuiGraphics(graphics);
			return;
		}

		// Fallback: no-op if GuiGraphics cannot be created.
	}

	public static void renderNative(TurokFont fontRenderer, String string, float x, float y, boolean shadow, Color color) {
		if (shadow) {
			if (fontRenderer.isRenderingCustomFont()) {
				fontRenderer.drawStringWithShadow(string, x, y, color.getRGB());
			} else {
				render(string, x, y, true, color);
			}
		} else {
			if (fontRenderer.isRenderingCustomFont()) {
				fontRenderer.drawString(string, x, y, color.getRGB());
			} else {
				render(string, x, y, false, color);
			}
		}
	}

	public static void render(TurokFont fontRenderer, String string, float x, float y, boolean shadow, Color color) {
		TurokGL.enable(GL11.GL_TEXTURE_2D);
		RenderSystem.enableBlend();

		TurokGL.color(color);

		if (shadow) {
			if (fontRenderer.isRenderingCustomFont()) {
				fontRenderer.drawStringWithShadow(string, x, y, color.getRGB());
			} else {
				render(string, x, y, true, color);
			}
		} else {
			if (fontRenderer.isRenderingCustomFont()) {
				fontRenderer.drawString(string, x, y, color.getRGB());
			} else {
				render(string, x, y, false, color);
			}
		}

		TurokGL.disable(GL11.GL_TEXTURE_2D);
	}

	public static int getStringWidth(TurokFont fontRenderer, String string) {
		return fontRenderer.isRenderingCustomFont() ? (int) fontRenderer.getStringWidth(string) : getStringWidth(string);
	}

	public static int getStringWidth(String string) {
		Minecraft mc = Minecraft.getInstance();
		return mc.font == null ? 0 : mc.font.width(string);
	}

	public static int getStringHeight(TurokFont fontRenderer, String string) {
		return fontRenderer.isRenderingCustomFont() ? (int) fontRenderer.getStringHeight(string) : getStringHeight(string);
	}

	public static int getStringHeight(String string) {
		Minecraft mc = Minecraft.getInstance();
		return mc.font == null ? 9 : mc.font.lineHeight;
	}

	private static GuiGraphics createGuiGraphics() {
		try {
			Minecraft mc = Minecraft.getInstance();
			return new GuiGraphics(mc, mc.renderBuffers().bufferSource());
		} catch (Throwable t) {
			return null;
		}
	}

	private static void flushGuiGraphics(GuiGraphics graphics) {
		try {
			graphics.flush();
		} catch (Throwable ignored) {
		}
	}
}