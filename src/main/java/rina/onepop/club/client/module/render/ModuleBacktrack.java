package rina.onepop.club.client.module.render;

import com.mojang.authlib.GameProfile;
import me.rina.turok.util.TurokMath;
import me.rina.turok.util.TurokTick;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.event.network.PacketEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author SrRina
 * @since 02/08/2021 at 18:17
 *
 * 0 - Walking.
 * 1 - Pop.
 * 2 - Health.
 **/
@Registry(name = "Backtrack", tag = "Backtrack", description = "Interpolate the player movements & render them.", category = ModuleCategory.RENDER)
public class ModuleBacktrack extends Module {
    public static class Clone {
        private final Player player;
        private final TurokTick timer = new TurokTick();

        private final String tag;
        private int stage;
        private int type;

        private float alphaOne = 255;
        private float alphaTwo = 255;

        private float alphaThree = 255f;
        private float alphaFour = 255f;

        private Player cloneOne;
        private Player cloneTwo;

        private Player cloneThree;
        private Player cloneFour;

        private boolean finished;

        public Clone(Player player) {
            this.tag = player.getName().getString();
            this.player = player;

            this.timer.reset();
            this.stage = 0;
        }

        public void setType(int type) {
            this.type = type;
        }

        public int getType() {
            return type;
        }

        public Player getPlayer() {
            return player;
        }

        public String getTag() {
            return tag;
        }

        public boolean isFinished() {
            return finished;
        }

        public boolean isAlphaFinished() {
            if (this.stage == 2 && this.alphaOne <= 10) {
                return true;
            } else if (this.stage == 3 && this.alphaTwo <= 10) {
                return true;
            } else if (this.stage == 4 && this.alphaThree <= 10) {
                return true;
            } else if (this.stage == 5 && this.alphaFour <= 10) {
                return true;
            }

            return false;
        }

        public void updateAll() {
            if (this.stage == 0) {
                this.timer.reset();
                this.stage = 1;
            }

            if (this.timer.isPassedMS(ModuleBacktrack.settingDelay.getValue().intValue())) {
                if (this.stage == 4 && ModuleBacktrack.settingLimit.getValue().intValue() >= 4) {
                    this.cloneFour = this.addClone();
                    this.stage = 5;
                }

                if (this.stage == 3 && ModuleBacktrack.settingLimit.getValue().intValue() >= 3) {
                    this.cloneThree = this.addClone();
                    this.stage = 4;
                }

                if (this.stage == 2 && ModuleBacktrack.settingLimit.getValue().intValue() >= 2) {
                    this.cloneTwo = this.addClone();
                    this.stage = 3;
                }

                if (this.stage == 1 && ModuleBacktrack.settingLimit.getValue().intValue() >= 1) {
                    this.cloneOne = this.addClone();
                    this.stage = 2;
                }

                this.timer.reset();
            }

            this.finished = this.stage > ModuleBacktrack.settingLimit.getValue().intValue() && this.isAlphaFinished();
        }

        public ValueColor getColor() {
            switch (type) {
                case 0: {
                    return settingWalking;
                }

                case 1: {
                    return settingPop;
                }

                case 2: {
                    return settingHealth;
                }
            }

            return null;
        }

        public void renderAll(float partialTicks) {
            this.alphaOne = TurokMath.lerp(this.alphaOne, this.stage > 1 ? 0 : 255, partialTicks * 0.009f);
            this.alphaTwo = TurokMath.lerp(this.alphaTwo, this.stage > 2 ? 0 : 255, partialTicks * 0.009f);

            this.alphaThree = TurokMath.lerp(this.alphaThree, this.stage > 3 ? 0 : 255, partialTicks * 0.009f);
            this.alphaFour = TurokMath.lerp(this.alphaFour, this.stage > 4 ? 0 : 255, partialTicks * 0.009f);

            // Minimal stub: old 1.12 entity rendering path removed in 1.21.
        }

        public Player addClone() {
            if (!(this.player.level() instanceof net.minecraft.client.multiplayer.ClientLevel clientLevel)) {
                return null;
            }

            final RemotePlayer clone = new RemotePlayer(clientLevel, new GameProfile(UUID.randomUUID(), ""));
            clone.moveTo(this.player.getX(), this.player.getY(), this.player.getZ(), this.player.getYRot(), this.player.getXRot());
            return clone;
        }

