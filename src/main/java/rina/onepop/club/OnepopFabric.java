package rina.onepop.club;

import net.fabricmc.api.ClientModInitializer;

public class OnepopFabric implements ClientModInitializer {
    public static final Onepop INSTANCE = new Onepop();

    @Override
    public void onInitializeClient() {
        INSTANCE.onClientStarted();
    }
}
