package rina.onepop.club.client.module.client;

import net.minecraft.client.Minecraft;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueNumber;
import java.awt.*;

@Registry(name = "HUD", tag = "HUD", description = "Heads-up display.", category = ModuleCategory.CLIENT)
public class ModuleHUD extends Module {
    public static ModuleHUD INSTANCE;

    public static ValueBoolean settingWatermark = new ValueBoolean("Watermark", "Watermark", "Show watermark.", true);
    public static ValueBoolean settingArrayListHud = new ValueBoolean("Array List", "ArrayListHUD", "Show enabled modules list.", true);
    public static ValueBoolean settingCoordinates = new ValueBoolean("Coordinates", "Coordinates", "Show player coordinates.", true);
    public static ValueBoolean settingDirection = new ValueBoolean("Direction", "Direction", "Show facing direction with coordinates.", true);

    public static ValueColor settingColor = new ValueColor("Color", "Color", "Main HUD color.", new Color(255, 85, 255));
    public static ValueColor settingBackground = new ValueColor("Background", "Background", "Background color.", new Color(0, 0, 0, 120));
    public static ValueColor settingBackGround = settingBackground;
    public static ValueColor settingBase = new ValueColor("Base", "Base", "Base text color.", new Color(255, 255, 255));
    public static ValueBoolean settingClamp = new ValueBoolean("Clamp", "Clamp", "Clamp HUD elements.", true);
    public static ValueNumber settingSpeedHUE = new ValueNumber("Speed HUE", "SpeedHUE", "Hue speed.", 1, 0, 10);

    public ModuleHUD() {
        INSTANCE = this;
    }

    public void onRefreshFont() {}

    public static int getHudColor() {
        try {
            if (settingColor != null) return settingColor.getColor().getRGB();
        } catch (Throwable ignored) {}
        return 0xFFFF55FF;
    }

    public static boolean showWatermark() {
        return INSTANCE != null && INSTANCE.isEnabled() && settingWatermark.getValue();
    }

    public static boolean showArrayList() {
        return INSTANCE != null && INSTANCE.isEnabled() && settingArrayListHud.getValue();
    }

    public static boolean showCoordinates() {
        return INSTANCE != null && INSTANCE.isEnabled() && settingCoordinates.getValue();
    }

    public static String getCoordinatesText() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) return "";
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        String coords = String.format(java.util.Locale.US, "XYZ %.1f %.1f %.1f", x, y, z);
        if (settingDirection.getValue()) {
            try {
                String dir = mc.player.getDirection().getName();
                coords = coords + " [" + dir + "]";
            } catch (Throwable ignored) {}
        }
        return coords;
    }
}

