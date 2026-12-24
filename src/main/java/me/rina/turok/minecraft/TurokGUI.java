package me.rina.turok.minecraft;

import me.rina.turok.hardware.mouse.TurokMouse;
import me.rina.turok.render.opengl.TurokGL;
import me.rina.turok.render.opengl.TurokShaderGL;
import me.rina.turok.util.TurokClass;
import me.rina.turok.util.TurokDisplay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.opengl.GL11;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @author SrRina
 * @since 07/01/2021 at 12:41
 **/
@TurokGUI.GUI(name = "HDU editor")
public class TurokGUI extends Screen {
    private final String name;
    private final String author;

    protected Minecraft mc = Minecraft.getInstance();
    protected TurokMouse mouse;
    protected TurokDisplay display;

    protected float partialTicks;

    public TurokGUI() {
        super(Component.literal("Turok GUI"));
        GUI meta = get();
        this.name = meta != null ? meta.name() : "Random";
        this.author = meta != null ? meta.author() : "Random";

        this.mc = Minecraft.getInstance();
        this.mouse = new TurokMouse();
        this.display = new TurokDisplay(this.mc);

        TurokShaderGL.init(this.display, this.mouse);
        this.init();
    }

    @Retention(RetentionPolicy.RUNTIME)
    public @interface GUI {
        String name() default "Random";
        String author() default "Random";
    }

    public final GUI get() {
        if (TurokClass.isAnnotationPreset(getClass(), GUI.class)) {
            return getClass().getAnnotation(GUI.class);
        }

        return null;
    }

    public String getName() {
        return name;
    }

    public String getAuthor() {
        return author;
    }

    public void setMouse(TurokMouse mouse) {
        this.mouse = mouse;
    }

    public TurokMouse getMouse() {
        return mouse;
    }

    public void setDisplay(TurokDisplay display) {
        this.display = display;
    }

    public TurokDisplay getDisplay() {
        return display;
    }

    public void setPartialTicks(float partialTicks) {
        this.partialTicks = partialTicks;
    }

    public float getPartialTicks() {
        return partialTicks;
    }

    /**
     * Init the GUI.
     */
    public void initGUI() {}

    /**
     * Calls when you want close the current GUI.
     */
    public void closeGUI() {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(null);
    }

    /**
     * Pause game when GUI is enabled.
     */
    public boolean pauseGameWhenActive() {
        return false;
    }

    /**
     * When GUI is opened this is called.
     */
    public void onOpen() {}

    /**
     * When GUI close this is called.
     */
    public void onCloseGUI() {}

    /**
     * Use for get current keyboard character or key pressed.
     */
    public void onKeyboard(char character, int key) {}

    /**
     * Mouse up button event.
     */
    public void onMouseClicked(int button) {}

    /**
     * Mouse down button event.
     */
    public void onMouseReleased(int button) {}

    /**
     * Current render to GUI.
     */
    public void onRender() {}

    @Override
    public boolean isPauseScreen() {
        return pauseGameWhenActive();
    }

    @Override
    public void init() {
        super.init();
        this.mc = Minecraft.getInstance();
        this.initGUI();
        this.onOpen();
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        this.onKeyboard(codePoint, -1);
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        this.onKeyboard((char) 0, keyCode);
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.onMouseClicked(button);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.onMouseReleased(button);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.display = new TurokDisplay(Minecraft.getInstance());
        TurokShaderGL.init(this.display, this.mouse);

        this.mouse.setPos(mouseX, mouseY);
        this.partialTicks = partialTicks;

        TurokGL.pushMatrix();
        TurokGL.translate(this.display.getWidth(), this.display.getHeight());
        TurokGL.scale(0.5f, 0.5f, 0.5f);
        TurokGL.popMatrix();
        TurokGL.disable(GL11.GL_TEXTURE_2D);

        this.onRender();

        TurokGL.enable(GL11.GL_TEXTURE_2D);
        TurokGL.disable(GL11.GL_TEXTURE_2D);
        TurokGL.disable(GL11.GL_BLEND);
        TurokGL.enable(GL11.GL_TEXTURE_2D);
        TurokGL.color(255, 255, 255);

        super.render(graphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public void onClose() {
        this.onCloseGUI();
        super.onClose();
    }
}
