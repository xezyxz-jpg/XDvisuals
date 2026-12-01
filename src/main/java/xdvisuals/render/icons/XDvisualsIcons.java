package xdvisuals.render.icons;

import xdvisuals.render.icons.IconTexture;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;
import ru.xdvisuals.XDvisuals;

public final class XDvisualsIcons {
    public static final String WATER = "water";
    public static final String ARROW_V = "arrow_v";
    public static final String KEYBOARD = "keyboard";
    public static final String ICON = "icon";
    public static final String BUBBLE_1 = "bubble_1";
    public static final String BUBBLE_2 = "bubble_2";
    public static final String LIGHTNING = "lightning";
    public static final String PULSE_ICON = "pulse_icon";
    public static final String SEARCH = "search";
    public static final String ARROW = "arrow";
    public static final String UP_ARROW = "up_arrow";
    public static final String LOGO = "logo";
    public static final String CALENDAR = "calendar";
    public static final String DEATH = "death";
    public static final String DIAMOND = "diamond";
    public static final String FAST = "fast";
    public static final String HOME = "home";
    public static final String LOCKED = "locked";
    public static final String MOUNTAIN = "mountain";
    public static final String REPAIR = "repair";
    public static final String SHIELD = "shield";
    public static final String TRASH = "trash";
    public static final String PLAY = "play";
    public static final String SHARE = "share";
    public static final String SAVE = "save";
    public static final String PLUS = "plus";
    public static final String KEY = "key";
    public static final String EDIT = "edit";
    public static final String LOAD = "load";
    public static final String PULSE_ICO = "pulse_ico";
    private static final String DEFAULT_KEY = "icon";
    private static final Map<String, IconTexture> TEXTURES = new HashMap<String, IconTexture>();

    private static void registerPotionAliases() {
        IconTexture hclqea2 = TEXTURES.get("potions");
        for (String string : new String[]{"absorption", "bad_omen", "blindness", "conduit_power", "dolphins_grace", "fire_resistance", "glowing", "haste", "health_boost", "hero_of_the_village", "hunger", "instant_damage", "instant_health", "invisibility", "jump_boost", "levitation", "luck", "mining_fatigue", "nausea", "night_vision", "poison", "regeneration", "resistance", "saturation", "slow_falling", "slowness", "speed", "strength", "unluck", "water_breathing", "weakness", "wither"}) {
            TEXTURES.put(string, hclqea2);
        }
    }

    private XDvisualsIcons() {
    }

    public static Identifier get(String string) {
        IconTexture hclqea2 = XDvisualsIcons.getInfo(string);
        return hclqea2 == null ? Identifier.of((String)"xdvisuals", (String)"textures/icon.png") : hclqea2.a();
    }

