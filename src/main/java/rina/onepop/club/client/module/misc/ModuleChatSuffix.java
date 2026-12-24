package rina.onepop.club.client.module.misc;

import net.minecraft.network.protocol.game.ServerboundChatPacket;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueString;
import rina.onepop.club.client.event.network.PacketEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;

@Registry(name = "Chat Suffix", tag = "ChatSuffix", description = "Send at end message the custom client suffix.", category = ModuleCategory.MISC)
public class ModuleChatSuffix extends Module {
    /* General */
    public static ValueString settingSuffix = new ValueString("Suffix", "Suffix", "Suffix to append.", " | onepop");
    public static ValueBoolean settingGreen = new ValueBoolean("Green", "Green", "Prefix with > for green text (where supported).", false);

    @Listener
    public void onPacketSend(PacketEvent.Send event) {
        if (!(event.getPacket() instanceof ServerboundChatPacket packet)) return;

        try {
            String msg = packet.message();
            if (msg == null) return;
            if (msg.startsWith("/") ) return; // commands (shouldn't be in chat packet, but safe)

            String suffix = settingSuffix.getValue();
            if (suffix == null || suffix.isEmpty()) return;

            String full = (settingGreen.getValue() ? "> " : "") + msg + suffix;
            // prevent double apply
            if (msg.endsWith(suffix)) return;

            ServerboundChatPacket replaced = rebuildChatPacket(packet, full);
            if (replaced != null) {
                event.setPacket(replaced);
            }
        } catch (Throwable ignored) {
        }
    }

    private ServerboundChatPacket rebuildChatPacket(ServerboundChatPacket original, String newMessage) {
        try {
            // Record (1.19.3+)
            if (original.getClass().isRecord()) {
                RecordComponent[] comps = original.getClass().getRecordComponents();
                Object[] args = new Object[comps.length];
                Class<?>[] types = new Class<?>[comps.length];
                for (int i = 0; i < comps.length; i++) {
                    types[i] = comps[i].getType();
                    Object val = comps[i].getAccessor().invoke(original);
                    if (i == 0 && comps[i].getType() == String.class) {
                        val = newMessage;
                    } else if (comps[i].getName().equals("message") && comps[i].getType() == String.class) {
                        // ensure message field replaced
                        val = newMessage;
                    }
                    // if first component wasn't message but name matches
                    args[i] = val;
                }
                // If we replaced by index 0 but name wasn't message, also fix by name
                for (int i = 0; i < comps.length; i++) {
                    if (comps[i].getName().equals("message") && comps[i].getType() == String.class) {
                        args[i] = newMessage;
                    }
                }

                Constructor<?> ctor = original.getClass().getDeclaredConstructor(types);
                ctor.setAccessible(true);
                Object obj = ctor.newInstance(args);
                if (obj instanceof ServerboundChatPacket p) return p;
            }
        } catch (Throwable ignored) {
        }

        try {
            // fallback: try common constructor (String, Instant, long, MessageSignature, LastSeenMessages.Update)
            for (Constructor<?> ctor : original.getClass().getDeclaredConstructors()) {
                Class<?>[] p = ctor.getParameterTypes();
                if (p.length >= 1 && p[0] == String.class) {
                    Object[] args = new Object[p.length];
                    // try to read record-like accessors or fields
                    args[0] = newMessage;
                    // fill rest from accessors by name
                    RecordComponent[] comps = original.getClass().isRecord() ? original.getClass().getRecordComponents() : new RecordComponent[0];
                    // best effort for common 5-arg chat packet
                    if (comps.length == p.length) {
                        for (int i = 0; i < comps.length; i++) {
                            Object val = comps[i].getAccessor().invoke(original);
                            args[i] = comps[i].getName().equals("message") ? newMessage : val;
                        }
                        ctor.setAccessible(true);
                        Object obj = ctor.newInstance(args);
                        if (obj instanceof ServerboundChatPacket sp) return sp;
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        return null;
    }
}
