package rina.onepop.club.client.manager.network;
import rina.onepop.club.api.manager.Manager;
public class RotationManager extends Manager {
    public static RotationManager INSTANCE;
    public RotationManager(){ super("Rotation","Rotation manager"); INSTANCE=this; }
    public void task(Rotation rotation){}
}
