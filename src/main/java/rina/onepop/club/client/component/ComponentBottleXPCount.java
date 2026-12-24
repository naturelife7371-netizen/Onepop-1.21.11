package rina.onepop.club.client.component;

import net.minecraft.ChatFormatting;
import rina.onepop.club.api.component.Component;
import rina.onepop.club.api.component.StringType;
import rina.onepop.club.api.component.impl.ComponentSetting;
import net.minecraft.world.item.Items;

public class ComponentBottleXPCount extends Component {
    ComponentSetting<String> settingType = new ComponentSetting<>("Type", "Type", "The type.", "TEXT");
    public int bottleXPs;

    public ComponentBottleXPCount() {
        super("Bottle XP Count", "BottleXPCount", "Counts bottle xp for you!", StringType.USE);
    }

    @Override
    public void onRender(float partialTicks) {
        if (mc.player == null) return;
        this.bottleXPs = 0;
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            var stack = mc.player.getInventory().getItem(i);
            if (stack.getItem() == Items.EXPERIENCE_BOTTLE) this.bottleXPs += stack.getCount();
        }
        if (mc.player.getOffhandItem().getItem() == Items.EXPERIENCE_BOTTLE) this.bottleXPs += mc.player.getOffhandItem().getCount();
        String count = "Bottle XP " + ChatFormatting.GRAY + this.bottleXPs;
        this.render(count, 0, 0);
        this.rect.setWidth(this.getStringWidth(count));
        this.rect.setHeight(this.getStringHeight(count));
    }
}
