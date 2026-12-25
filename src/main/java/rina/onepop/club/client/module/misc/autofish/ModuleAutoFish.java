package rina.onepop.club.client.module.misc.autofish;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.event.network.PacketEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.lang.reflect.Field;

@Registry(name = "Auto Fish", tag = "AutoFish", description = "Automatically fishes.", category = ModuleCategory.MISC)
public class ModuleAutoFish extends Module {
    /* General */
    public static ValueBoolean settingAutoCast = new ValueBoolean("Auto Cast", "AutoCast", "Automatically cast/recast the rod.", true);
    public static ValueNumber settingRecastDelay = new ValueNumber("Recast Delay", "RecastDelay", "Delay in ticks before recasting.", 10, 0, 40);
    public static ValueNumber settingCatchDelay = new ValueNumber("Catch Delay", "CatchDelay", "Delay in ticks after bite before reeling in.", 4, 0, 20);

    private boolean pendingRecast;
    private boolean pendingCatch;
    private int recastTicks;
    private int catchTicks;

    @Override
    public void onEnable() {
        reset();
    }

    @Override
    public void onDisable() {
        reset();
    }

    @Listener
    public void onPacketReceive(PacketEvent.Receive event) {
        if (!(event.getPacket() instanceof ClientboundSoundPacket packet)) return;
        if (NullUtil.isPlayerWorld()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (!isHoldingRod(mc)) return;

        try {
            // In 1.21.x getSound() returns Holder<SoundEvent>
            Object soundHolder = packet.getSound();
            Object sound = soundHolder;
            try {
                // Holder#value()
                java.lang.reflect.Method value = soundHolder.getClass().getMethod("value");
                sound = value.invoke(soundHolder);
            } catch (Throwable ignored) {
            }

            if (sound == SoundEvents.FISHING_BOBBER_SPLASH) {
                FishingHook hook = mc.player.fishing;
                if (hook != null) {
                    // ensure splash is near our hook
                    double dx = packet.getX() - hook.getX();
                    double dy = packet.getY() - hook.getY();
                    double dz = packet.getZ() - hook.getZ();
                    if ((dx * dx + dy * dy + dz * dz) <= 4.0D) {
                        pendingCatch = true;
                        catchTicks = settingCatchDelay.getValue().intValue();
                        this.status("Bite");
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) {
            reset();
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        if (!isHoldingRod(mc)) {
            // don't spam actions when not holding rod
            this.status("No Rod");
            return;
        }

        FishingHook hook = mc.player.fishing;

        // Fallback bite detection via reflection (biting/caughtFish)
        if (!pendingCatch && !pendingRecast && hook != null && isBiting(hook)) {
            pendingCatch = true;
            catchTicks = settingCatchDelay.getValue().intValue();
            this.status("Bite");
        }

        if (pendingCatch) {
            if (catchTicks-- > 0) return;
            // reel in
            useRod(mc);
            pendingCatch = false;
            if (settingAutoCast.getValue()) {
                pendingRecast = true;
                recastTicks = settingRecastDelay.getValue().intValue();
                this.status("Recast");
            } else {
                this.status("Idle");
            }
            return;
        }

        if (pendingRecast) {
            if (recastTicks-- > 0) return;
            if (mc.player.fishing == null) {
                useRod(mc);
            }
            pendingRecast = false;
            this.status("Fishing");
            return;
        }

        // Auto cast when no hook
        if (hook == null && settingAutoCast.getValue()) {
            pendingRecast = true;
            recastTicks = settingRecastDelay.getValue().intValue();
            this.status("Cast");
        } else if (hook != null) {
            this.status("Fishing");
        }
    }

    private boolean isHoldingRod(Minecraft mc) {
        return isRod(mc.player.getMainHandItem()) || isRod(mc.player.getOffhandItem());
    }

    private boolean isRod(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof FishingRodItem;
    }

    private void useRod(Minecraft mc) {
        try {
            InteractionHand hand = isRod(mc.player.getMainHandItem()) ? InteractionHand.MAIN_HAND :
                    (isRod(mc.player.getOffhandItem()) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            if (mc.gameMode != null) {
                mc.gameMode.useItem(mc.player, hand);
            }
            mc.player.swing(hand);
        } catch (Throwable ignored) {
        }
    }

    private boolean isBiting(FishingHook hook) {
        try {
            // Mojang mappings often: "biting" boolean, or "syncronizedRandom" etc not reliable.
            for (String name : new String[]{"biting", "caughtFish", "bitingTime"}) {
                Field f = findField(hook.getClass(), name);
                if (f != null) {
                    f.setAccessible(true);
                    if (f.getType() == boolean.class) {
                        if (f.getBoolean(hook)) return true;
                    } else if (f.getType() == int.class && name.equals("bitingTime")) {
                        if (f.getInt(hook) > 0) return true;
                    }
                }
            }

            // EntityData fallback: DATA_BITING (private static) - risky, skip
        } catch (Throwable ignored) {
        }
        return false;
    }

    private void reset() {
        pendingRecast = false;
        pendingCatch = false;
        recastTicks = 0;
        catchTicks = 0;
        this.status(null);
    }

    private static Field findField(Class<?> clazz, String name) {
        Class<?> c = clazz;
        while (c != null && c != Object.class) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            }
        }
        return null;
    }
}
