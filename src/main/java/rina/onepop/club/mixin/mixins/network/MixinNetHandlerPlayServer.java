package rina.onepop.club.mixin.mixins.network;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Port stub: 1.12 server packet hooks need manual remap for 1.21.11.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MixinNetHandlerPlayServer {
}
