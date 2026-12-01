package xdvisuals.modules.hud;

import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.NumberSetting;

@ModuleInfo(a="Media Player", b="Показывает текущую песню на экране", c=ModuleCategory.HUD)
public class MediaPlayer
extends XDvisualsModule {
    public final NumberSetting scale = new NumberSetting("Масштаб", 1.0f, 0.5f, 2.0f, 0.1f);

    public MediaPlayer() {
        this.collectSettings();
    }
}

