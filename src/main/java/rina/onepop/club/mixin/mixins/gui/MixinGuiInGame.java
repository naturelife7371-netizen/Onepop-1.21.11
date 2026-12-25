package rina.onepop.club.mixin.mixins.gui;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.client.module.client.ModuleHUD;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Mixin(Gui.class)
public class MixinGuiInGame {
    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void onepop$render(GuiGraphics g, DeltaTracker deltaTracker, CallbackInfo ci) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.options == null || mc.options.hideGui || mc.font == null) return;
            if (Onepop.getModuleManager() == null) return;

            int color = ModuleHUD.getHudColor();
            boolean hudEnabled = ModuleHUD.INSTANCE != null && ModuleHUD.INSTANCE.isEnabled();
            boolean watermark = hudEnabled && ModuleHUD.showWatermark();
            boolean array = hudEnabled && ModuleHUD.showArrayList();
            boolean coords = hudEnabled && ModuleHUD.showCoordinates();

            if (watermark) {
                g.drawString(mc.font, "Onepop 2.0.0", 4, 4, color, true);
            }

            if (array) {
                List<Module> enabled = Onepop.getModuleManager().getModuleList().stream()
                        .filter(m -> m != null && m.isEnabled() && m.shouldRenderOnArrayList())
                        .sorted(Comparator.comparingInt((Module m) -> {
                            String n = (m.getTag() == null || m.getTag().isEmpty()) ? m.getName() : m.getTag();
                            return mc.font.width(n == null ? "" : n);
                        }).reversed())
                        .collect(Collectors.toList());
                int y = 4;
                for (Module m : enabled) {
                    String name = (m.getTag() == null || m.getTag().isEmpty()) ? m.getName() : m.getTag();
                    if (name == null) name = "";
                    int w = mc.font.width(name);
                    int x = mc.getWindow().getGuiScaledWidth() - w - 4;
                    g.fill(x - 2, y - 1, x + w + 2, y + 9, 0x66000000);
                    g.drawString(mc.font, name, x, y, color, true);
                    y += 10;
                }
            }

            if (coords) {
                String c = ModuleHUD.getCoordinatesText();
                if (c != null && !c.isEmpty()) {
                    int y = mc.getWindow().getGuiScaledHeight() - 10;
                    g.drawString(mc.font, c, 4, y, color, true);
                }
            }

            // let modules draw custom 2d if they implement
            for (Module m : Onepop.getModuleManager().getModuleList()) {
                if (m != null && m.isEnabled()) {
                    try { m.onRender2D(); } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
    }
}

