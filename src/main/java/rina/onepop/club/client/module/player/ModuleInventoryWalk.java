package rina.onepop.club.client.module.player;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Registry(name = "Inventory Walk", tag = "InventoryWalk", description = "Allows walk in any GUI.", category = ModuleCategory.PLAYER)
public class ModuleInventoryWalk extends Module {

    public static ValueBoolean settingSneak = new ValueBoolean("Sneak", "Sneak", "Allow sneak in GUI.", false);

    

    public ModuleInventoryWalk() {
        this.registry(settingSneak);
    }

public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null || ISLClass.mc.options == null) {
            return;
        }

        Screen screen = ISLClass.mc.screen;
        if (screen == null || screen instanceof ChatScreen) {
            this.status("Idle");
            return;
        }

        long window = getWindowHandle();
        if (window == 0L) {
            this.status("NoWindow");
            return;
        }

        apply(ISLClass.mc.options.keyUp, window);
        apply(ISLClass.mc.options.keyDown, window);
        apply(ISLClass.mc.options.keyLeft, window);
        apply(ISLClass.mc.options.keyRight, window);
        apply(ISLClass.mc.options.keyJump, window);
        apply(ISLClass.mc.options.keySprint, window);
        if (settingSneak.getValue()) {
            apply(ISLClass.mc.options.keyShift, window);
        }

        this.status("GUI");
    }

    private void apply(KeyMapping key, long window) {
        if (key == null) return;
        int keyCode = getKeyCode(key);
        boolean down = false;
        if (keyCode > 0) {
            try {
                down = GLFW.glfwGetKey(window, keyCode) == GLFW.GLFW_PRESS;
            } catch (Throwable ignored) {
                down = false;
            }
        }
        try {
            key.setDown(down);
        } catch (Throwable ignored) {
        }
    }

    private int getKeyCode(KeyMapping key) {
        try {
            // Mojang mappings: KeyMapping.key (InputConstants.Key)
            Field f = findField(KeyMapping.class, "key");
            if (f != null) {
                f.setAccessible(true);
                Object inputKey = f.get(key);
                if (inputKey != null) {
                    // Try method getValue()
                    try {
                        Method m = inputKey.getClass().getMethod("getValue");
                        Object v = m.invoke(inputKey);
                        if (v instanceof Integer) return (Integer) v;
                    } catch (Throwable ignored) {}
                    // Try field value
                    Field vf = findField(inputKey.getClass(), "value");
                    if (vf != null) {
                        vf.setAccessible(true);
                        Object v = vf.get(inputKey);
                        if (v instanceof Integer) return (Integer) v;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    private long getWindowHandle() {
        try {
            Object windowObj = ISLClass.mc.getWindow();
            if (windowObj == null) return 0L;
            // try Window.getWindow() / Window.handle()
            try {
                Method m = windowObj.getClass().getMethod("getWindow");
                Object v = m.invoke(windowObj);
                if (v instanceof Long) return (Long) v;
            } catch (Throwable ignored) {}
            try {
                Method m = windowObj.getClass().getMethod("handle");
                Object v = m.invoke(windowObj);
                if (v instanceof Long) return (Long) v;
            } catch (Throwable ignored) {}
            // try field
            for (String name : new String[]{"window", "handle"}) {
                Field f = findField(windowObj.getClass(), name);
                if (f != null) {
                    f.setAccessible(true);
                    Object v = f.get(windowObj);
                    if (v instanceof Long) return (Long) v;
                }
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    private static Field findField(Class<?> clazz, String name) {
        Class<?> c = clazz;
        while (c != null && c != Object.class) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
