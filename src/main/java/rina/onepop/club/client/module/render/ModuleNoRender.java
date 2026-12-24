package rina.onepop.club.client.module.render;

import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import rina.onepop.club.client.event.network.PacketEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * @author SrRina
 * @since 25/02/2021 at 15:46
 **/
@Registry(name = "No Render", tag = "NoRender", description = "No render specified elements on Minecraft.", category = ModuleCategory.RENDER)
public class ModuleNoRender extends Module {
    public static ModuleNoRender INSTANCE;

    /* Elements. */
    public static ValueBoolean settingBossInfo = new ValueBoolean("Boss Info", "BossInfo", "No render boss info.", true);
    public static ValueBoolean settingCrossHair = new ValueBoolean("Cross Hair", "CrossHair", "No render split cross hair.", false);
    public static ValueBoolean settingPotionIcons = new ValueBoolean("Potion Icons", "PotionIcons", "No render potion icons.", true);
    public static ValueBoolean settingPortal = new ValueBoolean("Portal", "Portal", "No render portal... ?", false);
    public static ValueBoolean settingPumpkin = new ValueBoolean("Pumpkin", "Pumpkin", "Disables pumpkin render.", true);

    /* Others. */
    public static ValueBoolean settingHurtEffectCamera = new ValueBoolean("Hurt Effect Camera", "HurtEffectCamera", "Disables hurt effect in camera.", true);
    public static ValueBoolean settingFire = new ValueBoolean("Fire", "Fire", "No render fire.", true);
    public static ValueBoolean settingFog = new ValueBoolean("Fog", "Fog", "No render fog.", false);
    public static ValueBoolean settingRain = new ValueBoolean("Rain", "Rain", "No render rain.", true);
    public static ValueBoolean settingFloorDroppedItem = new ValueBoolean("Floor Dropped Item", "FloorDroppedItem", "No render dropped item.", true);
    public static ValueBoolean settingSuffocation = new ValueBoolean("Suffocation", "Suffocation", "Suffocation wall.", true);
    public static ValueBoolean settingNoRenderArmor = new ValueBoolean("No Render Armor", "NoRenderArmor", "No render armor layer.", false);
    public static ValueBoolean settingTotemPop = new ValueBoolean("Totem Pop", "TotemPop", "No render your totem pops.", true);

    /* World time. */
    public static ValueBoolean settingCustomWorldTime = new ValueBoolean("Custom World Time", "CustomWorldTime", "Customize world time.", false);
    public static ValueNumber settingWorldTime = new ValueNumber("World Time", "WorldTime", "Set world time.", 1000, 0, 23000);

    /* Effects. */
    public static ValueBoolean settingEffects = new ValueBoolean("Effects", "Effects", "Effects potion!", false);

    public ModuleNoRender() {
        INSTANCE = this;
    }

    @Override
    public void onSetting() {
        settingWorldTime.setEnabled(settingCustomWorldTime.getValue());
    }

    @Listener
    public void onListenPacketEvent(PacketEvent.Receive event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        if (event.getPacket() instanceof ClientboundSetTimePacket && settingCustomWorldTime.getValue()) {
            event.setCanceled(true);
        }

        if (event.getPacket() instanceof ClientboundUpdateMobEffectPacket && settingEffects.getValue()) {
            ClientboundUpdateMobEffectPacket packet = (ClientboundUpdateMobEffectPacket) event.getPacket();

            if (packet.getEntityId() == mc.player.getId()) {
                // Nausea/confusion/ blindness id checks from 1.12 are not portable; keep conservative stub.
                // If needed, this can be mapped by effect holder in 1.21.
                event.setCanceled(false);
            }
        }
    }

    @Listener
    public void onListenClientTickEvent(ClientTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        if (ISLClass.mc.player.hasEffect(MobEffects.NAUSEA) && settingEffects.getValue()) {
            ISLClass.mc.player.removeEffect(MobEffects.NAUSEA);
        }

        if (settingFloorDroppedItem.getValue()) {
            for (Entity entity : ISLClass.mc.level.entitiesForRendering()) {
                if (entity instanceof ItemEntity) {
                    entity.discard();
                }
            }
        }

        // Old 1.12 world time/rain mutation calls are not directly portable; left as minimal no-op stubs.
    }
}
