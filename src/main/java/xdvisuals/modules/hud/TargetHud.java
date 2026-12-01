package xdvisuals.modules.hud;

import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.NumberSetting;
import xdvisuals.settings.BooleanSetting;

@ModuleInfo(a="Target HUD", b="Shows target information.", c=ModuleCategory.HUD)
public class TargetHud
extends XDvisualsModule {
    private final NumberSetting scale = new NumberSetting("Масштаб", 1.0f, 1.0f, 2.0f, 0.1f);
    private final BooleanSetting showArmor = new BooleanSetting("Броня", true);
    private final BooleanSetting showDurability = new BooleanSetting("Прочность", true);

    public boolean isShowDurability() {
        return this.showDurability.get();
    }

    public boolean isShowArmor() {
        return this.showArmor.get();
    }

    public TargetHud() {
        this.collectSettings();
    }

    public NumberSetting n() {
        return this.scale;
    }
}

