package xdvisuals.modules.visuals;

import xdvisuals.core.BooleanCoercion;
import xdvisuals.module.ModuleManager;
import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.ColorSetting;
import xdvisuals.settings.ModeSetting;
import xdvisuals.settings.BooleanSetting;
import java.awt.Color;

@ModuleInfo(a="Hit Color", b="Изменяет цвет сущностей при получении урона", c=ModuleCategory.VISUALS)
public class HitColor
extends XDvisualsModule {
    private final ModeSetting e = new ModeSetting("Режим", new String[]{"Полностью", "Скин"}, "Полностью");
    private final BooleanSetting f = new BooleanSetting("Цвет клиента", true);
    private final ColorSetting g = new ColorSetting("Кастомный цвет", Color.RED).a(() -> BooleanCoercion.from((Boolean)this.f.k() != false ? 0 : 1));
    public static int a;
    public static boolean b;

    public Color n() {
        return (Boolean)this.f.k() == false ? (Color)this.g.k() : ModuleManager.CLIENT_COLOR.n();
    }

    public boolean o() {
        return this.k();
    }

    public boolean p() {
        int n = 522;
        return this.e.c("Полностью");
    }
}

