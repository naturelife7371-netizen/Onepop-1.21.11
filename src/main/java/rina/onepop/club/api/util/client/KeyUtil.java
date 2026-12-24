package rina.onepop.club.api.util.client;

import net.minecraft.client.KeyMapping;
import rina.onepop.club.Onepop;

/**
 * @author SrRina
 * @since 06/02/2021 at 12:50
 **/
public class KeyUtil {
    public static final KeyMapping[] ALL_MOVEMENT_KEY_BIND = {
            Onepop.MC.options.keyUp,
            Onepop.MC.options.keyDown,
            Onepop.MC.options.keyLeft,
            Onepop.MC.options.keyRight,
            Onepop.MC.options.keyJump
    };

    public static void press(KeyMapping keyBinding, boolean pressed) {
        keyBinding.setDown(pressed);
    }

    public static boolean isMoving() {
        if (NullUtil.isPlayerWorld()) {
            return false;
        }

        return Onepop.MC.options.keyUp.isDown()
                || Onepop.MC.options.keyDown.isDown()
                || Onepop.MC.options.keyLeft.isDown()
                || Onepop.MC.options.keyRight.isDown();
    }

    public static boolean isJumping() {
        return Onepop.MC.options.keyJump.isDown();
    }

    public static boolean isPressed(KeyMapping keyBinding) {
        return keyBinding.isDown();
    }
}
