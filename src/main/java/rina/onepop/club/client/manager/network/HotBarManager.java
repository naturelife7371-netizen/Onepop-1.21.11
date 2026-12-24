package rina.onepop.club.client.manager.network;
import rina.onepop.club.api.manager.Manager;
public class HotBarManager extends Manager {
    public static HotBarManager INSTANCE;
    public HotBarManager(){ super("HotBar","HotBar manager"); INSTANCE=this; }
    public void desync(){}
    public void sync(){}
}
