package rina.onepop.club.client.module.client;

import me.rina.turok.hardware.mouse.TurokMouse;
import me.rina.turok.util.TurokDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.setting.value.ValueString;
import rina.onepop.club.client.event.client.ClientTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.awt.*;

@Registry(name = "Click GUI", tag = "ClickGUI", description = "Open GUI to manage module, settings...", category =  ModuleCategory.CLIENT)
public class ModuleClickGUI extends Module {
    public static ModuleClickGUI INSTANCE;

    public static ValueString settingFont = new ValueString("Font", "Font", "Re-open click GUI for update new font, else doesn't exist it sets to Whitney.", "Tahoma");
    public static ValueBoolean settingBackGround = new ValueBoolean("Background GUI", "BackgroundGUI", "Draws default background Minecraft GUI.", true);
    public static ValueNumber settingScrollHeight = new ValueNumber("Scroll Height", "ScrollHeight", "Makes the clamp for scroll.", 200, 200, 500);
    public static ValueColor settingBase = new ValueColor("Base", "Base", "Sets base color.", new Color(255, 0, 255, 255));
    public static ValueColor settingBackground = new ValueColor("Background", "Background", "Sets background color.", new Color(0, 0, 0, 100));

    // Compat fields kept for ported GUI code
    public static ValueBoolean settingShadow = new ValueBoolean("Shadow","Shadow","Shadow",true);
    public static ValueBoolean settingScrollAnimation = new ValueBoolean("Scroll Animation","ScrollAnimation","",true);
    public static ValueNumber settingSpeedHUE = new ValueNumber("Speed HUE","SpeedHUE","",1,0,10);
    private TurokDisplay display = new TurokDisplay(Minecraft.getInstance());
    private TurokMouse mouse = new TurokMouse();
    private Object currentPreset = null;

    public ModuleClickGUI() {
        INSTANCE = this;
    }

    public TurokDisplay getDisplay(){ return display; }
    public TurokMouse getMouse(){ return mouse; }
    public void setMouse(TurokMouse m){ this.mouse=m; }
    public Object getCurrentPreset(){ return currentPreset; }
    public Object getThePreset(){ return currentPreset; }
    public void setCurrentPreset(Object p){ this.currentPreset=p; }
    public boolean isEventing(){ return false; }
    public void closeGUI(){}
    public void refreshGUI(){}

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;
        mc.execute(() -> {
            try {
                mc.setScreen(Onepop.getModuleClick());
            } catch (Throwable t) {
                t.printStackTrace();
            }
        });
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;
        mc.execute(() -> {
            try {
                if (mc.screen == Onepop.getModuleClick()) {
                    mc.setScreen(null);
                }
            } catch (Throwable ignored) {}
        });
    }
}
