package rina.onepop.club.api.util.chat;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import rina.onepop.club.Onepop;

/**
 * @author SrRina
 * @since 15/11/20 at 9:43pm
 */
public class ChatUtil {
    public static void print(String message) {
        Minecraft mc = Onepop.getMinecraft();
        if (mc == null || mc.gui == null || mc.gui.getChat() == null) {
            return;
        }

        String formatedMessage = ChatFormatting.GRAY + message;
        mc.gui.getChat().addMessage(Component.literal(formatedMessage));
    }

    public static void refreshPrint(String message) {
        // 1.21 chat does not expose the old 1.12 delete-by-id path; fall back to a normal print.
        print(message);
    }

    public static void malloc(String message) {
        Minecraft mc = Onepop.getMinecraft();
        if (mc == null || mc.gui == null || mc.gui.getChat() == null) {
            return;
        }

        mc.gui.getChat().addRecentChat(message);
    }

    public static void message(String message) {
        Minecraft mc = Onepop.getMinecraft();
        if (mc == null || mc.getConnection() == null) {
            return;
        }

        mc.getConnection().sendChat(message);
    }
}
