package rina.onepop.club.client.module.render.fullbright;

import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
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

    private double previousGamma = 1.0;

    @Listener
    public void onUpdate(ClientTickEvent event) {
        if (NullUtil.isPlayerWorld() || mc.player == null) {
            return;
        }

        try {
            mc.options.gamma().set(16.0D);
        } catch (Throwable ignored) {
        }

        if (settingMode.getValue() == Mode.POTION) {
            try {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 5210, 0, false, false, false));
            } catch (Throwable ignored) {
            }
        } else {
            try {
                if (mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
                    mc.player.removeEffect(MobEffects.NIGHT_VISION);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public void onEnable() {
        try {
            previousGamma = ISLClass.mc.options.gamma().get();
        } catch (Throwable ignored) {
            previousGamma = 1.0D;
        }

        try {
            ISLClass.mc.options.gamma().set(16.0D);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onDisable() {
        try {
            mc.options.gamma().set(previousGamma);
        } catch (Throwable ignored) {
            try {
                mc.options.gamma().set(1.0D);
            } catch (Throwable ignored2) {
            }
        }

        if (mc.player != null) {
            try {
                if (mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
                    mc.player.removeEffect(MobEffects.NIGHT_VISION);
                }
            } catch (Throwable ignored) {
            }
        }
    }
}
