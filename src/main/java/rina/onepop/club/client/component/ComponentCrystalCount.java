package rina.onepop.club.client.component;

import net.minecraft.ChatFormatting;
import rina.onepop.club.api.component.Component;
import rina.onepop.club.api.component.StringType;
import rina.onepop.club.api.component.impl.ComponentSetting;
import net.minecraft.world.item.Items;

public class ComponentCrystalCount extends Component {
    ComponentSetting<String> settingType = new ComponentSetting<>("Type", "Type", "The type.", "TEXT");
    public int crystals;

    public ComponentCrystalCount() {
        super("Crystal Count", "CrystalCount", "Counts crystals for you!", StringType.USE);
    }

    @Override
    public void onRender(float partialTicks) {
        if (mc.player == null) return;
        this.crystals = 0;
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            var stack = mc.player.getInventory().getItem(i);
            if (stack.getItem() == Items.END_CRYSTAL) this.crystals += stack.getCount();
        }
        if (mc.player.getOffhandItem().getItem() == Items.END_CRYSTAL) this.crystals += mc.player.getOffhandItem().getCount();
        String count = "Crystals " + ChatFormatting.GRAY + this.crystals;
        this.render(count, 0, 0);
        this.rect.setWidth(this.getStringWidth(count));
        this.rect.setHeight(this.getStringHeight(count));
    }
}
