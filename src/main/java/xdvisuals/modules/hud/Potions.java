package xdvisuals.modules.hud;

import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.NumberSetting;
import xdvisuals.settings.BooleanSetting;

@ModuleInfo(a="Potions", b="Shows active potion effects.", c=ModuleCategory.HUD)
public class Potions
extends XDvisualsModule {
    private final BooleanSetting vanillaHud = new BooleanSetting("Ванильный HUD", false);
    private final NumberSetting scale = new NumberSetting("Масштаб", 1.0f, 1.0f, 2.0f, 0.1f);

    public Potions() {
        this.collectSettings();
    }

    public BooleanSetting n() {
        return this.vanillaHud;
    }

    public NumberSetting o() {
        return this.scale;
    }
}

