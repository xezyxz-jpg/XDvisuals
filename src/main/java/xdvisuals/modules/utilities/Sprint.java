package xdvisuals.modules.utilities;

import xdvisuals.events.ClientTickEvent;
import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import meteordevelopment.orbit.EventHandler;

@ModuleInfo(a="Sprint", b="Automatically holds the sprint key.", c=ModuleCategory.UTILITIES)
public class Sprint
extends XDvisualsModule {
    @EventHandler
    public void a(ClientTickEvent q8krcw2) {
        if (Sprint.c.player != null) {
            Sprint.c.options.sprintKey.setPressed(Sprint.c.player.age > 3);
        }
    }
}

