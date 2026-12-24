package rina.onepop.club.mixin.mixins.network;

import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Port stub: packet pipeline hooks need manual remap for 1.21.11.
 */
@Mixin(Connection.class)
public class MixinNetworkManager {
}
