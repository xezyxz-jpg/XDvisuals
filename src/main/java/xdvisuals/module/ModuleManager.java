package xdvisuals.module;

import xdvisuals.effects.JumpCircles;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.modules.hud.EffectNotify;
import xdvisuals.modules.hud.ClientColor;
import xdvisuals.modules.hud.TargetHud;
import xdvisuals.modules.hud.Watermark;
import xdvisuals.modules.hud.Potions;
import xdvisuals.modules.hud.CooldownsHud;
import xdvisuals.modules.hud.Hotkeys;
import xdvisuals.modules.hud.ArmorHud;
import xdvisuals.modules.utilities.AutoDuel;
import xdvisuals.modules.utilities.ElytraSwap;
import xdvisuals.modules.utilities.TotemTracker;
import xdvisuals.modules.utilities.GpsCommand;
import xdvisuals.modules.utilities.HealingHelper;
import xdvisuals.modules.utilities.HwHelper;
import xdvisuals.modules.utilities.PvpSafe;
import xdvisuals.modules.utilities.SoundController;
import xdvisuals.modules.utilities.FastExp;
import xdvisuals.modules.utilities.AutoLeave;
import xdvisuals.modules.utilities.ItemSwap;
import xdvisuals.modules.utilities.TapeMouse;
import xdvisuals.modules.utilities.Zoom;
import xdvisuals.modules.utilities.StreamerMode;
import xdvisuals.modules.utilities.Sprint;
import xdvisuals.modules.utilities.InventoryMove;
import xdvisuals.modules.utilities.FakePlayer;
import xdvisuals.modules.utilities.FreeLook;
import xdvisuals.modules.utilities.AutoInvest;
import xdvisuals.modules.utilities.ShiftTab;
import xdvisuals.modules.utilities.ItemPickupLogger;
import xdvisuals.modules.utilities.FcHelper;
import xdvisuals.modules.utilities.DeathMarker;
import xdvisuals.modules.utilities.RwHelper;
import xdvisuals.modules.utilities.LockSlot;
import xdvisuals.modules.utilities.Predictions;
import xdvisuals.modules.utilities.AutoReconnect;
import xdvisuals.modules.utilities.AutoReissue;
import xdvisuals.modules.utilities.Cooldowns;
import xdvisuals.modules.utilities.ItemScroller;
import xdvisuals.modules.utilities.Optimizations;
import xdvisuals.modules.utilities.RwJoiner;
import xdvisuals.modules.utilities.AutoRespawn;
import xdvisuals.modules.utilities.AutoPotion;
import xdvisuals.modules.utilities.ItemHighlighter;
import xdvisuals.modules.utilities.AutoEat;
import xdvisuals.modules.utilities.FastSwap;
import xdvisuals.modules.utilities.FtHelper;
import xdvisuals.modules.visuals.WorldParticles;
import xdvisuals.modules.visuals.SelfNametag;
import xdvisuals.modules.visuals.SkyShader;
import xdvisuals.modules.visuals.CustomSwords;
import xdvisuals.modules.visuals.HitColor;
import xdvisuals.modules.visuals.NoFluid;
import xdvisuals.modules.visuals.HitGhost;
import xdvisuals.modules.visuals.Nimb;
import xdvisuals.modules.visuals.Trails;
import xdvisuals.modules.visuals.ShulkerPreview;
import xdvisuals.modules.visuals.FullBright;
import xdvisuals.modules.visuals.HitBubble;
import xdvisuals.modules.visuals.RenderTweaks;
import xdvisuals.modules.visuals.Wings;
import xdvisuals.modules.visuals.BlockOverlay;
import xdvisuals.modules.visuals.HitboxCustomizer;
import xdvisuals.modules.visuals.Ghost;
import xdvisuals.modules.visuals.AspectRatio;
import xdvisuals.modules.visuals.ChinaHat;
import xdvisuals.modules.visuals.Animations;
import xdvisuals.modules.visuals.HitSounds;
import xdvisuals.modules.visuals.TargetEsp;
import xdvisuals.modules.visuals.Particles;
import xdvisuals.modules.visuals.KillEffect;
import xdvisuals.modules.visuals.HandShader;
import xdvisuals.modules.visuals.TimeChanger;
import xdvisuals.modules.visuals.WorldCustomizer;
import xdvisuals.modules.visuals.Crosshair;
import xdvisuals.modules.visuals.SeeInvisible;
import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<XDvisualsModule> MODULES = new ArrayList<XDvisualsModule>();
    public static final FullBright FULL_BRIGHT = new FullBright();
    public static final SeeInvisible SEE_INVISIBLE = new SeeInvisible();
    public static final Trails TRAILS = new Trails();
    public static final Particles PARTICLES = new Particles();
    public static final WorldParticles WORLD_PARTICLES = new WorldParticles();
    public static final JumpCircles JUMP_CIRCLES = new JumpCircles();
    public static final AspectRatio ASPECT_RATIO = new AspectRatio();
    public static final RenderTweaks RENDER_TWEAKS = new RenderTweaks();
    public static final TargetEsp TARGET_ESP = new TargetEsp();
    public static final HitboxCustomizer HITBOX_CUSTOMIZER = new HitboxCustomizer();
    public static final WorldCustomizer WORLD_CUSTOMIZER = new WorldCustomizer();
    public static final Crosshair CROSSHAIR = new Crosshair();
    public static final HitColor HIT_COLOR = new HitColor();
    public static final NoFluid NO_FLUID = new NoFluid();
    public static final BlockOverlay BLOCK_OVERLAY = new BlockOverlay();
    public static final HitBubble HIT_BUBBLE = new HitBubble();
    public static final SelfNametag SELF_NAMETAG = new SelfNametag();
    public static final TimeChanger TIME_CHANGER = new TimeChanger();
    public static final HitSounds HIT_SOUNDS = new HitSounds();
    public static final ShulkerPreview SHULKER_PREVIEW = new ShulkerPreview();
    public static final Animations ANIMATIONS = new Animations();
    public static final Sprint SPRINT = new Sprint();
    public static final InventoryMove INVENTORY_MOVE = new InventoryMove();
    public static final ElytraSwap ELYTRA_SWAP = new ElytraSwap();
    public static final FtHelper FT_HELPER = new FtHelper();
    public static final HealingHelper HEALING_HELPER = new HealingHelper();
    public static final Predictions PREDICTIONS = new Predictions();
    public static final ItemSwap ITEM_SWAP = new ItemSwap();
    public static final FastSwap FAST_SWAP = new FastSwap();
    public static final PvpSafe PVP_SAFE = new PvpSafe();
    public static final Cooldowns COOLDOWNS = new Cooldowns();
    public static final AutoEat AUTO_EAT = new AutoEat();
    public static final AutoInvest AUTO_INVEST = new AutoInvest();
    public static final AutoPotion AUTO_POTION = new AutoPotion();
    public static final AutoRespawn AUTO_RESPAWN = new AutoRespawn();
    public static final AutoReconnect AUTO_RECONNECT = new AutoReconnect();
    public static final AutoLeave AUTO_LEAVE = new AutoLeave();
    public static final FcHelper FC_HELPER = new FcHelper();
    public static final StreamerMode STREAMER_MODE = new StreamerMode();
    public static final HwHelper HW_HELPER = new HwHelper();
    public static final AutoReissue AUTO_REISSUE = new AutoReissue();
    public static final TapeMouse TAPE_MOUSE = new TapeMouse();
    public static final FreeLook FREE_LOOK = new FreeLook();
    public static final ItemScroller ITEM_SCROLLER = new ItemScroller();
    public static final LockSlot LOCK_SLOT = new LockSlot();
    public static final Zoom ZOOM = new Zoom();
    public static final TotemTracker TOTEM_TRACKER = new TotemTracker();
    public static final ItemHighlighter ITEM_HIGHLIGHTER = new ItemHighlighter();
    public static final AutoDuel AUTO_DUEL = new AutoDuel();
    public static final RwHelper RW_HELPER = new RwHelper();
    public static final ShiftTab SHIFT_TAB = new ShiftTab();
    public static final SoundController SOUND_CONTROLLER = new SoundController();
    public static final RwJoiner RW_JOINER = new RwJoiner();
    public static final FastExp FAST_EXP = new FastExp();
    public static final ItemPickupLogger ITEM_PICKUP_LOGGER = new ItemPickupLogger();
    public static final Potions POTIONS_HUD = new Potions();
    public static final TargetHud TARGET_HUD = new TargetHud();
    public static final EffectNotify EFFECT_NOTIFY = new EffectNotify();
    public static final ClientColor CLIENT_COLOR = new ClientColor();
    public static final ArmorHud ARMOR_HUD = new ArmorHud();
    public static final Hotkeys HOTKEYS_HUD = new Hotkeys();
    public static final Watermark WATERMARK = new Watermark();
    public static final ChinaHat CHINA_HAT = new ChinaHat();
    public static final Nimb NIMB = new Nimb();
    public static final CooldownsHud COOLDOWNS_HUD = new CooldownsHud();
    public static final FakePlayer FAKE_PLAYER = new FakePlayer();
    public static final DeathMarker DEATH_MARKER = new DeathMarker();
    public static final GpsCommand GPS_COMMAND = new GpsCommand();
    public static final Optimizations OPTIMIZATIONS = new Optimizations();
    public static final Wings WINGS = new Wings();
    public static final Ghost GHOST = new Ghost();
    public static final HitGhost HIT_GHOST = new HitGhost();
    public static final SkyShader SKY_SHADER = new SkyShader();
    public static final HandShader HAND_SHADER = new HandShader();
    public static final KillEffect KILL_EFFECT = new KillEffect();
    public static final CustomSwords CUSTOM_SWORDS = new CustomSwords();

    public static XDvisualsModule findByName(String string) {
        for (XDvisualsModule jxs16t2 : MODULES) {
            if (!jxs16t2.name().equalsIgnoreCase(string)) continue;
            return jxs16t2;
        }
        return null;
    }

    public static List<XDvisualsModule> byCategory(ModuleCategory jtlzd02) {
        ArrayList<XDvisualsModule> arrayList = new ArrayList<XDvisualsModule>();
        for (XDvisualsModule jxs16t2 : MODULES) {
            if (jxs16t2.category() != jtlzd02) continue;
            arrayList.add(jxs16t2);
        }
        return arrayList;
    }

    private ModuleManager() {
    }

    public static <ConfigTextDialog extends XDvisualsModule> ConfigTextDialog get(Class<ConfigTextDialog> clazz) {
        for (XDvisualsModule jxs16t2 : MODULES) {
            if (!clazz.isInstance(jxs16t2)) continue;
            return (ConfigTextDialog)((XDvisualsModule)clazz.cast(jxs16t2));
        }
        return null;
    }

    private static void register(XDvisualsModule ... jxs16tArray) {
        for (XDvisualsModule jxs16t2 : jxs16tArray) {
            MODULES.add(jxs16t2);
            jxs16t2.collectSettings();
        }
    }

    public static void init() {
        MODULES.clear();
        ModuleManager.register(FULL_BRIGHT, SEE_INVISIBLE, TRAILS, PARTICLES, WORLD_PARTICLES, JUMP_CIRCLES, ASPECT_RATIO, RENDER_TWEAKS, TARGET_ESP, HITBOX_CUSTOMIZER, WORLD_CUSTOMIZER, CROSSHAIR, HIT_COLOR, NO_FLUID, BLOCK_OVERLAY, HIT_BUBBLE, SELF_NAMETAG, TIME_CHANGER, HIT_SOUNDS, SHULKER_PREVIEW, ANIMATIONS, SPRINT, ELYTRA_SWAP, FT_HELPER, HEALING_HELPER, PREDICTIONS, ITEM_SWAP, FAST_SWAP, PVP_SAFE, COOLDOWNS, AUTO_EAT, AUTO_INVEST, AUTO_POTION, AUTO_RESPAWN, AUTO_RECONNECT, AUTO_LEAVE, FC_HELPER, STREAMER_MODE, HW_HELPER, AUTO_REISSUE, TAPE_MOUSE, FREE_LOOK, ITEM_SCROLLER, LOCK_SLOT, ZOOM, TOTEM_TRACKER, ITEM_HIGHLIGHTER, AUTO_DUEL, RW_HELPER, SHIFT_TAB, SOUND_CONTROLLER, RW_JOINER, FAST_EXP, ITEM_PICKUP_LOGGER, POTIONS_HUD, TARGET_HUD, EFFECT_NOTIFY, CLIENT_COLOR, ARMOR_HUD, HOTKEYS_HUD, WATERMARK, CHINA_HAT, NIMB, COOLDOWNS_HUD, FAKE_PLAYER, DEATH_MARKER, GPS_COMMAND, OPTIMIZATIONS, WINGS, INVENTORY_MOVE, GHOST, HIT_GHOST, SKY_SHADER, HAND_SHADER, KILL_EFFECT, CUSTOM_SWORDS);
    }

    public static List<XDvisualsModule> all() {
        return MODULES;
    }
}

