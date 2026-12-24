package dev.peanuts.ui;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Bundle;

import dev.peanuts.PeanutsPrefs;

/**
 * The app's themes (Settings › App › Look › Theme): the background, the colours and the components' look ({@link ThemeParts}). Games never change.
 *
 * Banana's 15 bn_* colours are, in the Peanuts overlay, colour lists that read the theme attributes of values/peanuts_themes.xml, so every view that
 * reads R.color.bn_* takes the theme from its context's Resources.Theme. {@link #start} puts the chosen PeanutsColors style on the application's theme
 * and on every activity's theme before its views are made ({@link ThemeStart}, a provider per process); the Peanuts presentations call {@link #apply}
 * themselves, since a Presentation's context starts from the display's, not the activity's. The resources are looked up by name, so a build without
 * the Peanuts overlay keeps Banana's colours and nothing here does anything.
 */
public final class Themes {
    private Themes() {}

    public static final String EXYDECK = "exydeck", EXYDECK_DARK = "exydeck_dark",
            CLASSIC = "classic", BLACK = "black", AURORA = "aurora", CONTOURS = "contours", HORIZON = "horizon", PAPER = "paper",
            MONO = "mono", FROST = "frost", IRIDESCENT = "iridescent", GLASS = "glass", GAMEART = "gameart", CUSTOM = "custom", WINTER = "winter";
    /** ExyDeck supports ONLY two clean console modes: Light and Dark. */
    public static final String[] ALL = {EXYDECK, EXYDECK_DARK};
    static final String[] LIMITED = {};

    static java.util.List<String> shown(Context c) {
        return java.util.Arrays.asList(ALL);
    }

    private static android.content.SharedPreferences unlocks(Context c) { return c.getSharedPreferences("peanuts_unlocks", Context.MODE_PRIVATE); }

    static boolean unlocked(Context c, String k) { return false; }

    static void unlock(Context c, String k) {}

    private static volatile String key;
    static volatile Context app;

    /** True when ExyDeck is currently in Dark mode. */
    public static boolean isDark(Context c) { return EXYDECK_DARK.equals(current(c)); }

    /** Switches between Light and Dark mode immediately and recreates the current Activity. */
    public static void setDark(Activity a, boolean dark) {
        choose(a, dark ? EXYDECK_DARK : EXYDECK);
        a.recreate();
    }

    /** The chosen mode key: EXYDECK (Light) or EXYDECK_DARK (Dark). */
    public static String current(Context c) {
        String k = key;
        if (k == null) {
            k = known(PeanutsPrefs.theme(c));
            key = k;
        }
        return k;
    }

    /** Chooses Light or Dark mode for this process and future launches. */
    public static void choose(Context c, String k) {
        k = known(k);
        ThemeParts.changed();
        PeanutsPrefs.theme(c, k);
        key = k;
        Motion.refreshSoon();
        Context app = c.getApplicationContext();
        apply(app, app.getTheme(), false);
        int built = id(app, "PeanutsParts.Built", "style");
        if (built != 0) app.getTheme().applyStyle(built, true);
    }

    /** Mode name on screen: Light or Dark. */
    public static String name(String k) {
        return EXYDECK_DARK.equals(known(k)) ? "Dark" : "Light";
    }

    /** Mode description. */
    public static String line(String k) {
        return EXYDECK_DARK.equals(known(k))
                ? "Dark console mode with bright cyan focus."
                : "Light console mode with electric cyan focus.";
    }

    static String known(String k) {
        return EXYDECK_DARK.equals(k) ? EXYDECK_DARK : EXYDECK;
    }

    public static boolean bends(String k) { return false; }

    /** True for Light mode so status bar icons stay dark and crisp. */
    public static boolean light(Context c, String k) { return !EXYDECK_DARK.equals(known(k)); }

    static String style(String k) {
        return EXYDECK_DARK.equals(known(k)) ? "ExyDeckDark" : "ExyDeck";
    }

    // ---- The app's mark ----

    /** The app's mark in the chosen theme (drawable pn_icon_<theme>, with its own disc and rim); Classic's is PUi.badge's peanut in the leaf circle */
    public static android.widget.ImageView badge(Context c, int sizeDp) {
        int id = markOf(c);
        if (id == 0) return PUi.badge(c, sizeDp);
        android.widget.ImageView v = new android.widget.ImageView(c);
        v.setImageDrawable(c.getDrawable(id));
        v.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        v.setLayoutParams(new android.widget.LinearLayout.LayoutParams(PUi.dp(c, sizeDp), PUi.dp(c, sizeDp)));
        v.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return v;
    }

