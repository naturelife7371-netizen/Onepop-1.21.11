package rina.onepop.club;

import net.fabricmc.api.ClientModInitializer;

public class OnepopFabric implements ClientModInitializer {
    public static Onepop INSTANCE;

    @Override
    public void onInitializeClient() {
        INSTANCE = new Onepop();
        INSTANCE.onClientStarted();
    }
}
