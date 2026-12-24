package rina.onepop.club.client.module.combat.autocrystalrewrite;

import me.rina.turok.util.TurokTick;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.social.management.SocialManager;
import rina.onepop.club.api.social.type.SocialType;
import rina.onepop.club.api.strict.StrictUtilityInjector;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.entity.EntityUtil;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.math.PositionUtil;
import rina.onepop.club.api.util.math.RotationUtil;
import rina.onepop.club.api.util.render.RenderUtil;
import rina.onepop.club.api.util.world.CrystalUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import rina.onepop.club.client.event.network.PacketEvent;
import rina.onepop.club.client.manager.network.HotBarManager;
import rina.onepop.club.client.module.render.ModuleAutoCrystalRender;
import team.stiff.pomelo.handler.ListenerPriority;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @author mwsrina
 * @since 04/09/2021 at 00:00
 **/
@Registry(name = "Auto-Crystal Rewrite", tag = "AutoCrystalRewrite", description = "Add crystals on feet of enemy & explode them!", category = ModuleCategory.COMBAT)
public class ModuleAutoCrystalRewrite extends Module {
    public static ModuleAutoCrystalRewrite INSTANCE;
    public static ValueEnum settingTab = new ValueEnum("|", "Category", "Category of auto crystal.", Tab.CRYSTAL);

    /* Misc. */
    public static ValueBoolean settingAntiNaked = new ValueBoolean("Anti-Naked", "AntiNaked", "No target for naked players.", true);
    public static ValueEnum settingAutoSwitch = new ValueEnum("Auto-Switch", "AutoSwitch", "Automatically switch...", Switch.NORMAL);
    public static ValueBoolean settingNoSoundDelay = new ValueBoolean("No Sound Delay", "NoSoundDelay", "Save 1 tick by explosion in MC.", true);
    public static ValueBoolean settingPlace113 = new ValueBoolean("Place 1.13", "Place113", "New Minecraft placement 1x1x1.", false);
    public static ValueNumber settingHealth = new ValueNumber("Health Switch", "HealthSwitch", "Switch for needed time.", 20, 1, 36);
    public static ValueEnum settingStrictPriority = new ValueEnum("Strict Priority", "StrictPriority", "Priority the strict on server.", Priority.HIGH);
    public static ValueBoolean settingGrim = new ValueBoolean("Grim", "Grim", "GrimAC safe rotations and sequencing.", true);
    public static ValueBoolean settingSilentRotate = new ValueBoolean("Silent Rotate", "SilentRotate", "Rotate silently via packets.", true);

    /* Crystal. */
    public static ValueNumber settingEntityRange = new ValueNumber("Entity Range", "EntityRage", "Sets range for target.", 13f, 4f, 14f);
    public static ValueBoolean settingWallCheck = new ValueBoolean("Wall Check", "WallCheck", "Enable wall check.", false);
    public static ValueNumber settingWallRange = new ValueNumber("Wall Range", "WallRange", "Prevents blocks in wall.", 4f, 2f, 5f);
    public static ValueBoolean settingBreakAnimation = new ValueBoolean("Break Animation", "BreakAnimation", "idk mwmw", false);
    public static ValueNumber settingBreakRange = new ValueNumber("Break Range", "BreakRange", "Sets break range.", 4f, 2f, 6f);
    public static ValueNumber settingPlaceRange = new ValueNumber("Place Range", "PlaceRange", "Sets place range.", 4f, 2f, 6f);
    public static ValueNumber settingPlaceDelay = new ValueNumber("Place Delay", "PlaceDelay", "Sets place delay.", 33, 0, 500);
    public static ValueBoolean settingPlaceAnimation = new ValueBoolean("Place Animation", "PlaceAnimation", "sends place animation to server", true);
    public static ValueNumber settingBreakDelay = new ValueNumber("Break Delay", "BreakDelay", "Sets break delay.", 33, 0, 500);
    public static ValueNumber settingBreakAsyncDelay = new ValueNumber("Async Break Delay", "AsyncBreakDelay", "Sets break delay.", 33, 0, 500);
    public static ValueNumber settingSelfDamage = new ValueNumber("Self Damage", "SelfDamage", "Self damage.", 9, 1, 36);
    public static ValueNumber settingMinimumDamage = new ValueNumber("Min. Damage", "Min. Damage", "Sets minimum damage.", 4, 0, 36);
    public static ValueNumber settingFacingY = new ValueNumber("Facing Y", "FacingY", "Sets the facing Y from place.", 1f, 0f, 1f);
    public static ValueBoolean settingPredict = new ValueBoolean("Predict", "Predict", "Normal predication.", true);
    public static ValueBoolean settingIncreaseTicks = new ValueBoolean("Increase Ticks", "IncreaseTicks", "Increase the ticks on ca.", true);
    public static ValueBoolean settingOffhandAttack = new ValueBoolean("Attack by Offhand", "AttackByOffhand", "hits by offhand", false);

