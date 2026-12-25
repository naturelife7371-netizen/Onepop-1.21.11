package rina.onepop.club.client.module.player;

import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.util.client.NullUtil;

import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;
@Registry(name = "Creative Fly", tag = "CreativeFly", description = "Forces you creative fly.", category = ModuleCategory.PLAYER)
public class ModuleCreativeFly extends Module {

    @Override
    public void onDisable() {
        if (ISLClass.mc.player == null) {
            return;
        }
        boolean creative = ISLClass.mc.player.isCreative() || ISLClass.mc.player.isSpectator();
        ISLClass.mc.player.getAbilities().mayfly = creative;
        ISLClass.mc.player.getAbilities().flying = creative && ISLClass.mc.player.getAbilities().flying;
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }
        ISLClass.mc.player.getAbilities().mayfly = true;
        ISLClass.mc.player.getAbilities().flying = true;
        ISLClass.mc.player.fallDistance = 0.0f;
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
