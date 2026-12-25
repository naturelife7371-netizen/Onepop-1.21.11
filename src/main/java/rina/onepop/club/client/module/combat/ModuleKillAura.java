package rina.onepop.club.client.module.combat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.social.Social;
import rina.onepop.club.api.social.management.SocialManager;
import rina.onepop.club.api.social.type.SocialType;
import rina.onepop.club.api.util.client.NullUtil;

@Registry(name = "Kill-Aura", tag = "KillAura", description = "Make you hit any entity close of you.", category = ModuleCategory.COMBAT)
public class ModuleKillAura extends Module {
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Attack range.", 4.2f, 1.0f, 6.0f);
    public static ValueBoolean settingPlayers = new ValueBoolean("Players", "Players", "Target players.", true);
    public static ValueBoolean settingMobs = new ValueBoolean("Mobs", "Mobs", "Target hostile mobs.", false);
    public static ValueBoolean settingCooldown = new ValueBoolean("Cooldown", "Cooldown", "Respect attack cooldown.", true);
    public static ValueBoolean settingSwing = new ValueBoolean("Swing", "Swing", "Swing hand on attack.", true);
    public static ValueBoolean settingOnlySwordAxe = new ValueBoolean("Only Weapon", "OnlyWeapon", "Only attack when holding sword/axe.", false);

    public ModuleKillAura() {
        this.registry(settingRange);
        this.registry(settingPlayers);
        this.registry(settingMobs);
        this.registry(settingCooldown);
        this.registry(settingSwing);
        this.registry(settingOnlySwordAxe);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        if (mc.player.isSpectator() || !mc.player.isAlive()) return;

        if (settingOnlySwordAxe.getValue() && !isWeapon(mc.player.getMainHandItem())) {
            return;
        }

        if (settingCooldown.getValue() && mc.player.getAttackStrengthScale(0.0f) < 1.0f) {
            return;
        }

        LivingEntity target = findTarget(settingRange.getValue().floatValue());
        if (target == null) return;

        mc.gameMode.attack(mc.player, target);
        if (settingSwing.getValue()) {
            mc.player.swing(InteractionHand.MAIN_HAND);
        }
    }

    private boolean isWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        String nm = stack.getItem().toString().toLowerCase(); if (nm.contains("sword") || nm.contains("axe") || nm.contains("trident")) {
            return true;
        }
        String name = stack.getItem().toString().toLowerCase();
        return name.contains("sword") || name.contains("axe") || name.contains("trident");
    }

    private LivingEntity findTarget(float range) {
        LivingEntity best = null;
        double bestDist = range * range;
        AABB box = mc.player.getBoundingBox().inflate(range);

        for (Entity e : mc.level.getEntitiesOfClass(LivingEntity.class, box, ent -> ent != null && ent.isAlive() && ent != mc.player && !ent.isRemoved())) {
            if (!(e instanceof LivingEntity living)) continue;
            boolean isPlayer = e instanceof Player;
            boolean isMob = e instanceof Monster;

            if (isPlayer && !settingPlayers.getValue()) continue;
            if (!isPlayer && isMob && !settingMobs.getValue()) continue;
            if (!isPlayer && !isMob) continue;

            if (e instanceof Player player) {
                Social social = SocialManager.get(player.getName().getString());
                if (social != null && social.getType() == SocialType.FRIEND) continue;
            }

            double dist = mc.player.distanceToSqr(e.getX(), e.getY(), e.getZ());
            if (dist <= bestDist) {
                bestDist = dist;
                best = living;
            }
        }

        return best;
    }
}
