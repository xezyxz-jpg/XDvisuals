package xdvisuals.modules.utilities;

import xdvisuals.events.ClientTickEvent;
import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.NumberSetting;
import xdvisuals.settings.TextTokenType;
import xdvisuals.settings.ModeSetting;
import xdvisuals.settings.ValidatedTextSetting;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;

@ModuleInfo(a="Auto Eat", b="Automatically eats food at the selected hunger level.", c=ModuleCategory.UTILITIES)
public class AutoEat
extends XDvisualsModule {
    private final ModeSetting mode = new ModeSetting("Режим", new String[]{"Hand", "Command"}, "Hand");
    private final ValidatedTextSetting command = new ValidatedTextSetting("Command", TextTokenType.COMMAND, "/feed", "").a(() -> {
        return this.mode.b("Command");
    });
    private final NumberSetting hungerLevel = new NumberSetting("Уровень голода", 15.0f, 1.0f, 20.0f, 1.0f);

    @Override
    public void f() {
        super.f();
    }

    private boolean a(ItemStack itemStack) {
        return itemStack != null && itemStack.getComponents().contains(DataComponentTypes.FOOD);
    }

    @EventHandler
    public void a(ClientTickEvent q8krcw2) {
    }
}

