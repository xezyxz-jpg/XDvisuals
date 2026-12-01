package xdvisuals.gui.core;

import xdvisuals.gui.core.ClickGuiTabType;
import java.awt.Color;

enum DockTab {
    MODULES_VISUALS(ClickGuiTabType.MODULES, "☄", "Render", new Color(255, 160, 55, 210), 0),
    MODULES_HUD(ClickGuiTabType.MODULES, "♳", "HUD", new Color(255, 160, 55, 190), 1),
    MODULES_UTILITIES(ClickGuiTabType.MODULES, "⚙", "Utilities", new Color(255, 160, 55, 190), 2),
    MARKERS(ClickGuiTabType.MARKERS, "♂", "Markers", new Color(255, 150, 60, 190), -1),
    FRIENDS(ClickGuiTabType.FRIENDS, "☠", "Friends", new Color(255, 150, 60, 190), -1),
    EVENTS(ClickGuiTabType.EVENTS, "⏱", "Events", new Color(255, 150, 60, 190), -1);

    final ClickGuiTabType tab;
    final String icon;
    final String label;
    final Color iconColor;
    final int subCategory;

    private DockTab(ClickGuiTabType xtnc352, String string2, String label, Color color, int n2) {
        this.tab = xtnc352;
        this.icon = string2;
        this.label = label;
        this.iconColor = color;
        this.subCategory = n2;
    }
}

