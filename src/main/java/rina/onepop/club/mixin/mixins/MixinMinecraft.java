package rina.onepop.club.mixin.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rina.onepop.club.Onepop;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.event.underground.DisplayScreenEvent;
import rina.onepop.club.client.module.misc.ModuleMultitask;
import rina.onepop.club.mixin.interfaces.IMinecraft;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft implements IMinecraft {
    @Shadow
    public LocalPlayer player;

    @Shadow
    public MultiPlayerGameMode gameMode;

    @Inject(method = "setScreen", at = @At("RETURN"))
    public void onSetScreen(Screen screen, CallbackInfo ci) {
        final DisplayScreenEvent event = new DisplayScreenEvent(screen);
        Onepop.getPomeloEventManager().dispatchEvent(event);
    }

    @Accessor("rightClickDelay")
    @Override
    public abstract void setRightClickDelayTimer(int delay);

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo callbackInfo) {
        Onepop.getPomeloEventManager().dispatchEvent(new RunTickEvent());
    }

    @Inject(method = "stop", at = @At("HEAD"))
    private void onStop(CallbackInfo ci) {
        Onepop.shutdown();
    }

    @Redirect(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean isHandActive(LocalPlayer player) {
        return !ModuleMultitask.INSTANCE.isEnabled() && this.player.isUsingItem();
    }

    @Redirect(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;isDestroying()Z"))
    private boolean isHittingBlock(MultiPlayerGameMode gameMode) {
        return !ModuleMultitask.INSTANCE.isEnabled() && this.gameMode.isDestroying();
    }
}
