package rina.onepop.club.mixin.mixins;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rina.onepop.club.Onepop;
import rina.onepop.club.client.module.client.ModuleClickGUI;

@Mixin(Minecraft.class)
public class MixinMinecraft {
    private static boolean onepop$rshiftWasDown;

    @Inject(method = "tick", at = @At("HEAD"), require = 0)
    private void onepop$tick(CallbackInfo ci) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.getWindow() == null) return;
            long h = mc.getWindow().handle();
            boolean down = GLFW.glfwGetMouseButton(h, 0) == 0 && GLFW.glfwGetKey(h, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (down && !onepop$rshiftWasDown) {
                if (Onepop.getModuleManager() != null && ModuleClickGUI.INSTANCE != null && mc.screen == null) {
                    ModuleClickGUI.INSTANCE.toggle();
                } else if (ModuleClickGUI.INSTANCE != null && mc.screen == Onepop.getModuleClick()) {
                    ModuleClickGUI.INSTANCE.setDisabled();
                }
            }
            onepop$rshiftWasDown = down;
        } catch (Throwable ignored) {}
    }
}
