package rina.onepop.club.client.module.player.autowalk;

import net.minecraft.client.KeyMapping;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * Created by Jake!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
 * 
 * Update by Rina at 07/02/21 at 21:03.
 */
@Registry(name = "Auto-Walk", tag = "AutoWalk", description = "Automatically walks.", category = ModuleCategory.PLAYER)
public class ModuleAutoWalk extends Module {
    public static ValueEnum settingDirection = new ValueEnum("Direction", "Direction", "The direction of walk.", Direction.FORWARD);

    

    public ModuleAutoWalk() {
        this.registry(settingDirection);
    }

@Override
    public void onDisable() {
        if (ISLClass.mc == null || ISLClass.mc.options == null) return;
        releaseAll();
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null || ISLClass.mc.options == null) {
            return;
        }

        Direction dir = (Direction) settingDirection.getValue();
        this.status(dir.name());

        // release all movement keys we may control
        releaseAll();

        KeyMapping key = getKey(dir);
        if (key != null) {
            key.setDown(true);
        }
    }

    private KeyMapping getKey(Direction dir) {
        switch (dir) {
            case FORWARD: return ISLClass.mc.options.keyUp;
            case BACK: return ISLClass.mc.options.keyDown;
            case LEFT: return ISLClass.mc.options.keyLeft;
            case RIGHT: return ISLClass.mc.options.keyRight;
            default: return null;
        }
    }

    private void releaseAll() {
        setDownSafe(ISLClass.mc.options.keyUp, false);
        setDownSafe(ISLClass.mc.options.keyDown, false);
        setDownSafe(ISLClass.mc.options.keyLeft, false);
        setDownSafe(ISLClass.mc.options.keyRight, false);
    }

    private void setDownSafe(KeyMapping key, boolean down) {
        if (key == null) return;
        try {
            key.setDown(down);
        } catch (Throwable ignored) {}
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
