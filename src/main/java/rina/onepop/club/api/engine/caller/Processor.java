package rina.onepop.club.api.engine.caller;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;

/**
 * @author SrRina
 * @since 15/07/2021 at 00:08
 **/
public class Processor {
    public static Tesselator INSTANCE;

    private BufferBuilder bufferMemory;

    public void setBuffer() {
        INSTANCE = Tesselator.getInstance();

        this.bufferMemory = INSTANCE.getBuffer();
    }

    public void unsetBuffer() {
        if (this.bufferMemory == null) {
            return;
        }

        INSTANCE.draw();
    }

    public BufferBuilder work() {
        return this.bufferMemory;
    }
}
