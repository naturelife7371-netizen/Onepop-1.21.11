package me.rina.turok.hardware.mouse;

/**
 * @author Rina.
 * @since 02/10/2020.
 */
public class TurokMouse {
    public final static int BUTTON_LEFT   = 0;
    public final static int BUTTON_MIDDLE = 2;
    public final static int BUTTON_RIGHT  = 1;

    private int scroll;

    private int x;
    private int y;

    public TurokMouse() {}

    public void setPos(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setCursorPos(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int[] getPos() {
        return new int[] {
                this.x, this.y
        };
    }

    public void setCursorX(int x) {
        this.x = x;
    }

    public int getX() {
        return x;
    }

    public void setCursorY(int y) {
        this.y = y;
    }

    public int getY() {
        return y;
    }

    public void setScroll(int scroll) {
        this.scroll = scroll;
    }

    public int getScroll() {
        return this.scroll;
    }

    public boolean hasWheel() {
        return true;
    }
}
