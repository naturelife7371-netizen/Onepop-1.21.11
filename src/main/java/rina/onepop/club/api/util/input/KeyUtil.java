package rina.onepop.club.api.util.input;

import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public class KeyUtil {
    public static boolean isKeyDown(int key) {
        if (key == -1) return false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) return false;
        return InputConstants.isKeyDown(mc.getWindow().getWindow(), key);
    }

    public static boolean isMouseDown(int button) {
        if (button < 0) return false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getWindow() == null) return false;
        return GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), button) == GLFW.GLFW_PRESS;
    }

    public static String getKeyName(int key) {
        if (key == -1) return "NONE";
        InputConstants.Key k = InputConstants.Type.KEYSYM.getOrCreate(key);
        String name = k.getDisplayName().getString();
        return name == null ? "NONE" : name.toUpperCase();
    }

    public static int getKeyIndex(String name) {
        if (name == null || name.equalsIgnoreCase("NONE")) return -1;
        String n = name.toUpperCase();
        try {
            java.lang.reflect.Field f = GLFW.class.getField("GLFW_KEY_" + n);
            return f.getInt(null);
        } catch (Exception ignored) {}
        if (n.length() == 1) {
            char c = n.charAt(0);
            if (c >= 'A' && c <= 'Z') return GLFW.GLFW_KEY_A + (c - 'A');
            if (c >= '0' && c <= '9') return GLFW.GLFW_KEY_0 + (c - '0');
        }
        return -1;
    }
}
