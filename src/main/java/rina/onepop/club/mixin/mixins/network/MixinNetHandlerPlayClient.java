package rina.onepop.club.mixin.mixins.network;

import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.command.Command;
import rina.onepop.club.api.command.management.CommandManager;
import rina.onepop.club.api.util.chat.ChatUtil;
import net.minecraft.ChatFormatting;

@Mixin(ClientPacketListener.class)
public class MixinNetHandlerPlayClient {
    @Inject(method = "sendChat", at = @At("HEAD"), cancellable = true, require = 0)
    private void onepop(String message, CallbackInfo ci) {
        try {
            if (message == null) return;
            String prefix = CommandManager.getCommandPrefix().getPrefix();
            if (prefix != null && message.startsWith(prefix)) {
                ci.cancel();
                ChatUtil.malloc(message);
                String[] args = Onepop.getCommandManager().split(message);
                if (args.length == 0 || args[0] == null || args[0].isEmpty()) return;
                Command commandRequested = CommandManager.get(args[0]);
                if (commandRequested != null) {
                    commandRequested.onCommand(args);
                } else {
                    ChatUtil.print(Onepop.CHAT + ChatFormatting.RED + "Unknown command. Try help for a list commands");
                }
            }
        } catch (Throwable ignored) {}
    }
}
