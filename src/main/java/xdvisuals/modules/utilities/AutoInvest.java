package xdvisuals.modules.utilities;

import xdvisuals.events.ClientTickEvent;
import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.TextTokenType;
import xdvisuals.settings.ValidatedTextSetting;
import java.util.regex.Pattern;
import meteordevelopment.orbit.EventHandler;

@ModuleInfo(a="Auto Invest", b="Automatically invests clan money above the configured limit.", c=ModuleCategory.UTILITIES)
public class AutoInvest
extends XDvisualsModule {
    private final ValidatedTextSetting limit = new ValidatedTextSetting("Limit", "Minimum balance before investing.", TextTokenType.PRICE, "1000000", "$");
    private final Pattern numberPattern = Pattern.compile("\\d+");
    private long lastInvestTime = -1L;

    private long n() {
        try {
            return Long.parseLong(((String)this.limit.k()).replace("$", "").replace(" ", ""));
        }
        catch (NumberFormatException numberFormatException) {
            return 0L;
        }
    }

    @Override
    public void f() {
        super.f();
        this.lastInvestTime = -1L;
    }

    @EventHandler
    private void a(ClientTickEvent q8krcw2) {
    }

    private long o() {
        return this.lastInvestTime;
    }
}

