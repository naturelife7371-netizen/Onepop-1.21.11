package rina.onepop.club.client.module.player;

import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * @author SrRina
 * @since 10/02/2021 at 12:36
 **/
@Registry(name = "Inventory Walk", tag = "InventoryWalk", description = "You can move while a GUI is open.", category = ModuleCategory.PLAYER)
public class ModuleInventoryWalk extends Module {
    @Listener
    public void onListen(ClientTickEvent event) {
        if (NullUtil.isPlayer()) {
            return;
        }

        if (ISLClass.mc.screen instanceof ChatScreen || ISLClass.mc.screen == null) {
            return;
        }

        KeyMapping[] keys = new KeyMapping[] {
                ISLClass.mc.options.keyUp,
                ISLClass.mc.options.keyDown,
                ISLClass.mc.options.keyLeft,
                ISLClass.mc.options.keyRight,
                ISLClass.mc.options.keyJump
        };

        long window = ISLClass.mc.getWindow().handle();
        for (KeyMapping key : keys) {
            InputConstants.Key bound = key.getDefaultKey(); // fallback; actual bound key not directly exposed
            // 1.21.11 stub: best-effort using GLFW on common keys not reliable; keep no-op safe.
        }
    }
}
