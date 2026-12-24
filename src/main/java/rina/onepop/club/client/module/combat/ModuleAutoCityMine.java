package rina.onepop.club.client.module.combat;

import me.rina.turok.util.TurokTick;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.social.management.SocialManager;
import rina.onepop.club.api.social.type.SocialType;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.entity.EntityUtil;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.math.PositionUtil;
import rina.onepop.club.api.util.render.RenderUtil;
import rina.onepop.club.api.util.world.BlockUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import rina.onepop.club.client.event.entity.PlayerDamageBlockEvent;
import rina.onepop.club.client.module.misc.bettermine.ModuleBetterMine;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Rina
 * @since 27/09/2021 at 17:33PM
 **/
@Registry(name = "Auto-City Mine", tag = "AutoCityMine", description = "Make you a bot.", category = ModuleCategory.COMBAT)
public class ModuleAutoCityMine extends Module {
    // Misc.
    public static ValueBoolean settingAntiNaked = new ValueBoolean("Anti-Naked", "AntiNaked", "No naked players.", true);
    public static ValueBoolean settingIgnoreFriend = new ValueBoolean("Friend Ignore", "FriendIgnore", "Ignore if a friend is in the hole.", false);
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Sets range.", 6f, 2f, 6f);
    public static ValueBoolean settingCompatible = new ValueBoolean("Compatible", "Compatible", "Make it compatible with others client.", true);
    public static ValueBoolean settingPlace113 = new ValueBoolean("Place 1.13", "Place113", "New Minecraft version placement 1x1x1.", false);
    public static ValueBoolean settingAutoPlaceCrystal = new ValueBoolean("Auto-Crystal Place", "AutoCrystalPlace", "Put a crystal after break.", false);
    public static ValueNumber settingTicksRotate = new ValueNumber("Ticks Rotate", "TicksRotate", "Limit of rotating.", 0, 0, 8);
    public static ValueNumber settingCooldown = new ValueNumber("Cooldown", "Cooldown", "Sets cooldown for compatible mode.", 2.1f, 0f, 3f);
    public static ValueColor settingColor = new ValueColor("Color", "Color", "Sets color.", Color.RED);

    private Player entity;
    private BlockPos position;

    private boolean isRotating;
    private int rotatingTicks;

    private boolean isBreaking;
    private boolean isDamaging;

    private final List<Player> friendList = new ArrayList<>();
    private final TurokTick delayMSCooldown = new TurokTick();

    @Override
    public void onSetting() {
        settingTicksRotate.setEnabled(settingAutoPlaceCrystal.getValue());
        settingCooldown.setEnabled(settingCompatible.getValue());
    }

    @Override
    public void onRender3D() {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        if (this.position != null && this.isBreaking) {
            RenderUtil.drawOutlineBlock(camera, this.position, 1f, settingColor.getColor());
        }
    }

