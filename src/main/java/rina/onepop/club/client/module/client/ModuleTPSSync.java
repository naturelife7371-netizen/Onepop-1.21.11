package rina.onepop.club.client.module.client;

import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.event.network.PacketEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * @author SrRina
 * @since 24/02/2021 at 12:15
 **/
@Registry(name = "TPS Sync", tag = "TPSSync", description = "Sync client actions with TPS.", category = ModuleCategory.CLIENT)
public class ModuleTPSSync extends Module {
    public static ModuleTPSSync INSTANCE;

    private final float[] samples = new float[20];
    private int index;
    private long lastTime = -1L;

    public ModuleTPSSync() {
        INSTANCE = this;
        for (int i = 0; i < this.samples.length; i++) {
            this.samples[i] = 20.0f;
        }
    }

    public static float getTPS() {
        if (INSTANCE == null) {
            return 20.0f;
        }
        return INSTANCE.getCurrentTPS();
    }

    public float getCurrentTPS() {
        float total = 0.0f;
        int count = 0;
        for (float tick : this.samples) {
            if (tick > 0.0f) {
                total += tick;
                count++;
            }
        }

        if (count == 0) {
            return 20.0f;
        }

        return Math.min(20.0f, total / (float) count);
    }

    @Override
    public void onEnable() {
        this.lastTime = -1L;
        this.index = 0;
        for (int i = 0; i < this.samples.length; i++) {
            this.samples[i] = 20.0f;
        }
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) {
            this.lastTime = -1L;
        }
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }

    @Listener
    public void onPacketReceive(PacketEvent.Receive event) {
        if (event == null || event.getPacket() == null) {
            return;
        }

        if (event.getPacket() instanceof ClientboundSetTimePacket) {
            long now = System.currentTimeMillis();
            if (this.lastTime != -1L) {
                float deltaSeconds = (now - this.lastTime) / 1000.0f;
                if (deltaSeconds > 0.0f) {
                    float tps = 20.0f / deltaSeconds;
                    this.samples[this.index % this.samples.length] = Math.max(0.0f, Math.min(20.0f, tps));
                    this.index++;
                }
            }
            this.lastTime = now;
        }
    }
}
