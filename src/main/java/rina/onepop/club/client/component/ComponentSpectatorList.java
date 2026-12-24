package rina.onepop.club.client.component;

import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.player.Player;
import rina.onepop.club.api.component.Component;
import rina.onepop.club.api.component.StringType;
import rina.onepop.club.api.component.impl.ComponentSetting;
import rina.onepop.club.api.social.management.SocialManager;
import rina.onepop.club.api.social.type.SocialType;
import rina.onepop.club.api.util.client.NullUtil;

/**
 * @author Rina
 * @since 12/10/2021 at 00:14pm
 **/
public class ComponentSpectatorList extends Component {
    public static ComponentSetting<Integer> settingRange = new ComponentSetting<>("Range", "Range", "Delimit a range.", 24, 4, 64);

    public ComponentSpectatorList() {
        super("Spectator List", "SpectatorList", "Render all spectator close of you.", StringType.USE);
    }

    private int lastTick;
    private String bufferedNamesSpectator;

    @Override
    public void onRender(float partialTicks) {
        if (NullUtil.isPlayerWorld() || mc.level == null || mc.player == null) {
            return;
        }

        if (this.lastTick >= 30) {
            this.clear();

            for (Player entities : mc.level.players()) {
                if (entities.isSpectator() && mc.player.distanceTo(entities) <= settingRange.getValue()) {
                    String name = entities.getName().getString();
                    this.add(SocialManager.is(name, SocialType.FRIEND) ? ChatFormatting.AQUA + name : name);
                }
            }

            this.lastTick = 0;
        }

        this.render(this.bufferedNamesSpectator, 0, 0);

        this.rect.setWidth(this.getStringWidth(this.bufferedNamesSpectator));
        this.rect.setHeight(this.getStringHeight(this.bufferedNamesSpectator));

        this.lastTick++;
    }

    public void clear() {
        this.bufferedNamesSpectator = "";
    }

    public void add(String name) {
        if (this.bufferedNamesSpectator == null || this.bufferedNamesSpectator.isEmpty()) {
            this.bufferedNamesSpectator = name;
        } else {
            this.bufferedNamesSpectator = this.bufferedNamesSpectator + ChatFormatting.RESET + ", " + name;
        }
    }
}
