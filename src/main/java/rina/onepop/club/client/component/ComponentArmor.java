package rina.onepop.club.client.component;

import rina.onepop.club.api.component.Component;
import rina.onepop.club.api.component.StringType;
import rina.onepop.club.api.component.impl.ComponentSetting;
import me.rina.turok.util.TurokDisplay;
import net.minecraft.world.item.ItemStack;
import java.awt.*;

public class ComponentArmor extends Component {
    public static ComponentSetting<Boolean> settingHotbar = new ComponentSetting<>("Hotbar Position", "HotbarPosition", "Set the position in the hotbar.", true);
    public static ComponentSetting<Boolean> settingReverse = new ComponentSetting<>("Reverse", "Reverse", "Reverse armor.", false);

    public ComponentArmor() {
        super("Armor", "Armor", "Armor preview.", StringType.NOT_USE);
    }

    @Override
    public void onRender(float partialTicks) {
        if (mc.player == null || mc.level == null) return;
        this.render(0, 0, this.rect.getWidth(), this.rect.getHeight(), new Color(0, 0, 0, 0));
        final TurokDisplay display = new TurokDisplay(mc);
        final int l = display.getScaledWidth() / 2;
        final int k = display.getScaledHeight() - 55;
        if (settingHotbar.getValue()) { this.rect.setX(l + 8); this.rect.setY(k); }
        this.rect.setHeight(16); this.rect.setWidth(64);
    }
}
