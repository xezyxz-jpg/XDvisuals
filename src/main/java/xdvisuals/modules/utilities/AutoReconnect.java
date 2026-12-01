package xdvisuals.modules.utilities;

import xdvisuals.events.ClientTickEvent;
import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import meteordevelopment.orbit.EventHandler;

@ModuleInfo(a="Auto Reconnect", b="Keeps reconnect state available for the reconnect screen.", c=ModuleCategory.UTILITIES)
public class AutoReconnect
extends XDvisualsModule {
    public boolean n() {
        return false;
    }

    @EventHandler
    public void a(ClientTickEvent q8krcw2) {
    }

    public int o() {
        return 0;
    }
}

