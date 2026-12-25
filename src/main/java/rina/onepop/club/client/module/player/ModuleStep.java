package rina.onepop.club.client.module.player;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;

import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;
@Registry(name = "Step", tag = "Step", description = "Step up blocks.", category = ModuleCategory.PLAYER)
public class ModuleStep extends Module {
    public static ValueNumber settingHeight = new ValueNumber("Height", "Height", "Step height.", 2.0f, 0.6f, 3.5f);

    public ModuleStep() {
        this.registry(settingHeight);
    }

    @Override
    public void onEnable() {
        applyStep((float) settingHeight.getValue().doubleValue());
    }

    @Override
    public void onDisable() {
        applyStep(0.6f);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null) {
            return;
        }

        this.status(String.valueOf(settingHeight.getValue().floatValue()));
        applyStep((float) settingHeight.getValue().doubleValue());
    }

    @Override
    public void onSetting() {
        if (this.isEnabled()) {
            applyStep((float) settingHeight.getValue().doubleValue());
        }
    }

    private void applyStep(float height) {
        if (ISLClass.mc.player == null) {
            return;
        }

        AttributeInstance attr = ISLClass.mc.player.getAttribute(Attributes.STEP_HEIGHT);
        if (attr != null) {
            attr.setBaseValue(height);
        }
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