    /* Render. */
    public static ValueColor settingColorPlace = new ValueColor("Place Color", "PlaceColor", "Render the placement.", true, Color.cyan);
    public static ValueNumber settingLineAlpha = new ValueNumber("Line Alpha", "lineAlpha", "Sets line alpha.", 100, 0, 255);
    public static ValueNumber settingLineSize = new ValueNumber("Line Size", "LineSize", "Sets line size.", 1f, 1f, 5f);

    private final TurokTick placeDelayMS = new TurokTick();
    private final TurokTick breakDelayMS = new TurokTick();

    private final TurokTick rotationDelayMS = new TurokTick();
    private final TurokTick cooldownDelayMS = new TurokTick();
    private final TurokTick asyncBreakDelayMS = new TurokTick();

    private float yaw;
    private float pitch;

    private Player entity;
    private BlockPos position;
    private BlockPos lastPlaceBreakedPos;

    private boolean isCrystalInOffhand;
    private boolean isCrystalInMainHand;

    private final List<Integer> hitCount = new ArrayList<>();
    public final List<BlockPos> placeCount = new ArrayList<>();

    private float entityDistance;
    private int entityID;
    private InteractionHand handAttack;

    public int maximumEntity;

    public ModuleAutoCrystalRewrite() {
        INSTANCE = this;
    }

    public Player getEntity() {
        return entity;
    }

    public BlockPos getPosition() {
        return position;
    }

