package rina.onepop.club.api;

import net.minecraft.client.Minecraft;

/**
 * @author SrRina
 * @since 06/12/20 at 01:04am
 */
public interface ISLClass {
    Minecraft mc = Minecraft.getInstance();

    /**
     * Make the class savable;
     */
    void onSave();

    /**
     * Make the class loadable;
     */
    void onLoad();
}