    @Listener
    public void onClientTickEvent(ClientTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        this.entity = this.target();

        if (this.entity != null) {
            if (!this.isBreaking && (!this.containsFriendOnEntityPosition() || settingIgnoreFriend.getValue())) {
                final BlockPos position = EntityUtil.getFlooredEntityPosition(this.entity);

                int free = 0;
                BlockPos buffer = null;

                boolean skip = false;

                if (EntityUtil.isEntityBurrowed(this.entity)) {
                    skip = true;
                    buffer = EntityUtil.getEntityFlooredPosition(this.entity, 0.5d);
                }

                for (BlockPos adds : BlockUtil.HOLE) {
                    if (skip) {
                        break;
                    }

                    final BlockPos added = position.offset(adds);

                    if ((BlockUtil.getBlock(added.offset(0, -1, 0)) == Blocks.BEDROCK || BlockUtil.getBlock(added.offset(0, -1, 0)) == Blocks.OBSIDIAN) && BlockUtil.isAir(added) && (BlockUtil.isAir(added.offset(0, 1, 0)) || settingPlace113.getValue())) {
                        break;
                    }

                    if (BlockUtil.isBreakable(added) && !BlockUtil.isAir(added) && (BlockUtil.getBlock(added.offset(0, -1, 0)) == Blocks.BEDROCK || BlockUtil.getBlock(added.offset(0, -1, 0)) == Blocks.OBSIDIAN) && (BlockUtil.isAir(added.offset(0, 1, 0)) || settingPlace113.getValue())) {
                        buffer = added;
                    }
                }

                this.position = buffer;

                if (buffer != null) {
                    this.isBreaking = true;

                    this.delayMSCooldown.reset();
                }
            }

            if (this.isBreaking && this.position != null) {
                if (settingCompatible.getValue()) {
                    if (!this.isDamaging) {
                        mc.interactionManager.onPlayerDamageBlock(this.position, Direction.getDirectionFromEntityLiving(this.position, mc.player));

                        this.isDamaging = true;
                    }

                    if (this.delayMSCooldown.isPassedMS(settingCooldown.getValue().floatValue() * 1000)) {
                        if (BlockUtil.isAir(this.position)) {
                            this.updatePlace();
                        }

                        this.isDamaging = false;
                        this.isBreaking = false;

                        this.delayMSCooldown.reset();
                    }
                } else {
                    if (ModuleBetterMine.INSTANCE.isEnabled()) {
                        if (!this.isDamaging) {
                            PlayerDamageBlockEvent eventToSend = new PlayerDamageBlockEvent(this.position, Direction.getDirectionFromEntityLiving(this.position, mc.player));
                            ModuleBetterMine.INSTANCE.getCollector().offset(eventToSend);

                            this.isDamaging = true;
                        }

                        if (!ModuleBetterMine.INSTANCE.getCollector().contains(this.position) && this.isDamaging) {
                            if (BlockUtil.isAir(this.position)) {
                                this.updatePlace();
                            }

                            this.isDamaging = false;
                            this.isBreaking = false;
                        }
                    } else {
                        final Direction facing = Direction.getDirectionFromEntityLiving(this.position, mc.player);

                        mc.player.connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, this.position, facing, 0));
                        mc.player.connection.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, this.position, facing, 0));

                        if ((float)Math.sqrt(mc.player.distanceToSqr(this.position.x, this.position.y, this.position.z)) >= 7f || BlockUtil.isAir(this.position)) {
                            if (BlockUtil.isAir(this.position)) {
                                this.updatePlace();
                            }

                            this.isBreaking = false;
                        }
                    }
                }
            }
        } else {
            this.position = null;
            this.isBreaking = false;
            this.isDamaging = false;
        }
    }

    protected void updatePlace() {
        if (settingAutoPlaceCrystal.getValue() && this.position != null) {
            int slot = SlotUtil.findItemSlotFromHotBar(Items.END_CRYSTAL);
            int side = mc.player.inventory.currentItem;

            InteractionHand hand = mc.player.getOffhandItem().getItem() == Items.END_CRYSTAL ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;

            if (slot != -1 || hand != null) {
                boolean heldItemPacket = false;

                if (hand == null) {
                    hand = InteractionHand.MAIN_HAND;
                    heldItemPacket = true;

                    mc.player.connection.send(new ServerboundSetCarriedItemPacket(slot));
                }

                mc.player.connection.send(new ServerboundUseItemOnPacket(hand, new BlockHitResult(new Vec3(this.position.below().getX() + 0.5f, this.position.below().getY() + 1f, this.position.below().getZ() + 0.5f), Direction.UP, this.position.below(), false), 0));
                mc.player.connection.send(new ServerboundSwingPacket(hand));

                if (heldItemPacket) {
                    mc.player.connection.send(new ServerboundSetCarriedItemPacket(side));
                }
            }
        }
    }

    protected Player target() {
        Player target = null;

        float range = settingRange.getValue().floatValue();

        this.friendList.clear();

        for (Player entities : mc.level.players()) {
            if (entities != mc.player) {
                float dist = mc.player.distanceTo(entities);

                if (SocialManager.is(entities.getName(), SocialType.FRIEND) && dist <= settingRange.getValue().floatValue()) {
                    this.friendList.offset(entities);

                    continue;
                }

                if (dist <= range && (!EntityUtil.isPlayerNaked(entities) || !settingAntiNaked.getValue())) {
                    target = entities;
                    range = dist;
                }
            }
        }

        return target;
    }

    public boolean containsFriendOnEntityPosition() {
        boolean contains = false;

        final BlockPos targetPosition = EntityUtil.getFlooredEntityPosition(this.entity);

        for (Player friends : this.friendList) {
            final BlockPos friendPosition = EntityUtil.getFlooredEntityPosition(friends);

            if (PositionUtil.collideBlockPos(friendPosition, targetPosition)) {
                contains = true;

                break;
            }
        }

        return contains;
    }
}
