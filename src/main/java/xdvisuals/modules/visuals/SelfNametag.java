package xdvisuals.modules.visuals;

import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.BooleanSetting;

@ModuleInfo(a="Self Nametag", b="Shows your nametag in third person.", c=ModuleCategory.VISUALS)
public class SelfNametag
extends XDvisualsModule {
    public final BooleanSetting showHP = new BooleanSetting("Показывать HP", true);
    public final BooleanSetting showBg = new BooleanSetting("Фон за текстом", true);
}

