package dev.peanuts.ui;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

import dev.nxnative.android.BuildConfig;
import dev.nxnative.android.R;
import dev.peanuts.PeanutsPrefs;

/**
 * ExyDeck: Exynos / Xclipse per-game verified presets, performance profile defaults,
 * and the hardware / storage status card for Settings › Exynos.
 *
 * All env lines emitted by {@link #apply} run inside GameActivity.settingsEnv() BEFORE
 * AdvancedSettings, env.txt and per-game Extra environment, so any explicit user setting
 * always overrides these smart defaults.
 */
public final class ExyDeckPresets {
    private static final String TAG = "ExyDeck";

    public static final String MODE_BALANCED = "balanced";
    public static final String MODE_PERFORMANCE = "performance";
    public static final String MODE_BATTERY = "battery";

    private ExyDeckPresets() {}

    /** Human-readable label for a performance mode key. */
    public static String modeLabel(String mode) {
        if (MODE_PERFORMANCE.equals(mode)) return "Performance";
        if (MODE_BATTERY.equals(mode)) return "Power Saver";
        return "Balanced";
    }

    /** Short description of what the chosen performance mode does on Exynos / Xclipse. */
    public static String modeDetail(String mode) {
        if (MODE_PERFORMANCE.equals(mode)) return "Performance — safe Xclipse chunking (350) for steady frame pacing";
        if (MODE_BATTERY.equals(mode)) return "Power Saver — 0.75x render scale to reduce heat and battery drain";
        return "Balanced — per-game verified Xclipse defaults";
    }

    /** Cycles Balanced -> Performance -> Power Saver -> Balanced. */
    public static String nextMode(String mode) {
        if (MODE_BALANCED.equals(mode)) return MODE_PERFORMANCE;
        if (MODE_PERFORMANCE.equals(mode)) return MODE_BATTERY;
        return MODE_BALANCED;
    }

    /** Short description of the verified preset for a known title ID, or null if none is needed. */
    public static String presetSummary(String titleId) {
        if (titleId == null) return null;
        switch (titleId.toUpperCase(Locale.ROOT)) {
            case "01007EF00011E000":
                return "RADV_XCLIPSE_DCC=0 (+ auto BC4/BC3 fix)";
            case "0100B8E016F76000":
                return "RADV_XCLIPSE_DCC=0, DM_VK_CHUNK=350, DM_VK_CHUNK_PASS=350";
            case "0100ED400EEC2000":
                return "Skip blur FS, lock preempt, DM_VK_UB_DEFER=1";
            default:
                return null;
        }
    }

    /**
     * Appends ExyDeck's Exynos/Xclipse presets into {@code env} before user overrides.
     * Safe on non-Exynos devices too: only applies when enabled in Settings › Exynos.
     */
    public static void apply(Context c, String titleId, List<String> env) {
        if (c == null || env == null) return;
        String id = titleId == null ? "" : titleId.toUpperCase(Locale.ROOT);
        String mode = PeanutsPrefs.exynosPerfMode(c);

        // 1. Global performance profile defaults (user Extra environment can override later)
        if (MODE_BATTERY.equals(mode)) {
            if (!hasKey(env, "DM_RES_SCALE")) env.add("DM_RES_SCALE=0.75");
        } else if (MODE_PERFORMANCE.equals(mode)) {
            if (!hasKey(env, "DM_VK_CHUNK")) env.add("DM_VK_CHUNK=350");
            if (!hasKey(env, "DM_VK_CHUNK_PASS")) env.add("DM_VK_CHUNK_PASS=350");
        }

        // 2. Per-game verified Exynos/Xclipse presets (tested on Samsung Galaxy A56 / Xclipse 540)
        if (!PeanutsPrefs.exynosAutoPresets(c)) return;
        switch (id) {
            case "01007EF00011E000": // The Legend of Zelda: Breath of the Wild
                env.add("RADV_XCLIPSE_DCC=0");
                Log.i(TAG, "[exydeck] preset applied for " + id + ": RADV_XCLIPSE_DCC=0");
                break;
            case "0100B8E016F76000": // NieR:Automata The End of YoRHa Edition
                env.add("RADV_XCLIPSE_DCC=0");
                env.add("DM_VK_CHUNK=350");
                env.add("DM_VK_CHUNK_PASS=350");
                Log.i(TAG, "[exydeck] preset applied for " + id + ": RADV_XCLIPSE_DCC=0 DM_VK_CHUNK=350 DM_VK_CHUNK_PASS=350");
                break;
            case "0100ED400EEC2000": // Story of Seasons: Friends of Mineral Town
                env.add("DM_VK_SKIP_FS=6a1f2db9da6d9860");
                env.add("DM_CORE_PREEMPT=lock");
                env.add("DM_CORE_LOCK_SECS=0");
                env.add("DM_VK_UB_DEFER=1");
                Log.i(TAG, "[exydeck] preset applied for " + id + ": SoS:FoMT Xclipse sharp + 60fps preset");
                break;
            default:
                break;
        }
    }

