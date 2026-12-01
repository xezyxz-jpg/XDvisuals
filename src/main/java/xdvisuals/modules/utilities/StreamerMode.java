package xdvisuals.modules.utilities;

import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.BooleanSetting;

@ModuleInfo(a="Streamer Mode", b="Hides player and server information.", c=ModuleCategory.UTILITIES)
public class StreamerMode
extends XDvisualsModule {
    public final BooleanSetting hidePlayerName = new BooleanSetting("Скрыть имя игрока", true);
    public final BooleanSetting hideServerNumber = new BooleanSetting("Скрыть номер сервера", true);
    public final BooleanSetting hideDebugInfo = new BooleanSetting("Скрыть отладочную инфу", true);
}

