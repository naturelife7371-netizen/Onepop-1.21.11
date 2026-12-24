package rina.onepop.club.client.module.misc;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;

import java.util.UUID;

@Registry(name = "Fakeplayer Module", tag = "FakePlayer", description = "Fakeplayer module, muscle!", category = ModuleCategory.MISC)
public class ModuleFakeplayer extends Module {
    private RemotePlayer fakePlayer;
    private int fakeId = -1;

    public ModuleFakeplayer() {
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            this.setDisabled();
            return;
        }

        try {
            GameProfile profile = new GameProfile(UUID.randomUUID(), mc.player.getName().getString());
            RemotePlayer fake = new RemotePlayer(mc.level, profile);

            fake.copyPosition(mc.player);
            fake.setYRot(mc.player.getYRot());
            fake.setXRot(mc.player.getXRot());
            fake.yBodyRot = mc.player.yBodyRot;
            fake.yHeadRot = mc.player.yHeadRot;
            fake.setHealth(mc.player.getHealth());
            fake.setAbsorptionAmount(mc.player.getAbsorptionAmount());

            mc.level.addEntity(fake);

            this.fakePlayer = fake;
            this.fakeId = fake.getId();
        } catch (Throwable t) {
            t.printStackTrace();
            this.fakePlayer = null;
            this.fakeId = -1;
            this.setDisabled();
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        try {
            if (mc.level != null && this.fakePlayer != null) {
                try {
                    this.fakePlayer.discard();
                } catch (Throwable ignored) {
                }

                try {
                    mc.level.removeEntity(this.fakeId, Entity.RemovalReason.DISCARDED);
                } catch (Throwable ignored) {
                    // Mapping/signature differences or already-removed entity should not crash.
                }
            }
        } catch (Throwable t) {
            t.printStackTrace();
        } finally {
            this.fakePlayer = null;
            this.fakeId = -1;
        }
    }
}
