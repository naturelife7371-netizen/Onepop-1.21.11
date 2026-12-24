package rina.onepop.club.client.module.render;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Registry(name = "Backtrack", tag = "Backtrack", description = "Interpolate the player movements & render them.", category = ModuleCategory.RENDER)
public class ModuleBacktrack extends Module {
    public static ValueNumber settingTicks = new ValueNumber("Ticks", "Ticks", "How many ticks to keep.", 10, 1, 40);

    private final Map<UUID, Vec3> lastPositions = new ConcurrentHashMap<>();

    @Listener
    public void onUpdate(ClientTickEvent event) {
        if (NullUtil.isPlayerWorld() || mc.level == null || mc.player == null) {
            this.lastPositions.clear();
            this.status("0");
            return;
        }

        int tracked = 0;
        for (Player player : mc.level.players()) {
            if (player == null || player == mc.player) continue;
            this.lastPositions.put(player.getUUID(), player.position());
            tracked++;
        }
        this.status(tracked + "p/" + settingTicks.getValue().intValue());
    }

    @Override
    public void onDisable() {
        this.lastPositions.clear();
    }
}
