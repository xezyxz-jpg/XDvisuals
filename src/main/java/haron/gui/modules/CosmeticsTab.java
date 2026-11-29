package haron.gui.modules;

import haron.gui.core.ClickGuiTabType;
import haron.module.ModuleCategory;

/**
 * Dedicated cosmetics page. It reuses the existing module cards and settings
 * UI, but keeps the category selector locked to cosmetics.
 */
public final class CosmeticsTab extends ModulesTab {
    private static final String[] CATEGORIES = new String[]{"Косметика"};

    public CosmeticsTab() {
        super();
        super.a(ModuleCategory.COSMETICS);
    }

    @Override
    public String[] c() {
        return CATEGORIES;
    }

    @Override
    public int d() {
        return 0;
    }

    @Override
    public ClickGuiTabType a() {
        return ClickGuiTabType.COSMETICS;
    }

    @Override
    public void a(int index) {
        if (index == 0) {
            super.a(ModuleCategory.COSMETICS);
        }
    }
}
