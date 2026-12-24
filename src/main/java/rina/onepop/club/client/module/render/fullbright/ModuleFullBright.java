package rina.onepop.club.client.module.render.fullbright;

import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * Jake! not make me insane! don't put 1k in gamma!!! it glitch all game light!!!!
 * lol
 * sorry rina -jake
 */
@Registry(name = "Full Bright", tag = "FullBright", description = "Changes brightness level of Minecraft.", category = ModuleCategory.RENDER)
public class ModuleFullBright extends Module {
    /* Misc. */
    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Modes for full bright!", Mode.POTION);

    @Listener
    public void onRunTick(RunTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        try {
            mc.options.gamma().set(1.0);
        } catch (Throwable ignored) {
        }

        if (settingMode.getValue() == Mode.POTION) {
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 5210));
        }
    }

    @Override
    public void onEnable() {
        try {
            ISLClass.mc.options.gamma().set(1.0);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onDisable() {
        try {
            mc.options.gamma().set(0.0);
        } catch (Throwable ignored) {
        }
    }
}
