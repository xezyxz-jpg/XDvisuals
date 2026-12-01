package xdvisuals.modules.hud;

import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.NumberSetting;
import xdvisuals.settings.BooleanSetting;

@ModuleInfo(a="Watermark", b="Отображает водяной знак клиента", c=ModuleCategory.HUD)
public class Watermark
extends XDvisualsModule {
    public final BooleanSetting showFps = new BooleanSetting("FPS", true);
    public final BooleanSetting showPing = new BooleanSetting("Пинг", true);
    public final NumberSetting scale = new NumberSetting("Размер", 1.0f, 0.5f, 2.0f, 0.05f);

    public Watermark() {
        this.collectSettings();
    }
}