    public static void load() {
        if (TEXTURES.isEmpty()) {
            XDvisualsIcons.register("shadow", "textures/shadow.png");
            XDvisualsIcons.register("logo", "textures/xdvisuals_logo.png");
            XDvisualsIcons.register("logo_menu", "textures/xdvisuals_logo.png");
            XDvisualsIcons.register("icon", "textures/icon.png");
            XDvisualsIcons.register("bubble_1", "textures/bubble_1.png");
            XDvisualsIcons.register("bubble_2", "textures/bubble_2.png");
            XDvisualsIcons.register("up_arrow", "textures/up_arrow.png");
            XDvisualsIcons.register("arrow", "textures/arrow.png");
            XDvisualsIcons.register("target", "textures/target.png");
            XDvisualsIcons.register("search", "textures/clickgui/search.png");
            XDvisualsIcons.register("keyboard", "textures/clickgui/keyboard.png");
            XDvisualsIcons.register("calendar", "textures/clickgui/calendar.png");
            XDvisualsIcons.register("death", "textures/clickgui/death.png");
            XDvisualsIcons.register("diamond", "textures/clickgui/diamond.png");
            XDvisualsIcons.register("fast", "textures/clickgui/fast.png");
            XDvisualsIcons.register("home", "textures/clickgui/home.png");
            XDvisualsIcons.register("locked", "textures/clickgui/locked.png");
            XDvisualsIcons.register("mountain", "textures/clickgui/mountain.png");
            XDvisualsIcons.register("repair", "textures/clickgui/repair.png");
            XDvisualsIcons.register("shield", "textures/clickgui/shield.png");
            XDvisualsIcons.register("trash", "textures/clickgui/trash.png");
            XDvisualsIcons.register("play", "textures/clickgui/play.png");
            XDvisualsIcons.register("share", "textures/clickgui/share.png");
            XDvisualsIcons.register("save", "textures/clickgui/save.png");
            XDvisualsIcons.register("plus", "textures/clickgui/plus.png");
            XDvisualsIcons.register("key", "textures/clickgui/key.png");
            XDvisualsIcons.register("edit", "textures/clickgui/edit.png");
            XDvisualsIcons.register("load", "textures/clickgui/load.png");
            XDvisualsIcons.register("bell", "textures/clickgui/bell.png");
            XDvisualsIcons.register("warning", "textures/clickgui/warning.png");
            XDvisualsIcons.register("music", "textures/clickgui/music.png");
            XDvisualsIcons.register("arrows_left", "textures/clickgui/arrows_left.png");
            XDvisualsIcons.register("arrows_right", "textures/clickgui/arrows_right.png");
            XDvisualsIcons.register("pause", "textures/clickgui/pause.png");
            XDvisualsIcons.register("play_button", "textures/clickgui/play_button.png");
            XDvisualsIcons.register("hotkeys", "textures/clickgui/hotkeys.png");
            XDvisualsIcons.register("cooldowns", "textures/clickgui/cooldowns.png");
            XDvisualsIcons.register("configs", "textures/clickgui/configs.png");
            XDvisualsIcons.register("events", "textures/clickgui/events.png");
            XDvisualsIcons.register("friends", "textures/clickgui/friends.png");
            XDvisualsIcons.register("hud", "textures/clickgui/hud.png");
            XDvisualsIcons.register("markers", "textures/clickgui/markers.png");
            XDvisualsIcons.register("modules", "textures/clickgui/modules.png");
            XDvisualsIcons.register("utilities", "textures/clickgui/utilities.png");
            XDvisualsIcons.register("visuals", "textures/clickgui/visuals.png");
            XDvisualsIcons.register("example_group", "textures/clickgui/example_group.png");
            XDvisualsIcons.registerPotionAliases();
        }
    }

    private static void register(String string, String string2) {
        Identifier identifier = Identifier.of((String)"xdvisuals", (String)string2);
        int n = 1;
        int n2 = 1;
        try {
            InputStream inputStream = XDvisualsIcons.class.getResourceAsStream(XDvisualsIcons.$sf$0(string2));
            if (inputStream == null) {
                XDvisuals.getLOGGER().warn("[XDvisualsIcons] Texture file NOT FOUND on classpath: /assets/xdvisuals/{} (key={}, id={})", (Object)string2, (Object)string, (Object)identifier);
            } else {
                NativeImage nativeImage = NativeImage.read((InputStream)inputStream);
                n = nativeImage.getWidth();
                n2 = nativeImage.getHeight();
                nativeImage.close();
                if (string.equals("logo")) {
                    XDvisuals.getLOGGER().info("[XDvisualsIcons] Loaded LOGO texture: path=/assets/xdvisuals{} id={} size={}x{}", (Object)string2, (Object)identifier, (Object)n, (Object)n2);
                }
            }
            if (inputStream != null) {
                inputStream.close();
            }
        }
        catch (IOException iOException) {
            XDvisuals.getLOGGER().warn("[XDvisualsIcons] Failed to read texture: /assets/xdvisuals/{}", (Object)string2, (Object)iOException);
        }
        TEXTURES.put(string, new IconTexture(identifier, n, n2));
    }

    private static String normalizeKey(String string) {
        return string == null || string.isBlank() || !string.matches("[a-z0-9_./-]+") ? "icon" : string;
    }

    public static IconTexture getInfo(String string) {
        XDvisualsIcons.load();
        IconTexture hclqea2 = TEXTURES.get(XDvisualsIcons.normalizeKey(string));
        return hclqea2 != null ? hclqea2 : TEXTURES.get("icon");
    }

    private static /* synthetic */ String $sf$0(String string) {
        int n = 272;
        return "/assets/xdvisuals/" + string;
    }
}

