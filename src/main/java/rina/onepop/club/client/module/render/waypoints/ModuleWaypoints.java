package rina.onepop.club.client.module.render.waypoints;

import rina.onepop.club.Onepop;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.module.render.waypoints.impl.Render;
import rina.onepop.club.client.module.render.waypoints.impl.Waypoint;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @author SrRina
 * @since 09/12/20 at 1:13pm
 */
@Registry(name = "Waypoints", tag = "Waypoints", description = "Draw waypoints in world!", category = ModuleCategory.RENDER)
public class ModuleWaypoints extends Module {
    public static ModuleWaypoints INSTANCE;

    // Misc.
    public static ValueBoolean settingChunk = new ValueBoolean("Chunk", "Chunk", "Renders on chunk.", true);
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "The range of render.", 500, 0, 1000);
    public static ValueBoolean settingDisconnectPosition = new ValueBoolean("Disconnect Position", "DisconnectPosition", "Add disconnect position.", true);
    public static ValueBoolean settingDeathPosition = new ValueBoolean("Death Position", "DeathPosition", "Add death position.", true);
    public static ValueBoolean settingEntity = new ValueBoolean("Entity", "Entity", "Entity to render!!", true);
    public static ValueNumber settingAlpha = new ValueNumber("Alpha", "Alpha", "Alpha for render.", 100, 0, 255);
    public static ValueNumber settingLineWidth = new ValueNumber("Line Width", "LineWidth", "Size of line.", 1, 1, 3);

    // The colors of render and mode.
    public static ValueColor settingSpawn = new ValueColor("Spawn", "Spawn", "Color for the spawn point.", new Color(0, 190, 190));
    public static ValueEnum settingRender = new ValueEnum("Render", "Render", "The modes for render.", Render.FLAT);

    // List with way points for render!
    public final List<Waypoint> loadedWaypointList = new ArrayList<>();

    public ModuleWaypoints() {
        INSTANCE = this;
    }

    @Override
    public void onRender3D() {
        if (NullUtil.isPlayerWorld()) {
            return;
        }
        // Minimal stub: old 1.12 waypoint rendering removed for 1.21.11 compile.
    }

    @Listener
    public void onListen(RunTickEvent event) {
        // Minimal stub.
    }
}
