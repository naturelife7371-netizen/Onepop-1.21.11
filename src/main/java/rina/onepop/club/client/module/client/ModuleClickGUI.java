package rina.onepop.club.client.module.client;

import me.rina.turok.hardware.mouse.TurokMouse;
import me.rina.turok.util.TurokDisplay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;

@Registry(name = "Click GUI", tag = "ClickGUI", description = "Opens the GUI.", category = ModuleCategory.CLIENT)
public class ModuleClickGUI extends Module {
    public static ModuleClickGUI INSTANCE;
    public static ValueBoolean settingShadow = new ValueBoolean("Shadow","Shadow","Shadow",true);
    public static ValueBoolean settingScrollAnimation = new ValueBoolean("Scroll Animation","ScrollAnimation","",true);
    public static ValueNumber settingScrollHeight = new ValueNumber("Scroll Height","ScrollHeight","",10,1,30);
    public static ValueNumber settingSpeedHUE = new ValueNumber("Speed HUE","SpeedHUE","",1,0,10);
    private TurokDisplay display = new TurokDisplay(Minecraft.getInstance());
    private TurokMouse mouse = new TurokMouse();
    private Object currentPreset = null;
    public ModuleClickGUI(){ INSTANCE=this; }
    public TurokDisplay getDisplay(){ return display; }
    public TurokMouse getMouse(){ return mouse; }
    public void setMouse(TurokMouse m){ this.mouse=m; }
    public Object getCurrentPreset(){ return currentPreset; }
    public Object getThePreset(){ return currentPreset; }
    public void setCurrentPreset(Object p){ this.currentPreset=p; }
    public boolean isEventing(){ return false; }
    public void closeGUI(){}
    public void refreshGUI(){}
}
