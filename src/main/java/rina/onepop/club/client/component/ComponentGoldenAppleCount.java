package rina.onepop.club.client.component;

import net.minecraft.ChatFormatting;
import rina.onepop.club.api.component.Component;
import rina.onepop.club.api.component.StringType;
import rina.onepop.club.api.component.impl.ComponentSetting;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;

/**
 * @author SrRina
 * @since 07/04/2021 at 13:52
 **/
public class ComponentGoldenAppleCount extends Component {
    private final ComponentSetting<GoldenAppleType> settingType = new ComponentSetting<>("Type", "Type", "The type.", GoldenAppleType.TEXT);
    public int goldenApples;

    public ComponentGoldenAppleCount() {
        super("Golden Apple Count", "GoldenAppleCount", "Counts golden apples for you!", StringType.USE);
    }

    @Override
    public void onRender(float partialTicks) {
        if (mc.player == null) {
            return;
        }

        this.goldenApples = 0;
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.getItem() == Items.GOLDEN_APPLE) this.goldenApples += stack.getCount();
        }

        if (mc.player.getOffhandItem().getItem() == Items.GOLDEN_APPLE) {
            this.goldenApples += mc.player.getOffhandItem().getCount();
        }

        // 1.21.11 port stub: icon rendering removed (no GuiGraphics in this API).
        String count = "Golden Apples " + ChatFormatting.GRAY + this.goldenApples;
        this.render(count, 0, 0);
        this.rect.setWidth(this.getStringWidth(count));
        this.rect.setHeight(this.getStringHeight(count));
    }
}
