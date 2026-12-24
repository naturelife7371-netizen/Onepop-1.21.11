package rina.onepop.club.client.module.misc;

import net.minecraft.ChatFormatting;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.util.chat.ChatUtil;
import rina.onepop.club.client.event.client.ClientTickEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.util.ArrayList;
import java.util.List;

@Registry(name = "Visual Range", tag = "VisualRange", description = "Get players on visual range.", category = ModuleCategory.RENDER)
public class ModuleVisualRange extends Module {
    private List<String> people;

    @Override
    public void onEnable() {
        people = new ArrayList<>();
    }

    @Listener
    public void onUpdate(ClientTickEvent event) {
        if (ISLClass.mc.level == null || ISLClass.mc.player == null) {
            return;
        }

        List<String> playersNow = new ArrayList<>();
        for (Player e : ISLClass.mc.level.players()) {
            if (e.getName().getString().equals(Onepop.MC.player.getName().getString())) continue;
            playersNow.add(e.getName().getString());
        }

        // Jake stop skid from bubby client. (joke (joke (joke (joke (crystalinqq)))))
        //this was not a skid
        if (playersNow.size() > 0) {
            for (String name : playersNow) {
                if (!people.contains(name)) {
                    ChatUtil.print(ChatFormatting.GRAY + name + ChatFormatting.RESET + " is now in your visual range");
                    people.add(name); // My son.
                }
            }
        }
    }
}
