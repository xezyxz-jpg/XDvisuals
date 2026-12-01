package xdvisuals.gui.core;

import xdvisuals.client.MinecraftClientAccess;
import xdvisuals.gui.core.ClickGuiTab;
import xdvisuals.gui.core.ClickGuiScreen;
import xdvisuals.gui.modules.ModulesTab;
import xdvisuals.gui.modules.ModuleCard;
import xdvisuals.module.XDvisualsModule;
import net.minecraft.client.gui.screen.Screen;

public final class ModuleSettingsRightClickHandler
implements MinecraftClientAccess {
    public static boolean handleRightClick(double d, double d2) {
        XDvisualsModule jxs16t2;
        Screen screen = ModuleSettingsRightClickHandler.c.currentScreen;
        if (!(screen instanceof ClickGuiScreen)) {
            return false;
        }
        ClickGuiTab ta3d0p2 = ((ClickGuiScreen)screen).a();
        if (!(ta3d0p2 instanceof ModulesTab)) {
            return true;
        }
        ModulesTab so7bsc2 = (ModulesTab)ta3d0p2;
        ModuleCard sudbet2 = so7bsc2.findCardAtBounds((int)d, (int)d2);
        if (sudbet2 == null || (jxs16t2 = sudbet2.l().e()) == null || jxs16t2.m().isEmpty()) {
            return true;
        }
        so7bsc2.openSettingsForCard(sudbet2);
        return true;
    }

    private ModuleSettingsRightClickHandler() {
    }
}

