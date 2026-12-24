package rina.onepop.club.client.gui.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;

import java.util.ArrayList;
import java.util.List;

public class ModuleClickGUI extends Screen {
    private final List<ModuleCategory> cats = new ArrayList<>();
    private final boolean[] open;
    private int scroll;
    private boolean mouseWasDown;
    private boolean rightWasDown;

    public ModuleClickGUI() {
        super(Component.literal("Onepop ClickGUI"));
        for (ModuleCategory c : ModuleCategory.values()) cats.add(c);
        open = new boolean[cats.size()];
        for (int i = 0; i < open.length; i++) open[i] = true;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        net.minecraft.client.gui.Font f = this.font != null ? this.font : Minecraft.getInstance().font;
        if (f == null) return;
        g.fill(0, 0, this.width, this.height, 0x88000000);

        long handle = Minecraft.getInstance().getWindow().handle();
        boolean mouseDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rightDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean clickL = mouseDown && !mouseWasDown;
        boolean clickR = rightDown && !rightWasDown;
        mouseWasDown = mouseDown;
        rightWasDown = rightDown;

        int x = 10;
        for (int ci = 0; ci < cats.size(); ci++) {
            ModuleCategory cat = cats.get(ci);
            int y = 10 - scroll;
            int w = 110;
            g.fill(x, y, x + w, y + 14, 0xCC7A00AA);
            g.drawString(f, cat.name() + (open[ci] ? " -" : " +"), x + 4, y + 3, 0xFFFFFFFF, false);
            if ((clickL || clickR) && mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + 14) {
                open[ci] = !open[ci];
                clickL = false; clickR = false;
            }
            y += 14;
            if (open[ci]) {
                List<Module> mods = Onepop.getModuleManager().get(cat);
                for (Module m : mods) {
                    int bg = m.isEnabled() ? 0xAA2E7D32 : 0xAA222222;
                    if (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + 12) bg = m.isEnabled() ? 0xCC43A047 : 0xCC444444;
                    g.fill(x, y, x + w, y + 12, bg);
                    String name = m.getTag();
                    if (name == null || name.isEmpty()) name = m.getName();
                    g.drawString(f, name, x + 4, y + 2, 0xFFFFFFFF, false);
                    if (clickL && mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + 12) {
                        m.toggle();
                        clickL = false;
                    }
                    y += 12;
                }
            }
            x += w + 6;
            if (x + w > this.width - 10) {
                // keep simple; categories will fit most screens
            }
        }
        g.drawString(f, "Left click: toggle module | Click header: collapse | ESC: close", 10, this.height - 12, 0xFFCCCCCC, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean shouldCloseOnEsc() { return true; }

    @Override
    public void onClose() {
        try {
            rina.onepop.club.client.module.client.ModuleClickGUI m = rina.onepop.club.client.module.client.ModuleClickGUI.INSTANCE;
            if (m != null && m.isEnabled()) m.setDisabled();
        } catch (Throwable ignored) {}
        super.onClose();
    }

    @Override
    protected void init() {
        super.init();
    }

    // compatibility stubs
    public void setClosingGUI(boolean v) {}
    public void setDocking(boolean v) {}
    public void initGui() { this.init(); }
}
