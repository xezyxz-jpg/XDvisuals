package xdvisuals.gui.core;

import xdvisuals.gui.core.ClickGuiTabType;
import java.awt.Color;

enum DockTab {
    MODULES_VISUALS(ClickGuiTabType.MODULES, "☄", "Visuals", new Color(175, 95, 255, 210), 0),
    MODULES_HUD(ClickGuiTabType.MODULES, "♳", "HUD", new Color(175, 95, 255, 190), 1),
    MODULES_UTILITIES(ClickGuiTabType.MODULES, "⚙", "Utilities", new Color(175, 95, 255, 190), 2),
    MARKERS(ClickGuiTabType.MARKERS, "♂", "Markers", new Color(175, 95, 255, 190), -1),
    FRIENDS(ClickGuiTabType.FRIENDS, "☠", "Friends", new Color(175, 95, 255, 190), -1),
    EVENTS(ClickGuiTabType.EVENTS, "⏱", "Events", new Color(175, 95, 255, 190), -1),
    CONFIGS(ClickGuiTabType.CONFIGS, "▤", "Configs", new Color(175, 95, 255, 190), -1);

    final ClickGuiTabType tab;
    final String icon;
    final String label;
    final Color iconColor;
    final int subCategory;

    private DockTab(ClickGuiTabType tab, String icon, String label, Color iconColor, int subCategory) {
        this.tab = tab;
        this.icon = icon;
        this.label = label;
        this.iconColor = iconColor;
        this.subCategory = subCategory;
    }
}
