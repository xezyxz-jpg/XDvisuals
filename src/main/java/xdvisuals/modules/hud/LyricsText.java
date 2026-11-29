package xdvisuals.modules.hud;

import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.NumberSetting;
import xdvisuals.settings.BooleanSetting;

@ModuleInfo(a="Lyrics Text", b="Показывает текст текущей песни на экране", c=ModuleCategory.HUD)
public class LyricsText
extends XDvisualsModule {
    public final NumberSetting fontSize = new NumberSetting("Размер шрифта", 2.0f, 1.0f, 4.0f, 0.1f);
    public final BooleanSetting shadow = new BooleanSetting("Тень", true);
    public final BooleanSetting background = new BooleanSetting("Фон", true);

    public LyricsText() {
        this.collectSettings();
    }
}

