package rina.onepop.club.client.module.render;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;

import java.awt.*;

/**
 * @author SrRina
 * @since 06/07/2021 at 01:06
 **/
@Registry(name = "Tracers", tag = "Tracers", description = "Render tracers.", category = ModuleCategory.RENDER)
public class ModuleTracers extends Module {
    // Misc.
    public static ValueBoolean settingChunk = new ValueBoolean("Chunk", "Chunk", "Render all in chunk.", false);
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Range for esp.", 500, 0, 1000);

    public static ValueColor settingPlayer = new ValueColor("Player", "Player","Option for set color and enable.", true, new Color(255, 255, 255, 100));
    public static ValueColor settingEnderCrystal = new ValueColor("Ender Crystal", "EnderCrystal", "Option for set color and enable.", true, new Color(190, 190, 190, 255));
    public static ValueColor settingAnimals = new ValueColor("Animals & Pigs", "Animals", "Option for set color and enable.", true, new Color(100, 200, 100, 100));
    public static ValueColor settingMobs = new ValueColor("Mobs", "Mobs", "Option for set color and enable.", true, new Color(100, 0, 0, 200));
    public static ValueColor settingStorage = new ValueColor("Storage", "Storage", "Option for set color and enable.", false, new Color(190, 190, 190, 190));

    public static ValueNumber settingLineSize = new ValueNumber("Line Size", "LineSize", "Sets line size.", 1f, 1f, 5f);

    @Override
    public void onRender3D() {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        // Minimal stub: old 1.12 tracer rendering used removed render internals.
        // Kept as a no-op for 1.21.11 compile; settings/structure preserved.
    }

    public Color getCheckedColorByEntity(final Entity entity) {
        if (entity instanceof Player && settingPlayer.getValue()) {
            return settingPlayer.getColor();
        }

        if (entity instanceof EndCrystal && settingEnderCrystal.getValue()) {
            return settingEnderCrystal.getColor();
        }

        if (entity instanceof Animal && settingAnimals.getValue()) {
            return settingAnimals.getColor();
        }

        if (entity instanceof Monster && settingMobs.getValue()) {
            return settingMobs.getColor();
        }

        return null;
    }
}
