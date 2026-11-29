package xdvisuals.modules.hud;

import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.NumberSetting;

@ModuleInfo(a="Inventory HUD", b="Отображение инвентаря.", c=ModuleCategory.HUD)
public class InventoryHud
extends XDvisualsModule {
    private final NumberSetting scale = new NumberSetting("Масштаб", 1.0f, 0.8f, 2.0f, 0.1f);

    public InventoryHud() {
        this.collectSettings();
    }

    public NumberSetting n() {
        return this.scale;
    }
}

