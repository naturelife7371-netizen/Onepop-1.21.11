package rina.onepop.club.mixin.mixins;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.event.management.EventManager;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.client.module.client.ModuleClickGUI;

import java.util.HashMap;
import java.util.Map;

@Mixin(Minecraft.class)
public class MixinMinecraft {
    private static boolean onepop$rshiftWasDown;
    private static final Map<Integer, Boolean> onepop$keyState = new HashMap<>();

    @Inject(method = "tick", at = @At("HEAD"), require = 0)
    private void onepop$tick(CallbackInfo ci) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null) return;

            EventManager.tick();

            if (mc.getWindow() == null) return;
            long h = mc.getWindow().handle();

            boolean down = GLFW.glfwGetKey(h, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (down && !onepop$rshiftWasDown) {
                if (ModuleClickGUI.INSTANCE != null) {
                    if (mc.screen == null) ModuleClickGUI.INSTANCE.toggle();
                    else if (mc.screen == Onepop.getModuleClick()) ModuleClickGUI.INSTANCE.setDisabled();
                }
            }
            onepop$rshiftWasDown = down;

            if (mc.screen == null && Onepop.getModuleManager() != null) {
                for (Module m : Onepop.getModuleManager().getModuleList()) {
                    int key = m.getKeyCode();
                    if (key <= 0) continue;
                    boolean pressed = GLFW.glfwGetKey(h, key) == GLFW.GLFW_PRESS;
                    boolean was = onepop$keyState.getOrDefault(key, false);
                    if (pressed && !was) {
                        try { m.toggle(); } catch (Throwable ignored) {}
                    }
                    onepop$keyState.put(key, pressed);
                }
            }
        } catch (Throwable ignored) {}
    }
}
