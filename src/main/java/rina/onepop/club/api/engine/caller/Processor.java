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
        // 1.21+: BufferBuilder is obtained via Tesselator.begin(mode, format).
        this.bufferMemory = null;
    }

    public void unsetBuffer() {
        // no-op (legacy immediate draw removed in 1.21+)
    }

    public BufferBuilder work() {
        return this.bufferMemory;
    }
}
