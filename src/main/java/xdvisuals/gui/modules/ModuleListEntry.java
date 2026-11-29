package xdvisuals.gui.modules;

import xdvisuals.gui.core.ToggleableEntry;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;

public class ModuleListEntry
implements ToggleableEntry {
    private final XDvisualsModule a;

    public ModuleListEntry(XDvisualsModule jxs16t2) {
        this.a = jxs16t2;
    }

    @Override
    public XDvisualsModule e() {
        return this.a;
    }

    public ModuleCategory i() {
        return this.a.i();
    }

    @Override
    public boolean b() {
        return this.a.k();
    }

    @Override
    public boolean d() {
        return this.g();
    }

    @Override
    public void a(boolean bl) {
        this.a.b(bl);
    }

    @Override
    public String a() {
        return this.a.g();
    }
}