    /** Home's header (Library.homeHeader): upstream's badge (an image on a leaf-green oval) shows the theme's mark instead */
    static void markIn(android.view.ViewGroup header) {
        int id = markOf(header.getContext());
        if (id == 0) return;
        for (int i = 0; i < header.getChildCount(); i++) {
            android.view.View v = header.getChildAt(i);
            if (v instanceof android.widget.ImageView && v.getBackground() instanceof android.graphics.drawable.GradientDrawable) {
                ((android.widget.ImageView) v).setImageDrawable(header.getContext().getDrawable(id));
                v.setBackground(null);
                return;
            }
        }
    }

    private static int markOf(Context c) {
        String k = current(c);
        return CLASSIC.equals(k) ? 0 : id(c, "pn_icon_" + k, "drawable");
    }

    // ---- Putting it on a theme ----

    /** A context's own theme (a Presentation's, before its views): the chosen theme's colours */
    public static void apply(Context c) { apply(c, c.getTheme(), false); }

    private static void apply(Context c, Resources.Theme t, boolean bars) {
        if (t == null) return;
        String k = current(c);
        if (!colours(c, t, k)) return;   // a build without the Peanuts overlay
        parts(c, t, k);
        if (bars && !CLASSIC.equals(k)) {
            int b = id(c, light(c, k) ? "PeanutsBars.Light" : "PeanutsBars.Dark", "style");
            if (b != 0) t.applyStyle(b, true);
        }
    }

    /**
     * A theme's colours put on t: its PeanutsColors style, or for Custom its ground and then its accent (two styles that set the 15 colours between them;
     * the accent in its version for the ground). False when the styles are not there (a build without the Peanuts overlay). The Theme page's previews use it
     */
    static boolean colours(Context c, Resources.Theme t, String k) {
        if (CUSTOM.equals(k)) {
            int ground = id(c, "PeanutsGround." + CustomTheme.style(CustomTheme.ground(c)), "style");
            int accent = id(c, "PeanutsAccent." + CustomTheme.style(CustomTheme.accent(c)) + (CustomTheme.light(c) ? "Light" : "Dark"), "style");
            if (ground == 0 || accent == 0) return false;
            t.applyStyle(ground, true);
            t.applyStyle(accent, true);
            return true;
        }
        int colors = id(c, "PeanutsColors." + style(k), "style");
        if (colors == 0) return false;
        t.applyStyle(colors, true);
        return true;
    }

    /** A theme's platform widget looks (switches, sliders, checks, fields, dialogs: ThemeParts.partsStyle) put on t after its colours; none for most themes */
    static void parts(Context c, Resources.Theme t, String k) {
        String name = ThemeParts.partsStyle(c, k);
        int id = name == null ? 0 : id(c, name, "style");
        if (id == 0) return;
        t.applyStyle(id, true);
        int still = PeanutsPrefs.motionReduced(c) ? id(c, "PeanutsParts.Still", "style") : 0;   // Motion: Reduced: pages and dialogs only fade
        if (still != 0) t.applyStyle(still, true);
    }

    private static volatile java.lang.ref.WeakReference<Activity> resumed = new java.lang.ref.WeakReference<>(null);

    /** The app's own screen in front in this process (an activity under Theme.Banana, not a game's), or null: Toasts shows its glass notes there */
    static Activity resumed() { return resumed.get(); }

    /** ThemeStart: the application's theme now, every activity's before its onCreate */
    static void start(Application app) {
        Themes.app = app;
        apply(app, app.getTheme(), false);
        int banana = id(app, "Theme.Banana", "style");
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityPreCreated(Activity a, Bundle saved) { apply(a, a.getTheme(), banana != 0 && themeOf(a) == banana); }
            @Override public void onActivityCreated(Activity a, Bundle saved) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityResumed(Activity a) { resumed = new java.lang.ref.WeakReference<>(banana != 0 && themeOf(a) == banana ? a : null); }
            @Override public void onActivityPaused(Activity a) { if (resumed.get() == a) resumed = new java.lang.ref.WeakReference<>(null); Toasts.paused(a); }
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle out) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    /** The style an activity names in the manifest: only Banana's own screens get the theme's status bar icons (a game keeps its own window) */
    private static int themeOf(Activity a) {
        try {
            ActivityInfo i = a.getPackageManager().getActivityInfo(a.getComponentName(), 0);
            return i.getThemeResource();
        } catch (PackageManager.NameNotFoundException | RuntimeException e) { return 0; }
    }

    static int id(Context c, String name, String type) {
        return c.getResources().getIdentifier(name, type, c.getPackageName());
    }
}
