package rina.onepop.club.client.component;

import net.minecraft.ChatFormatting;
import rina.onepop.club.api.component.Component;
import rina.onepop.club.api.component.StringType;
import rina.onepop.club.api.component.impl.ComponentSetting;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;

/**
 * @author SrRina
 * @author Manesko
 * @since 07/04/2021 at 13:52
 **/
public class ComponentTotemCount extends Component {

    public int totems;

    ComponentSetting<Type> settingType = new ComponentSetting<>("Type", "Type", "The type.", Type.TEXT);

    public ComponentTotemCount() {
        super("Totem Count", "TotemCount", "Counts totems for you!", StringType.USE);
    }

    @Override
    public void onRender(float partialTicks) {
        if (mc.player == null) {
            return;
        }

        this.totems = 0;
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.getItem() == Items.TOTEM_OF_UNDYING) this.totems += stack.getCount();
        }
        if (mc.player.getOffhandItem().getItem() == Items.TOTEM_OF_UNDYING) {
            this.totems += mc.player.getOffhandItem().getCount();
        }

        // 1.21.11 port stub: icon rendering removed (no GuiGraphics in this API).
        String count = "Totems " + ChatFormatting.GRAY + this.totems;
        this.render(count, 0, 0);
        this.rect.setWidth(this.getStringWidth(count));
        this.rect.setHeight(this.getStringHeight(count));
    }
}
