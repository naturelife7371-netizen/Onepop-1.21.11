package rina.onepop.club.client.component;

import rina.onepop.club.api.component.Component;
import rina.onepop.club.api.component.StringType;
import rina.onepop.club.api.component.impl.ComponentSetting;
import net.minecraft.world.item.ItemStack;

import java.awt.*;

/**
 * @author SrRina
 * @since 04/04/2021 at 18:57
 **/
public class ComponentInventory extends Component {
    /* Misc settings. */
    public static ComponentSetting<Integer> settingAlpha = new ComponentSetting<>("Alpha", "Alpha", "The background alpha!", 100, 0, 255);

    public ComponentInventory() {
        super("Inventory", "Inventory", "Inventory preview.", StringType.NOT_USE);
    }

    @Override
    public void onRender(float partialTicks) {
        if (mc.player == null || mc.level == null) {
            return;
        }

        // 1.21.11 port stub: item rendering requires GuiGraphics context.
        this.render(0, 0, this.rect.getWidth(), this.rect.getHeight(), new Color(0, 0, 0, settingAlpha.getValue()));

        // Preserve slot iteration structure without 1.12 render calls.
        for (int i = 0; i < 27; i++) {
            ItemStack itemStack = mc.player.getInventory().getItem(i + 9);
            if (itemStack != null && !itemStack.isEmpty()) {
                // no-op
            }
        }

        this.rect.setWidth(144);
        this.rect.setHeight(48);
    }
}
