package rina.onepop.club.client.module.combat;

import net.minecraft.world.item.AxeItem;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.social.Social;
import rina.onepop.club.api.social.management.SocialManager;
import rina.onepop.club.api.social.type.SocialType;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.entity.EntityUtil;
import rina.onepop.club.api.util.math.RotationUtil;
import rina.onepop.club.api.util.network.PacketUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import rina.onepop.club.client.manager.network.Rotation;
import rina.onepop.club.client.manager.network.RotationManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * @author SrRina
 * @since 17/02/2021 at 13:30
 **/
@Registry(name = "Kill-Aura", tag = "KillAura", description = "Make you hit any entity close of you.", category = ModuleCategory.COMBAT)
public class ModuleKillAura extends Module {
    /* Misc. */
    public static ValueBoolean settingAntiNaked = new ValueBoolean("Anti-Naked", "AntiNaked", "Preserve cringe naked players.", true);
    public static ValueBoolean settingOnlySwordAndAxe = new ValueBoolean("Only Sword/Axe", "OnlySword&Axe", "Held a sword/axe for attack.", false);
    public static ValueBoolean settingRenderSwing = new ValueBoolean("Render Swing", "RenderSwing", "Render attacks swing.", true);
    public static ValueBoolean settingDoubleAttack = new ValueBoolean("Double Attack", "DoubleAttack", "Attacks double times!", true);
    public static ValueEnum settingRotation = new ValueEnum("Rotation", "Rotation", "Rotation for strict servers!", Rotation.NONE);

    /* Player stuff. */
    public static ValueBoolean settingPlayer = new ValueBoolean("Player", "Player", "Hit entity players.", true);

    /* Entities accepted. */
    public static ValueBoolean settingMob = new ValueBoolean("Mob", "Mob", "Hit entity mobs.", true);
    public static ValueBoolean settingAnimal = new ValueBoolean("Animal", "Animal", "Hit entity animal.", true);
    public static ValueBoolean settingVehicles = new ValueBoolean("Vehicle", "Vehicle", "Hit entity vehicles.", true);
    public static ValueBoolean settingProjectiles = new ValueBoolean("Projectile", "Projectile", "Hit entity projectiles.", true);
    public static ValueBoolean settingOffhandItem = new ValueBoolean("Offhand Item", "OffhandItem", "Enable use item while aura is hitting.", true);

    /* Misc. */
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Range for target.", 4f, 1f, 6f);

    private Entity target;

    @Listener
    public void onListen(ClientTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        final Player currentPlayer = settingPlayer.getValue() ? EntityUtil.getTarget(settingRange.getValue().floatValue(), false, false) : null;

        if (currentPlayer == null) {
            this.target = this.doFind();
        } else {
            this.target = currentPlayer;
        }

        this.status(this.target != null ? this.target.getName() : "");

        boolean secondHit = false;

        if (this.target != null && !this.target.isDeadOrDying()) {
            // Only sword.
            boolean flag = !settingOnlySwordAndAxe.getValue() || ((mc.player.getMainHandItem().getItem() instanceof SwordItem || mc.player.getMainHandItem().getItem() instanceof AxeItem) || (mc.player.getOffhandItem().getItem() instanceof SwordItem || mc.player.getOffhandItem().getItem() instanceof AxeItem));
            boolean flagOffhand = (mc.player.getOffhandItem().getItem() instanceof SwordItem || mc.player.getOffhandItem().getItem() instanceof AxeItem);

            if (mc.player.getAttackStrengthScale(0.0F) >= 1 && flag) {
                final ItemStack offhand = mc.player.getOffhandItem();

                if (offhand.getItem() == Items.SHIELD && settingOffhandItem.getValue()) {
                    PacketUtil.send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, ISLClass.mc.player.getDirection(), 0));
                }

                float[] rotates = RotationUtil.getBreakRotation(new Vec3(this.target.getX(), this.target.getY(), this.target.getZ()));

                RotationManager.task(settingRotation.getValue(), rotates);

                if (settingDoubleAttack.getValue()) {
                    mc.player.connection.send(ServerboundInteractPacket.createAttackPacket(this.target, mc.player.isShiftKeyDown()));
                }

                mc.gameMode.attack(mc.player, this.target);
                this.doSwing(flagOffhand);
            }
        }
    }

    public boolean doVerify(Entity entity) {
        boolean isVerified = false;

        if (entity instanceof Monster && settingMob.getValue()) {
            isVerified = true;
        }

        if (entity instanceof IAnimals && (entity instanceof Monster) == false && settingAnimal.getValue()) {
            isVerified = true;
        }

        if ((entity instanceof Boat || entity instanceof AbstractMinecart || entity instanceof AbstractMinecartContainer) && settingVehicles.getValue()) {
            isVerified = true;
        }

        if ((entity instanceof ShulkerBullet || entity instanceof Fireball) && settingProjectiles.getValue()) {
            isVerified = true;
        }

        if (entity instanceof LivingEntity) {
            LivingEntity entityLivingBase = (LivingEntity) entity;

            if (entityLivingBase.isDeadOrDying() || entityLivingBase.getHealth() < 0) {
                isVerified = false;
            }
        }

        return isVerified;
    }

    public Entity doFind() {
        Entity entity = null;

        float range = settingRange.getValue().floatValue();

        for (Entity entities : ISLClass.mc.level.entitiesForRendering()) {
            if (entities == null || entities == mc.player) {
                continue;
            }

            if (!doVerify(entities)) {
                continue;
            }

            if (entities instanceof Player && settingAntiNaked.getValue() && EntityUtil.isPlayerNaked((Player) entities)) {
                continue;
            }

            final Social social = SocialManager.get(entities.getName());
            final float distance = mc.player.distanceTo(entities);

            if (social != null && social.getType() == SocialType.ENEMY && distance <= range) {
                entity = entities;
                range = distance;
            } else {
                if (distance <= range) {
                    entity = entities;
                    range = distance;
                }
            }
        }

        return entity;
    }

    public void doSwing(boolean offhand) {
        if (settingRenderSwing.getValue()) {
            mc.player.swing(offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        } else {
            mc.player.connection.send(new ServerboundSwingPacket(offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND));
        }
    }
}
