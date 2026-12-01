package xdvisuals.modules.visuals;

import xdvisuals.events.HudRenderPostEvent;
import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.modules.visuals.ShulkerPreviewRenderer;
import xdvisuals.settings.BooleanSetting;
import meteordevelopment.orbit.EventHandler;
import ru.xdvisuals.XDvisuals;

@ModuleInfo(a="ShulkerPreview", b="Просмотр содержимого шалкеров без открытия (в инвентаре при наводении и когда шалкер дропнут).", c=ModuleCategory.VISUALS)
public class ShulkerPreview
extends XDvisualsModule {
    public final BooleanSetting inventoryPreview = new BooleanSetting("Наведение на инвентарь", true);
    public final BooleanSetting worldPreview = new BooleanSetting("Выброшенные предметы", true);

    @EventHandler
    public void onHudRenderPost(HudRenderPostEvent f3zcs42) {
        ShulkerPreviewRenderer.renderWorldTarget(c, f3zcs42.a(), XDvisuals.getInstance().getRender());
    }

    public ShulkerPreview() {
        this.collectSettings();
    }
}

