package rina.onepop.club.client.module.render;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.event.impl.EventStage;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueColor;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.social.Social;
import rina.onepop.club.api.social.management.SocialManager;
import rina.onepop.club.api.social.type.SocialType;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.entity.EntityUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import rina.onepop.club.client.event.render.RenderNameEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * @author SrRina
 * @since 07/02/2021 at 15:47
 **/
@Registry(name = "Name Tags", tag = "NameTags", description = "Better name tag.", category = ModuleCategory.RENDER)
public class ModuleNameTags extends Module {
    /* Player stuff. */
    public static ValueBoolean settingFriend = new ValueBoolean("Friend", "Friend", "Allows render friends name tag.", true);
    public static ValueBoolean settingEnemy = new ValueBoolean("Enemy", "Enemy", "Allows render enemies name tag.", false);
    public static ValueBoolean settingPing = new ValueBoolean("Ping", "Ping", "Show ping player.", true);
    public static ValueBoolean settingName = new ValueBoolean("Name", "Name", "Draws name.", true);
    public static ValueBoolean settingHealth = new ValueBoolean("Health", "Health", "Draws health!", true);
    public static ValueBoolean settingMainHand = new ValueBoolean("Main Hand", "MainHand", "Render item main hand.", true);
    public static ValueBoolean settingOffhand = new ValueBoolean("Offhand", "Offhand", "Render item offhand.", true);
    public static ValueBoolean settingArmor = new ValueBoolean("Armor", "Armor", "Render armor!", true);

    /* Background setting. */
    public static ValueColor settingBackgroundTextColor = new ValueColor("Bg. Component Color", "BackgroundTextColor", "Sets color.", new Color(0, 0, 0, 100));
    public static ValueColor settingBackgroundItemColor = new ValueColor("Bg. Item Color", "BackgroundItemColor", "Sets color.", new Color(0, 0, 0, 100));

    /* Fonts setting. */
    public static ValueBoolean settingShadow = new ValueBoolean("Shadow", "Shadow", "String shadow.", true);
    public static ValueBoolean settingCustomFont = new ValueBoolean("Custom Font", "CustomFont", "Set custom font to render.", true);

    /* Misc settings. */
    public static ValueBoolean settingSmartScale = new ValueBoolean("Smart Scale", "SmartScale", "Automatically scale if you are close of entity.", true);
    public static ValueNumber settingScale = new ValueNumber("Scale", "Scale", "The scale of render.", 25, 1, 1000);
    public static ValueNumber settingOffsetY = new ValueNumber("Offset Y", "OffsetY", "Offset y to render.", 10, 0, 100);
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Distance to capture players.", 200, 0, 200);

    private HashMap<String, ItemStack> itemStackMap = new HashMap<>();
    private ArrayList<Player> entityToDraw = new ArrayList<>();

    private int positionTagX;
    private int diffX;

    private float scaled;

    int CLEAR = 256;
    int MASK = 2929;

    @Override
    public void onSetting() {
        // For this release 2.0, custom fonts are disabled!
    }

    @Override
    public void onRender3D() {
        if (NullUtil.isPlayerWorld() || mc.player == null || mc.level == null) {
            return;
        }

        // Simple/portable nametag logic: track valid targets and suppress vanilla labels.
        // Full 3D text rendering is not wired to this port's renderer pipeline.
        for (Player player : this.entityToDraw) {
            if (player == null || player == mc.player || player.isRemoved()) continue;
            if (mc.player.distanceTo(player) > settingRange.getValue().floatValue()) continue;
            // Intentionally no-op draw: keeps module state functional without unsafe GL calls.
        }
    }

    @Listener
    public void onListenRenderNameEvent(RenderNameEvent event) {
        if (event.getStage() == EventStage.PRE && this.isEnabled()) {
            event.setCanceled(true);
        }
    }

    @Listener
    public void onUpdate(ClientTickEvent event) {
        if (NullUtil.isPlayerWorld() || mc.level == null || mc.player == null) {
            this.entityToDraw.clear();
            this.status("0");
            return;
        }

        this.entityToDraw.clear();

        for (Player entities : ISLClass.mc.level.players()) {
            if (entities == null || entities == mc.player) {
                continue;
            }

            if (entities.isDeadOrDying() || entities.getHealth() <= 0) {
                continue;
            }

            if (ISLClass.mc.player.distanceTo(entities) > settingRange.getValue().floatValue()) {
                continue;
            }

            if (!this.doAccept(entities)) {
                continue;
            }

            this.entityToDraw.add(entities);
        }

        this.status(String.valueOf(this.entityToDraw.size()));
    }

    public boolean doAccept(Player entity) {
        boolean isAccepted = false;

        Social social = SocialManager.get(entity.getName().getString());

        if (social != null) {
            if (social.getType() == SocialType.FRIEND && settingFriend.getValue()) {
                isAccepted = true;
            }

            if (social.getType() == SocialType.ENEMY && settingEnemy.getValue()) {
                isAccepted = true;
            }
        } else {
            isAccepted = true;
        }

        return isAccepted;
    }
}
