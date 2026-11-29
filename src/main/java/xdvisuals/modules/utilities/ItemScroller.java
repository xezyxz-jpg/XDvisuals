package xdvisuals.modules.utilities;

import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.NumberSetting;

@ModuleInfo(a="Item Scroller", b="Quickly moves items while Shift and left mouse are held.", c=ModuleCategory.UTILITIES)
public class ItemScroller
extends XDvisualsModule {
    public final NumberSetting delay = new NumberSetting("Задержка", 50.0f, 10.0f, 500.0f, 10.0f);
}

