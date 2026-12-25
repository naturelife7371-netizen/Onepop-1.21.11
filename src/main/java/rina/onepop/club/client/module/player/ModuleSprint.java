package rina.onepop.club.client.module.player;

import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.util.client.NullUtil;

import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;
@Registry(name = "Sprint", tag = "Sprint", description = "Automatically sprints player.", category = ModuleCategory.PLAYER)
public class ModuleSprint extends Module {
    public ModuleSprint() {}

    @Override
    public void onDisable() {
        if (ISLClass.mc.player != null) {
            ISLClass.mc.player.setSprinting(false);
        }
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        boolean canSprint = ISLClass.mc.player.getFoodData().getFoodLevel() > 6
                && !ISLClass.mc.player.isShiftKeyDown()
                && !ISLClass.mc.player.isUsingItem()
                && (ISLClass.mc.player.zza > 0.0f || ISLClass.mc.player.xxa != 0.0f
                || ISLClass.mc.options.keyUp.isDown() || ISLClass.mc.options.keyDown.isDown()
                || ISLClass.mc.options.keyLeft.isDown() || ISLClass.mc.options.keyRight.isDown());

        if (canSprint) {
            ISLClass.mc.player.setSprinting(true);
        }
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
