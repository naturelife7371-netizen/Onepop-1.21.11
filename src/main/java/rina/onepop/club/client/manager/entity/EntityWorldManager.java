package rina.onepop.club.client.manager.entity;
import rina.onepop.club.api.manager.Manager;
import net.minecraft.world.entity.Entity;
public class EntityWorldManager extends Manager {
    public static EntityWorldManager INSTANCE;
    public EntityWorldManager(){ super("EntityWorld","Entity world manager"); INSTANCE=this; }
    public void init(){}
    public void refresh(){}
    public void saveEntity(int id, Entity e){}
    public void removeEntity(int id){}
}