    @Override
    public void onSetting() {
        settingAutoSwitch.setEnabled(settingTab.getValue() == Tab.MISC);
        settingHealth.setEnabled(settingTab.getValue() == Tab.MISC && settingAutoSwitch.getValue() == Switch.NORMAL);
        settingNoSoundDelay.setEnabled(settingTab.getValue() == Tab.MISC);
        settingAntiNaked.setEnabled(settingTab.getValue() == Tab.MISC);
        settingStrictPriority.setEnabled(settingTab.getValue() == Tab.MISC);
        settingPlace113.setEnabled(settingTab.getValue() == Tab.MISC);

        settingIncreaseTicks.setEnabled(settingTab.getValue() == Tab.CRYSTAL);
        settingPredict.setEnabled(settingTab.getValue() == Tab.CRYSTAL);
        settingEntityRange.setEnabled(settingTab.getValue() == Tab.CRYSTAL);
        settingBreakRange.setEnabled(settingTab.getValue() == Tab.CRYSTAL);
        settingPlaceRange.setEnabled(settingTab.getValue() == Tab.CRYSTAL);
        settingPlaceDelay.setEnabled(settingTab.getValue() == Tab.CRYSTAL);
        settingBreakAnimation.setEnabled(settingTab.getValue() == Tab.CRYSTAL);
        settingBreakAsyncDelay.setEnabled(settingTab.getValue() == Tab.CRYSTAL && settingPredict.getValue());
        settingBreakDelay.setEnabled(settingTab.getValue() == Tab.CRYSTAL);
        settingWallCheck.setEnabled(settingTab.getValue() == Tab.CRYSTAL);
        settingWallRange.setEnabled(settingTab.getValue() == Tab.CRYSTAL && settingWallCheck.getValue());
        settingSelfDamage.setEnabled(settingTab.getValue() == Tab.CRYSTAL);
        settingFacingY.setEnabled(settingTab.getValue() == Tab.CRYSTAL);
        settingMinimumDamage.setEnabled(settingTab.getValue() == Tab.CRYSTAL);
        settingOffhandAttack.setEnabled(settingTab.getValue() == Tab.CRYSTAL);

        settingColorPlace.setEnabled(settingTab.getValue() == Tab.RENDER);
        settingLineAlpha.setEnabled(settingTab.getValue() == Tab.RENDER);
        settingLineSize.setEnabled(settingTab.getValue() == Tab.RENDER);

        this.handAttack = settingOffhandAttack.getValue() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    @Override
    public void onDisable() {
        this.placeCount.clear();
        this.hitCount.clear();

        if (settingAutoSwitch.getValue() == Switch.SILENT && HotBarManager.currentItem(HotBarManager.SERVER) != HotBarManager.currentItem(HotBarManager.CLIENT)) {
            mc.player.connection.send(new ServerboundSetCarriedItemPacket(HotBarManager.currentItem(HotBarManager.CLIENT)));
            mc.player.stopUsingItem();
        }
    }

    public void onDirectDraw3D() {
        if (this.position != null && settingColorPlace.getValue() && !ModuleAutoCrystalRender.INSTANCE.isEnabled()) {
            RenderUtil.drawSolidBlock(camera, this.position, settingColorPlace.getColor());
            RenderUtil.drawOutlineBlock(camera, this.position, settingLineSize.getValue().floatValue(), settingColorPlace.getColor(settingLineAlpha.getValue().intValue()));
        }

        if (settingIncreaseTicks.getValue() && (this.isCrystalInMainHand || this.isCrystalInOffhand) && this.isEntityTargeted(this.entity)) {
            this.update();
        }
    }

    @Listener
    public void onPacketSend(PacketEvent.Send event) {
        if (event.getPacket() instanceof ServerboundUseItemOnPacket packet && settingStrictPriority.getValue() == Priority.HIGH && this.entity != null) {
            event.setCanceled(!CrystalUtil.isCrystalPlaceable(packet.getHitResult().getBlockPos(), settingPlace113.getValue(), true));
        }

        if ((settingStrictPriority.getValue() != Priority.OFF || settingGrim.getValue()) && this.entity != null && this.cooldownDelayMS.isPassedMS(500)) {
            StrictUtilityInjector.rotation(event.getPacket(), this.yaw, this.pitch);
        }
    }

    public void doBreakCrystal(ClientboundAddEntityPacket packet) {
        if (this.entity == null || !this.breakDelayMS.isPassedMS(settingBreakDelay.getValue().intValue())) {
            return;
        }

        BlockPos pos = BlockPos.containing(packet.getX(), packet.getY(), packet.getZ());
        boolean in = this.placeCount.contains(pos.below());
        boolean mustBreak = this.placeCount.contains(pos.below());

        if (!mustBreak) {
            float damage = 0.5f;
            if ((float) Math.sqrt(mc.player.distanceToSqr(pos.getX(), pos.getY(), pos.getZ())) < settingBreakRange.getValue().floatValue()) {
                float entityDamage = CrystalUtil.calculateDamage(pos.getX(), pos.getY(), pos.getZ(), this.entity);
                float selfDamage = CrystalUtil.calculateDamage(pos.getX(), pos.getY(), pos.getZ(), mc.player);
                if (entityDamage > damage && selfDamage < settingSelfDamage.getValue().floatValue()) {
                    mustBreak = true;
                }
            }
        }

        if (!mustBreak) {
            return;
        }

        Entity target = mc.level.getEntity(packet.getId());
        if (target != null) {
            mc.player.connection.send(ServerboundInteractPacket.createAttackPacket(target, mc.player.isShiftKeyDown()));
        } else {
            // Fallback: ignore if entity not resolved yet
            return;
        }

        if (settingBreakAnimation.getValue()) {
            mc.player.connection.send(new ServerboundSwingPacket(this.handAttack));
        }

        if (in) {
            this.placeCount.remove(pos.below());
        }

        this.breakDelayMS.reset();
    }

    public void doCleanCrystals(ClientboundSoundPacket packet) {
        if (packet.getSource() == SoundSource.BLOCKS && packet.getSound().value() == SoundEvents.GENERIC_EXPLODE) {
            for (Entity entities : mc.level.entitiesForRendering()) {
                if (entities instanceof EndCrystal) {
                    if (entities.distanceToSqr(packet.getX(), packet.getY(), packet.getZ()) <= 36.0f) {
                        entities.discard();
                    }
                }
            }
        }
    }

    public void onDirectTick() {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        if (settingStrictPriority.getValue() != Priority.OFF || settingGrim.getValue()) {
            this.rotations();
        }

        if (!settingIncreaseTicks.getValue() && (this.isCrystalInMainHand || this.isCrystalInOffhand) && this.isEntityTargeted(this.entity)) {
            this.update();
        }

        if (this.lastPlaceBreakedPos != null) {
            this.placeCount.remove(this.lastPlaceBreakedPos);
            this.lastPlaceBreakedPos = null;
        }
    }

    @Listener(priority = ListenerPriority.LOW)
    public void onClientTickEvent(ClientTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        this.entity = this.target();

        if (this.entity != null) {
            this.entityDistance = mc.player.distanceTo(this.entity);
        }

        this.isCrystalInOffhand = mc.player.getOffhandItem().getItem() == Items.END_CRYSTAL;
        this.isCrystalInMainHand = mc.player.getMainHandItem().getItem() == Items.END_CRYSTAL;

        int slot = this.findCrystal();

        if (slot != -1 && settingAutoSwitch.getValue() == Switch.SILENT && !this.isCrystalInOffhand && !mc.options.keyUse.isDown()) {
            final net.minecraft.world.item.Item item = SlotUtil.getItem(HotBarManager.currentItem(HotBarManager.SERVER));

            if (item != Items.END_CRYSTAL) {
                mc.player.connection.send(new ServerboundSetCarriedItemPacket(slot));
            }

            this.isCrystalInMainHand = true;
        }

        if (mc.options.keyUse.isDown() && !this.isCrystalInMainHand && slot != -1 && HotBarManager.currentItem(HotBarManager.SERVER) != HotBarManager.currentItem(HotBarManager.CLIENT)) {
            mc.player.connection.send(new ServerboundSetCarriedItemPacket(HotBarManager.currentItem(HotBarManager.CLIENT)));
            mc.player.stopUsingItem();
        }

        final boolean flag = settingAutoSwitch.getValue() == Switch.NORMAL && this.entity != null && (this.entity.getHealth() + this.entity.getAbsorptionAmount()) <= settingHealth.getValue().floatValue();

        if (flag && slot != -1 && !this.isCrystalInOffhand && !this.isCrystalInMainHand) {
            SlotUtil.setCurrentItem(slot);
        }

        if (this.breakDelayMS.isPassedMS(settingEntityRange.getValue().floatValue() + settingBreakDelay.getValue().intValue() * 2)) {
            this.hitCount.clear();
        }

        if (this.entity == null || (slot == -1 && !this.isCrystalInOffhand)) {
            this.position = null;
        }
    }

    protected void update() {
        boolean predict = settingPredict.getValue();
        TurokTick breakDelay = predict ? this.asyncBreakDelayMS : this.breakDelayMS;
        int delay = predict ? settingBreakAsyncDelay.getValue().intValue() : settingBreakDelay.getValue().intValue();

        if (breakDelay.isPassedMS(delay)) {
            this.entityID = this.findCrystalBreak();
            if (this.entityID != -1) {
                Entity target = mc.level.getEntity(this.entityID);
                if (target != null) {
                    mc.player.connection.send(ServerboundInteractPacket.createAttackPacket(target, mc.player.isShiftKeyDown()));
                    if (settingBreakAnimation.getValue()) {
                        mc.player.connection.send(new ServerboundSwingPacket(this.handAttack));
                    }
                }
                breakDelay.reset();
            }
        }

        if (this.placeDelayMS.isPassedMS(settingPlaceDelay.getValue().floatValue())) {
            this.position = this.findCrystalPlace();

            if (this.position != null) {
                InteractionHand hand = this.isCrystalInOffhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
                Direction direction = Direction.UP;

                if (settingStrictPriority.getValue() == Priority.HIGH || settingGrim.getValue()) {
                    BlockHitResult raytrace = clipTo(this.position);
                    if (raytrace != null && raytrace.getDirection() != null) {
                        direction = raytrace.getDirection();
                    }
                } else {
                    if (this.position.getY() > mc.player.getEyePosition(1f).y) {
                        direction = Direction.DOWN;
                    }
                }

                Vec3 hit = new Vec3(this.position.getX() + 0.5, this.position.getY() + settingFacingY.getValue().floatValue(), this.position.getZ() + 0.5);
                BlockHitResult result = new BlockHitResult(hit, direction, this.position, false);
                mc.player.connection.send(new ServerboundUseItemOnPacket(hand, result, 0));

                if (settingPlaceAnimation.getValue()) {
                    mc.player.connection.send(new ServerboundSwingPacket(hand));
                }

                this.placeCount.offset(this.position);
                this.placeDelayMS.reset();
            }
        }
    }

    protected void rotations() {
        if (!this.rotationDelayMS.isPassedMS(settingPlaceDelay.getValue().intValue())) {
            final BlockPos position = this.findCrystalPlace();

            if (position != null && (this.isCrystalInMainHand || this.isCrystalInOffhand)) {
                BlockHitResult raytrace = clipTo(position);
                if (raytrace != null && raytrace.getDirection() != null) {
                    float[] values = RotationUtil.getPlaceRotation(PositionUtil.calculateHitPlace(position, raytrace.getDirection()));
                    this.yaw = values[0];
                    this.pitch = values[1];
                }
            }
        } else {
            this.rotationDelayMS.reset();
        }

        if (mc.player.getOffhandItem().getItem() instanceof BlockItem || mc.player.getMainHandItem().getItem() instanceof BlockItem) {
            this.cooldownDelayMS.reset();
        }
    }

    protected Player target() {
        Player target = null;
        float distance = settingEntityRange.getValue().floatValue();

        for (Player entities : mc.level.players()) {
            if (entities.isAlive() && mc.player != entities) {
                if (SocialManager.is(entities.getName(), SocialType.FRIEND) || (settingAntiNaked.getValue() && EntityUtil.isPlayerNaked(entities))) {
                    continue;
                }

                float dist = mc.player.distanceTo(entities);

                if (dist < distance) {
                    distance = dist;
                    target = entities;
                }
            }
        }

        return target;
    }

    protected int findCrystal() {
        if (!this.isEntityTargeted(this.entity)) {
            return -1;
        }

        return SlotUtil.findItemSlotFromHotBar(Items.END_CRYSTAL);
    }

    protected boolean isEntityTargeted(Player entity) {
        return entity != null && entity.getHealth() > 0f && entity.isAlive() && this.entityDistance != -1f && this.entityDistance < settingEntityRange.getValue().floatValue();
    }

    protected BlockPos findCrystalPlace() {
        float damage = 0.5f;
        BlockPos found = null;

        if (this.entityDistance > settingEntityRange.getValue().floatValue() || this.entityDistance == -1f || this.entity == null) {
            return null;
        }

        final BlockPos selfPos = BlockPos.containing(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        float range = settingPlaceRange.getValue().floatValue();

        for (int x = (int) (selfPos.getX() - range); x <= selfPos.getX() + range; x++) {
            for (int z = (int) (selfPos.getZ() - range); z <= selfPos.getZ() + range; z++) {
                for (int y = (int) (selfPos.getY() - range); y <= selfPos.getY() + range; y++) {
                    double dist = (selfPos.getX() - x) * (selfPos.getX() - x) + (selfPos.getZ() - z) * (selfPos.getZ() - z) + (selfPos.getY() - y) * (selfPos.getY() - y);

                    if (dist < range * range) {
                        BlockPos block = new BlockPos(x, y, z);

                        if (CrystalUtil.isCrystalPlaceable(block, settingPlace113.getValue(), true)) {
                            float entityDamage = CrystalUtil.calculateDamage(block, this.entity);
                            float selfDamage = CrystalUtil.calculateDamage(block, mc.player);

                            if (Math.sqrt(this.entity.distanceToSqr(block.getX(), block.getY(), block.getZ())) >= 6.0f) {
                                continue;
                            }

                            if (settingWallCheck.getValue() && Math.sqrt(mc.player.distanceToSqr(block.getX(), block.getY(), block.getZ())) > settingWallRange.getValue().floatValue() && clipTo(block) == null) {
                                continue;
                            }

                            if (entityDamage > settingMinimumDamage.getValue().floatValue() && entityDamage > damage && selfDamage < settingSelfDamage.getValue().floatValue()) {
                                damage = entityDamage;
                                found = block;
                            }
                        }
                    }
                }
            }
        }

        return found;
    }

    protected int findCrystalBreak() {
        int id = -1;
        float damage = 0.5f;

        for (Entity entities : mc.level.entitiesForRendering()) {
            if (entities instanceof EndCrystal && entities.isAlive() && mc.player.distanceTo(entities) < settingBreakRange.getValue().floatValue() && !this.hitCount.contains(entities.getId())) {
                float entityDamage = CrystalUtil.calculateDamage(entities.getX(), entities.getY(), entities.getZ(), this.entity);
                float selfDamage = CrystalUtil.calculateDamage(entities.getX(), entities.getY(), entities.getZ(), mc.player);

                if (entityDamage > damage && selfDamage < settingSelfDamage.getValue().floatValue()) {
                    damage = entityDamage;
                    id = entities.getId();
                }
            }
        }

        return id;
    }

    protected float[] calculateLookAt(double x, double y, double z) {
        return RotationUtil.getPlaceRotation(new Vec3(x, y, z));
    }

    private BlockHitResult clipTo(BlockPos pos) {
        Vec3 from = mc.player.getEyePosition(1f);
        Vec3 to = new Vec3(pos.getX() + 0.5, pos.getY() - settingFacingY.getValue().floatValue(), pos.getZ() + 0.5);
        HitResult hit = mc.level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        if (hit instanceof BlockHitResult blockHitResult) {
            return blockHitResult;
        }
        return null;
    }
}
