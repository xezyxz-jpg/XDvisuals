package xdvisuals.module;

import xdvisuals.client.MinecraftClientAccess;
import xdvisuals.hud.core.HudServiceInfo;
import xdvisuals.hud.core.HudService;

@HudServiceInfo(enabledByDefault=true)
public class ModuleAccessService
extends HudService
implements MinecraftClientAccess {
    public boolean isModuleAllowed(String string) {
        return true;
    }

    public boolean a(String string) {
        return this.isModuleAllowed(string);
    }

    @Override
    public void initialize() {
        super.initialize();
    }
}
