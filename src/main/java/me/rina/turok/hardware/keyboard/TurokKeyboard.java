package me.rina.turok.hardware.keyboard;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

/**
 * @author SrRina
 * @since 07/01/2021 at 12:33
 **/
public class TurokKeyboard {
    public static String toString(int key) {
        if (key == -1) {
            return "NONE";
        }

        try {
            String glfwName = GLFW.glfwGetKeyName(key, GLFW.glfwGetKeyScancode(key));
            if (glfwName != null && !glfwName.isEmpty()) {
                return glfwName.toUpperCase();
            }
        } catch (Throwable ignored) {
        }

        try {
            InputConstants.Key inputKey = InputConstants.Type.KEYSYM.getOrCreate(key);
            String name = inputKey.getDisplayName().getString();
            if (name != null && !name.isEmpty()) {
                return name.toUpperCase();
            }
        } catch (Throwable ignored) {
        }

        return "KEY_" + key;
    }
}
