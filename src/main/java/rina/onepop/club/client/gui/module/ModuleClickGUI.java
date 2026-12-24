package rina.onepop.club.client.gui.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.setting.Setting;
import rina.onepop.club.api.setting.value.Smooth;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueBind;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.setting.value.ValueString;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ModuleClickGUI extends Screen {
    private final List<ModuleCategory> cats = new ArrayList<>();
    private final boolean[] open;
    private final Set<Module> expanded = new HashSet<>();
    private int scroll;
    private boolean mouseWasDown;
    private boolean rightWasDown;
    private double pendingScroll;

    public ModuleClickGUI() {
        super(Component.literal("Onepop ClickGUI"));
        for (ModuleCategory c : ModuleCategory.values()) cats.add(c);
        open = new boolean[cats.size()];
        for (int i = 0; i < open.length; i++) open[i] = true;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        this.pendingScroll += verticalAmount;
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        net.minecraft.client.gui.Font f = this.font != null ? this.font : Minecraft.getInstance().font;
        if (f == null) return;
        g.fill(0, 0, this.width, this.height, 0x88000000);
        if (Onepop.getModuleManager() == null) {
            g.drawString(f, "Module manager not ready", 10, 20, 0xFFFF5555, false);
            super.render(g, mouseX, mouseY, partialTick);
            return;
        }

        long handle = Minecraft.getInstance().getWindow().handle();
        boolean mouseDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rightDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean clickL = mouseDown && !mouseWasDown;
        boolean clickR = rightDown && !rightWasDown;
        mouseWasDown = mouseDown;
        rightWasDown = rightDown;

        double scrollDelta = this.pendingScroll;
        this.pendingScroll = 0;

        int x = 10;
        int totalBottom = 0;
        for (int ci = 0; ci < cats.size(); ci++) {
            ModuleCategory cat = cats.get(ci);
            int y = 10 - scroll;
            int w = 120;
            g.fill(x, y, x + w, y + 14, 0xCC7A00AA);
            g.drawString(f, cat.name() + (open[ci] ? " -" : " +"), x + 4, y + 3, 0xFFFFFFFF, false);
            if ((clickL || clickR) && inside(mouseX, mouseY, x, y, w, 14)) {
                open[ci] = !open[ci];
                clickL = false;
                clickR = false;
            }
            y += 14;
            if (open[ci]) {
                List<Module> mods = Onepop.getModuleManager().get(cat);
                if (mods != null) {
                    for (Module m : mods) {
                        if (m == null) continue;
                        int bg = m.isEnabled() ? 0xAA2E7D32 : 0xAA222222;
                        boolean hovered = inside(mouseX, mouseY, x, y, w, 12);
                        if (hovered) bg = m.isEnabled() ? 0xCC43A047 : 0xCC444444;
                        g.fill(x, y, x + w, y + 12, bg);
                        String name = m.getTag();
                        if (name == null || name.isEmpty()) name = m.getName();
                        String suffix = (m.getSettingList() != null && !m.getSettingList().isEmpty()) ? (expanded.contains(m) ? " <" : " >") : "";
                        g.drawString(f, trimToWidth(f, name + suffix, w - 8), x + 4, y + 2, 0xFFFFFFFF, false);
                        if (clickL && hovered) {
                            m.toggle();
                            clickL = false;
                        } else if (clickR && hovered) {
                            if (m.getSettingList() != null && !m.getSettingList().isEmpty()) {
                                if (expanded.contains(m)) expanded.remove(m); else expanded.add(m);
                            }
                            clickR = false;
                        }
                        y += 12;

                        if (expanded.contains(m) && m.getSettingList() != null) {
                            for (Setting s : m.getSettingList()) {
                                if (s == null || !s.isEnabled()) continue;
                                boolean sh = inside(mouseX, mouseY, x, y, w, 11);
                                int sbg = sh ? 0xCC3A3A3A : 0xAA1A1A1A;
                                g.fill(x + 2, y, x + w, y + 11, sbg);
                                String line = formatSetting(s);
                                g.drawString(f, trimToWidth(f, line, w - 10), x + 6, y + 2, colorForSetting(s), false);

                                if (s instanceof ValueBoolean) {
                                    if (clickL && sh) {
                                        ((ValueBoolean) s).setValue(!((ValueBoolean) s).getValue());
                                        clickL = false;
                                    }
                                } else if (s instanceof ValueEnum) {
                                    if (clickL && sh) {
                                        cycleEnum((ValueEnum) s, 1);
                                        clickL = false;
                                    } else if (clickR && sh) {
                                        cycleEnum((ValueEnum) s, -1);
                                        clickR = false;
                                    }
                                } else if (s instanceof ValueNumber) {
                                    if (sh && scrollDelta != 0) {
                                        adjustNumber((ValueNumber) s, scrollDelta > 0 ? 1 : -1);
                                    }
                                    if (clickL && sh) {
                                        adjustNumber((ValueNumber) s, 1);
                                        clickL = false;
                                    } else if (clickR && sh) {
                                        adjustNumber((ValueNumber) s, -1);
                                        clickR = false;
                                    }
                                }

                                y += 11;
                            }
                        }
                    }
                }
            }
            if (y > totalBottom) totalBottom = y;
            x += w + 6;
            // keep simple: categories flow horizontally
        }

        // Apply scroll for GUI navigation when not consumed by a number setting hover.
        if (scrollDelta != 0) {
            // if mouse wasn't over a number setting we would have consumed? we didn't track that globally.
            // simple heuristic: scroll the view when not hovering any expanded number setting
            if (!isHoveringNumberSetting(mouseX, mouseY)) {
                this.scroll -= (int) (scrollDelta * 12);
                if (this.scroll < 0) this.scroll = 0;
                int maxScroll = Math.max(0, (totalBottom + this.scroll) - (this.height - 20));
                if (this.scroll > maxScroll) this.scroll = maxScroll;
            }
        }

        g.drawString(f, "LClick: toggle | RClick module: settings | R/LClick enum/num: adjust | Scroll num: adjust | ESC: close", 10, this.height - 12, 0xFFCCCCCC, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private boolean isHoveringNumberSetting(int mouseX, int mouseY) {
        // lightweight re-check: approximate by scanning layout; cheap enough for this small GUI
        int x = 10;
        for (int ci = 0; ci < cats.size(); ci++) {
            int y = 10 - scroll;
            int w = 120;
            y += 14;
            if (open[ci]) {
                List<Module> mods = Onepop.getModuleManager().get(cats.get(ci));
                if (mods != null) {
                    for (Module m : mods) {
                        if (m == null) continue;
                        y += 12;
                        if (expanded.contains(m) && m.getSettingList() != null) {
                            for (Setting s : m.getSettingList()) {
                                if (s == null || !s.isEnabled()) continue;
                                if (s instanceof ValueNumber && inside(mouseX, mouseY, x, y, w, 11)) return true;
                                y += 11;
                            }
                        }
                    }
                }
            }
            x += w + 6;
            // keep simple: categories flow horizontally
        }
        return false;
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static String trimToWidth(net.minecraft.client.gui.Font f, String s, int maxWidth) {
        if (s == null) return "";
        if (f.width(s) <= maxWidth) return s;
        String dots = "...";
        int avail = maxWidth - f.width(dots);
        if (avail <= 0) return dots;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            String next = out.toString() + s.charAt(i);
            if (f.width(next) > avail) break;
            out.append(s.charAt(i));
        }
        return out + dots;
    }

    private static String formatSetting(Setting s) {
        String n = s.getName() == null ? s.getTag() : s.getName();
        if (s instanceof ValueBoolean) {
            return n + ": " + (((ValueBoolean) s).getValue() ? "ON" : "OFF");
        }
        if (s instanceof ValueEnum) {
            ValueEnum e = (ValueEnum) s;
            String v = e.getValue() != null ? e.getValue().name() : "-";
            return n + ": " + v;
        }
        if (s instanceof ValueNumber) {
            return n + ": " + formatNumber((ValueNumber) s);
        }
        if (s instanceof ValueBind) {
            ValueBind b = (ValueBind) s;
            String k = b.getKeyCode() == -1 ? "NONE" : String.valueOf(b.getKeyCode());
            return n + ": " + k;
        }
        if (s instanceof ValueString) {
            String v = ((ValueString) s).getValue();
            return n + ": " + (v == null ? "" : v);
        }
        if (s instanceof ValueColor) {
            ValueColor c = (ValueColor) s;
            return n + ": RGBA(" + c.getR() + "," + c.getG() + "," + c.getB() + "," + c.getA() + ")";
        }
        return n;
    }

    private static int colorForSetting(Setting s) {
        if (s instanceof ValueBoolean) return ((ValueBoolean) s).getValue() ? 0xFF7CFF7C : 0xFFFF7C7C;
        if (s instanceof ValueEnum) return 0xFFFFCC66;
        if (s instanceof ValueNumber) return 0xFF7CCBFF;
        if (s instanceof ValueBind) return 0xFFCCCCCC;
        if (s instanceof ValueColor) {
            try {
                ValueColor c = (ValueColor) s;
                return (0xFF << 24) | ((c.getR() & 0xFF) << 16) | ((c.getG() & 0xFF) << 8) | (c.getB() & 0xFF);
            } catch (Throwable ignored) {}
        }
        return 0xFFDDDDDD;
    }

    private static String formatNumber(ValueNumber n) {
        Number v = n.getValue();
        if (v == null) return "0";
        if (n.getSmooth() == Smooth.INTEGER || v instanceof Integer) {
            return String.valueOf(v.intValue());
        }
        double d = v.doubleValue();
        if (Math.abs(d - Math.rint(d)) < 0.0001) return String.valueOf((long) Math.rint(d));
        return String.format(java.util.Locale.US, "%.2f", d);
    }

    private static void adjustNumber(ValueNumber n, int dir) {
        if (n.getValue() == null) return;
        double step = (n.getSmooth() == Smooth.INTEGER) ? 1.0 : 0.1;
        // heuristic: if range is large ints, step 1; if small floats, 0.1
        double min = n.getMinimum() != null ? n.getMinimum().doubleValue() : -Double.MAX_VALUE;
        double max = n.getMaximum() != null ? n.getMaximum().doubleValue() : Double.MAX_VALUE;
        double val = n.getValue().doubleValue();
        double next = val + (step * dir);
        if (next < min) next = min;
        if (next > max) next = max;

        if (n.getSmooth() == Smooth.INTEGER) {
            n.setValue((int) Math.round(next));
        } else {
            // preserve float-ness reasonably
            Number cur = n.getValue();
            if (cur instanceof Float) n.setValue((float) next);
            else n.setValue(next);
        }
    }

    private static void cycleEnum(ValueEnum e, int dir) {
        List<Enum<?>> list = e.getValueList();
        if (list == null || list.isEmpty()) return;
        int idx = e.getIndex();
        int size = list.size();
        int next = ((idx + dir) % size + size) % size;
        e.setIndex(next);
        e.setValue(list.get(next));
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




