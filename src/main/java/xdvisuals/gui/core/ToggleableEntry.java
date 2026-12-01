package xdvisuals.gui.core;

import xdvisuals.module.XDvisualsModule;

public interface ToggleableEntry {
    default public XDvisualsModule e() {
        return null;
    }

    public boolean b();

    default public boolean c() {
        return true;
    }

    default public boolean h() {
        return this.d();
    }

    default public int f() {
        XDvisualsModule jxs16t2 = this.e();
        if (jxs16t2 != null) {
            return jxs16t2.j();
        }
        return -1;
    }

    default public boolean d() {
        return false;
    }

    public String a();

    default public void a(int n) {
        XDvisualsModule jxs16t2 = this.e();
        if (jxs16t2 != null) {
            jxs16t2.a(n);
        }
    }

    public void a(boolean var1);

    default public boolean g() {
        XDvisualsModule jxs16t2 = this.e();
        return jxs16t2 != null && !jxs16t2.m().isEmpty();
    }
}

