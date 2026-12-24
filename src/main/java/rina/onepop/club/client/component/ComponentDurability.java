package rina.onepop.club.client.component;

import net.minecraft.ChatFormatting;
import rina.onepop.club.api.component.Component;
import rina.onepop.club.api.component.StringType;

/**
 * @author Manesko
 * @since 12:04am 14/4/2021
 */
public class ComponentDurability extends Component {
    public ComponentDurability() {
        super("Durability", "durability", "Shows the durability of an item", StringType.USE);
    }

    @Override
    public void onRender(float partialTicks) {
        if (mc.player == null) {
            return;
        }

        int d = mc.player.getMainHandItem().getDamageValue() - mc.player.getMainHandItem().getMaxDamage();

        String dura = "Durability " + ChatFormatting.WHITE + d;

        render(dura, 0, 0);

        this.rect.setWidth(getStringWidth(dura));
        this.rect.setHeight(getStringHeight(dura));
    }
}
