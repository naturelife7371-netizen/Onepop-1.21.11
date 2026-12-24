package rina.onepop.club.client.module.client;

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
    public static ValueColor settingColor = new ValueColor("Color","Color","Color", new Color(255,0,255));
    public static ValueColor settingBackground = new ValueColor("Background","Background","Background", new Color(0,0,0,120));
    public static ValueColor settingBackGround = settingBackground;
    public static ValueColor settingBase = new ValueColor("Base","Base","Base", new Color(255,255,255));
    public static ValueBoolean settingClamp = new ValueBoolean("Clamp","Clamp","Clamp", true);
    public static ValueNumber settingSpeedHUE = new ValueNumber("Speed HUE","SpeedHUE","Speed",1,0,10);
    public ModuleHUD(){ INSTANCE = this; }
    public void onRefreshFont(){}

}
