package xdvisuals.modules.hud;

import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.NumberSetting;

@ModuleInfo(a="Cooldowns HUD", b="Displays item cooldowns on screen.", c=ModuleCategory.HUD)
public class CooldownsHud
extends XDvisualsModule {
    private final NumberSetting scale = new NumberSetting("Масштаб", 1.0f, 1.0f, 2.0f, 0.1f);

    public CooldownsHud() {
        this.collectSettings();
    }

    public NumberSetting n() {
        return this.scale;
    }
}

