package rina.onepop.club.client.rpc;

import club.minnced.discord.rpc.DiscordEventHandlers;
import club.minnced.discord.rpc.DiscordRPC;
import club.minnced.discord.rpc.DiscordRichPresence;
import rina.onepop.club.Onepop;
import rina.onepop.club.client.module.client.ModuleRPC;
import net.minecraft.client.Minecraft;

public class RPC {
    public final DiscordRPC discordRPC;
    public DiscordRichPresence discordPresence;

    public final Minecraft mc = Minecraft.getInstance();

    public String detailOption1;
    public String detailOption2;
    public String detailOption3;
    public String detailOption4;

    // State.
    public String stateOption1;
    public String stateOption2;
    public String stateOption3;
    public String stateOption4;

    private volatile boolean running;
    private Thread thread;

    public RPC() {
        this.discordRPC = DiscordRPC.INSTANCE;
        this.discordPresence = new DiscordRichPresence();

        this.detailOption1 = "";
        this.detailOption2 = "";
        this.detailOption3 = "";
        this.detailOption4 = "";

        this.stateOption1 = "";
        this.stateOption2 = "";
        this.stateOption3 = "";
        this.stateOption4 = "";
    }

    public synchronized void stop() {
        this.running = false;

        try {
            if (this.thread != null) {
                this.thread.interrupt();
            }
        } catch (Throwable ignored) {
        }

        try {
            if (this.discordRPC != null) {
                this.discordRPC.Discord_Shutdown();
            }
        } catch (Throwable ignored) {
            // Native/discord issues should not crash the client.
        }

        this.thread = null;
    }

    public synchronized void run() {
        if (this.running) {
            return;
        }

        try {
            this.discordPresence = new DiscordRichPresence();

            final DiscordEventHandlers handler_ = new DiscordEventHandlers();
            this.discordRPC.Discord_Initialize("519692561443717130", handler_, true, "");

            // this.discordPresence.largeImageText = "1pop" + " " + Onepop.VERSION;
            this.discordPresence.largeImageKey = "discord";

            this.running = true;
            this.thread = new Thread(() -> {
                while (this.running && !Thread.currentThread().isInterrupted()) {
                    try {
                        this.updatePresence();
                    } catch (Throwable ignored) {
                        // Keep RPC safe; never crash game/runtime thread.
                    }

                    try {
                        Thread.sleep(4000L);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }, "RPC-Callback-Handler");
            this.thread.setDaemon(true);
            this.thread.start();
        } catch (Throwable t) {
            this.running = false;
            this.thread = null;
            // Missing native/discord runtime issues should not crash the client.
            t.printStackTrace();
        }
    }

    private void updatePresence() {
        if (this.discordRPC == null || this.discordPresence == null) {
            return;
        }

        if (mc.level == null || mc.player == null) {
            this.detailOption1 = "";
            this.detailOption2 = "sleeping on da 1pop.club";
            this.stateOption1 = "zzz";
        } else {
            this.detailOption1 = "";

            if (mc.hasSingleplayerServer()) {
                this.detailOption2 = "1popping some nn's";
                this.stateOption1 = "get 1popped kiddo";
            } else if (ModuleRPC.showName.getValue()) {
                final String ip = mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "unknown";
                this.detailOption2 = "1popping at " + ip;
                this.stateOption1 = mc.player.getName().getString() + " 1pop.club hittin' p100";
            } else {
                final String ip = mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "unknown";
                this.detailOption2 = "1popping at " + ip;
                this.stateOption1 = "1pop.club hittin' p100";
            }
        }

        String detail = this.detailOption1 + this.detailOption2 + this.detailOption3 + this.detailOption4;
        String state = this.stateOption1 + this.stateOption2 + this.stateOption3 + this.stateOption4;

        this.discordRPC.Discord_RunCallbacks();
        this.discordPresence.details = detail;
        this.discordPresence.state = state;
        this.discordRPC.Discord_UpdatePresence(this.discordPresence);
    }

    public String set(String presume) {
        return " " + presume;
    }
}