    private static boolean hasKey(List<String> env, String key) {
        String prefix = key + "=";
        for (String line : env) if (line != null && line.startsWith(prefix)) return true;
        return false;
    }

    /** Short SoC string for display in the Console header and Exynos System card. */
    public static String socLabel() {
        String soc = Build.VERSION.SDK_INT >= 31 ? Build.SOC_MODEL : "";
        if (soc != null && !soc.isEmpty() && !soc.equalsIgnoreCase("unknown")) return soc;
        String hw = Build.HARDWARE;
        return (hw != null && !hw.isEmpty()) ? hw : "Exynos / Xclipse";
    }

    /** Builds flat console-style ExyDeck System & Storage rows shown in Settings › Exynos (matches console Settings layout). */
    public static View systemCard(Activity a) {
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);

        addDivider(a, box);
        addInfoRow(a, box, "System Version", "ExyDeck " + BuildConfig.VERSION_NAME + " (Exynos / Xclipse)");
        addDivider(a, box);
        addInfoRow(a, box, "Device & Chipset", Build.MANUFACTURER + " " + Build.MODEL + " · " + socLabel());
        addDivider(a, box);

        // Instant Light / Dark Mode switch (only 2 modes, zero Peanuts themes)
        LinearLayout modeRow = PUi.row(a);
        modeRow.setGravity(Gravity.CENTER_VERTICAL);
        modeRow.setPadding(PUi.dp(a, 6), PUi.dp(a, 8), PUi.dp(a, 6), PUi.dp(a, 8));
        modeRow.addView(PUi.text(a, "Dark Mode", 15, R.color.bn_text, 500), PUi.weight());
        TextView modeState = PUi.text(a, Themes.isDark(a) ? "Dark" : "Light", 14, R.color.bn_text_2, 500);
        LinearLayout.LayoutParams msp = PUi.wrap();
        msp.setMarginEnd(PUi.dp(a, 10));
        modeRow.addView(modeState, msp);
        android.widget.Switch modeSw = new android.widget.Switch(a);
        modeSw.setChecked(Themes.isDark(a));
        modeSw.setOnCheckedChangeListener((b, on) -> { Feel.toggled(b, on); Themes.setDark(a, on); });
        modeRow.setClickable(true);
        modeRow.setFocusable(true);
        modeRow.setOnClickListener(v -> modeSw.toggle());
        modeRow.addView(modeSw, PUi.wrap());
        box.addView(modeRow, PUi.fill());
        addDivider(a, box);

        // Storage row with flat bar + "System Memory   XX.X GB / XXX GB used" (matches Screenshot 2)
        long total = 0, avail = 0;
        try {
            StatFs sf = new StatFs(Environment.getDataDirectory().getPath());
            total = sf.getTotalBytes();
            avail = sf.getAvailableBytes();
        } catch (RuntimeException ignored) {}
        long used = Math.max(0, total - avail);
        int pct = total > 0 ? (int) Math.min(100, Math.round(used * 100.0 / total)) : 0;

        LinearLayout stRow = PUi.row(a);
        stRow.setGravity(Gravity.CENTER_VERTICAL);
        stRow.setPadding(PUi.dp(a, 6), PUi.dp(a, 12), PUi.dp(a, 6), PUi.dp(a, 12));
        stRow.addView(PUi.text(a, "Storage", 15, R.color.bn_text, 500), PUi.weight());

        LinearLayout right = new LinearLayout(a);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.END);
        ProgressBar bar = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgress(pct);
        bar.setProgressTintList(ColorStateList.valueOf(PUi.col(a, R.color.bn_text)));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(PUi.col(a, R.color.bn_card_stroke)));
        right.addView(bar, new LinearLayout.LayoutParams(PUi.dp(a, 220), PUi.dp(a, 8)));

        String gbText = total > 0
                ? String.format(Locale.US, "System Memory   %.1f GB / %.0f GB used", used / 1e9, total / 1e9)
                : "System Memory";
        TextView mem = PUi.text(a, gbText, 12, R.color.bn_text_2, 500);
        LinearLayout.LayoutParams mlp = PUi.wrap();
        mlp.topMargin = PUi.dp(a, 3);
        right.addView(mem, mlp);

        stRow.addView(right, PUi.wrap());
        box.addView(stRow, PUi.fill());
        addDivider(a, box);
        return box;
    }

    private static void addInfoRow(Activity a, LinearLayout into, String label, String val) {
        LinearLayout r = PUi.row(a);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(PUi.dp(a, 6), PUi.dp(a, 12), PUi.dp(a, 6), PUi.dp(a, 12));
        r.addView(PUi.text(a, label, 15, R.color.bn_text, 500), PUi.weight());
        r.addView(PUi.text(a, val, 14, R.color.bn_text_2, 500), PUi.wrap());
        into.addView(r, PUi.fill());
    }

    private static void addDivider(Activity a, LinearLayout into) {
        View d = new View(a);
        d.setBackgroundColor(ExyDeckHome.rowDivider(a));
        into.addView(d, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, PUi.dp(a, 1))));
    }
}