        public void render(Entity entityIn, float alpha) {
            // Minimal stub: old 1.12 GL render path removed in 1.21.
        }
    }

    /* Misc. */
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Range of this shit", 16, 10, 24);
    public static ValueBoolean settingNoSwing = new ValueBoolean("No Swing", "NoSwing", "No swing!", false);

    public static ValueColor settingPop = new ValueColor("Pop", "Pop", "Pop color!", false, Color.ORANGE);
    public static ValueColor settingWalking = new ValueColor("Walking", "Walking", "Walking color.", true, Color.WHITE);
    public static ValueColor settingHealth = new ValueColor("Health", "Health", "Color for health.", false, Color.RED);

    public static ValueNumber settingMaximumHealth = new ValueNumber("Maximum Health", "MaximumHealth", "Maximum health for render health.", 8, 1, 36);
    public static ValueBoolean settingAir = new ValueBoolean("Air Health", "AirHealth", "Only render if player is on air like walking mode.", true);

    public static ValueNumber settingDelay = new ValueNumber("Delay", "Delay", "Sets backtrack delay.", 200, 0, 500);
    public static ValueNumber settingLimit = new ValueNumber("Limit", "Limit", "Limit clones!", 2, 1, 4);

    private final List<Clone> renderList = new ArrayList<>();

    @Override
    public void onSetting() {
        settingMaximumHealth.setEnabled(settingHealth.getValue());
        settingAir.setEnabled(settingHealth.getValue());
    }

    @Override
    public void onRender3D() {
        if (NullUtil.isPlayerWorld() || mc.getCurrentServer() == null) {
            return;
        }

        float partialTicks = Onepop.getClientEventManager().getCurrentRender2DPartialTicks();

        for (Clone clones : this.renderList) {
            final Player entityIn = clones.getPlayer();

            if (entityIn == null) {
                continue;
            }

            clones.renderAll(partialTicks);
        }
    }

    @Listener
    public void onPacketReceive(PacketEvent.Receive event) {
        if (event.getPacket() instanceof ClientboundEntityEventPacket) {
            final ClientboundEntityEventPacket packet = (ClientboundEntityEventPacket) event.getPacket();
            final Entity entity = packet.getEntity(mc.level);
            if (!(entity instanceof Player player)) {
                return;
            }

            // OpCode 35 was totem pop in 1.12; keep behavior best-effort.
            if (packet.getEventId() == 35 && mc.player.distanceTo(player) < settingRange.getValue().floatValue() && !this.contains(player, 1) && player != mc.player) {
                this.add(player, 1);
            }
        }
    }

    @Listener
    public void onTick(RunTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            this.renderList.clear();

            return;
        }

        for (Player player : mc.level.players()) {
            if (player != mc.player && mc.player.distanceTo(player) < settingRange.getValue().intValue()) {
                if (!player.onGround() && !this.contains(player, 2) && settingHealth.getValue() && settingMaximumHealth.getValue().intValue() < (player.getHealth() + player.getAbsorptionAmount())) {
                    this.add(player, 2);
                    continue;
                }

                if (!player.onGround() && !this.contains(player, 0) && settingWalking.getValue()) {
                    this.add(player, 0);
                }
            }
        }

        for (Clone clones : new ArrayList<>(this.renderList)) {
            clones.updateAll();

            final Player player = clones.getPlayer();

            if (player == null || mc.level.getEntity(player.getId()) == null || clones.isFinished()) {
                this.renderList.remove(clones);
            }
        }
    }

    public Player add(final Player player, int type) {
        final Clone clone = new Clone(player);

        clone.setType(type);

        this.renderList.add(clone);

        return player;
    }

    public Player remove(final Player player, int type) {
        Clone found = null;

        for (Clone clones : this.renderList) {
            if (clones.getTag().equals(player.getName().getString()) && clones.getType() == type) {
                found = clones;

                break;
            }
        }

        if (found != null) {
            this.renderList.remove(found);
        }

        return player;
    }

    public boolean contains(final Player player, int type) {
        boolean contains = false;

        for (Clone clones : this.renderList) {
            if (clones.getTag().equals(player.getName().getString()) && clones.getType() == type) {
                contains = true;

                break;
            }
        }

        return contains;
    }
}
