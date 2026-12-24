package rina.onepop.club.client.manager.entity;

import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import rina.onepop.club.api.manager.Manager;
import rina.onepop.club.api.util.item.SlotUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * @author SrRina
 * @since 01/03/2021 at 09:45
 **/
public class EntityWorldManager extends Manager {
    public static EntityWorldManager INSTANCE;

    private HashMap<Integer, Entity> entitySavedList;
    private RemotePlayer entityPlayerSP;

    private boolean inventoryDataSync;

    public EntityWorldManager() {
        super("Entity World Manager", "Save or request entity from space abstract client.");

        this.entitySavedList = new HashMap<>();

        INSTANCE = this;
    }

    public void setEntitySavedList(HashMap<Integer, Entity> entitySavedList) {
        this.entitySavedList = entitySavedList;
    }

    public HashMap<Integer, Entity> getEntitySavedList() {
        return entitySavedList;
    }

    public void saveEntity(int entityId, Entity entity) {
        this.entitySavedList.put(entityId, entity);
    }

    public Entity removeEntity(int entityId) {
        Entity entity = this.getEntity(entityId);

        if (entity != null) {
            this.entitySavedList.remove(entityId);
        }

        return entity;
    }

    public Entity getEntity(int entityId) {
        return this.entitySavedList.get(entityId);
    }

    public RemotePlayer getLocalPlayer() {
        return entityPlayerSP;
    }

    public void setInventoryDataSync(boolean inventoryDataSync) {
        this.inventoryDataSync = inventoryDataSync;
    }

    public boolean getInventoryDataSync() {
        return inventoryDataSync;
    }

    public static void setCurrentItem(int slot) {
        if (INSTANCE.getLocalPlayer() == null) {
            return;
        }

        if (slot == -1 || slot > 9) {
            unsetCurrentItem();
            return;
        }

        INSTANCE.setInventoryDataSync(false);
        INSTANCE.getLocalPlayer().getInventory().selected = slot;
        INSTANCE.getLocalPlayer().setItemInHand(InteractionHand.MAIN_HAND, SlotUtil.getItemStack(slot));
    }

    public static void unsetCurrentItem() {
        INSTANCE.setInventoryDataSync(true);
    }

    @Override
    public void onUpdateAll() {
        this.updatePlayerSP();

        for (Map.Entry<Integer, Entity> entities : new HashMap<>(this.entitySavedList).entrySet()) {
            int id = entities.getKey();
            Entity entity = entities.getValue();

            boolean isManageable = entity == null || entity.isRemoved();

            if (entity instanceof LivingEntity entityLivingBase) {
                if (entityLivingBase.getHealth() < 0f || !entityLivingBase.isAlive()) {
                    isManageable = true;
                }
            }

            if (entity instanceof Player entityPlayer && mc.getConnection() != null) {
                PlayerInfo playerInfo = mc.getConnection().getPlayerInfo(entityPlayer.getUUID());
                if (playerInfo == null) {
                    isManageable = true;
                }
            }

            if (isManageable) {
                this.entitySavedList.remove(id);
            }
        }
    }

    protected void updatePlayerSP() {
        if (mc.player == null || mc.level == null) {
            return;
        }

        if (this.entityPlayerSP == null) {
            this.entityPlayerSP = new RemotePlayer(mc.level, mc.player.getGameProfile());
        }

        // 1.21 port note: direct inventory object swapping is not safe/compatible; skip sync.
    }
}
