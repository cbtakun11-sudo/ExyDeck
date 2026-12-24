package dev.peanuts.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.BatteryManager;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import dev.nxnative.android.R;
import dev.peanuts.users.UserFace;
import dev.peanuts.users.UserPictures;
import dev.peanuts.users.UsersPort;

/**
 * ExyDeck landscape console UI chrome (Light & Dark modes, 100% DMCA-safe original icons).
 * Mirrors the clean handheld-console layout for both Home and System Settings.
 */
public final class ExyDeckHome {
    private ExyDeckHome() {}

    /** Clean Home top bar: live clock + Wi-Fi + battery on left; round Profile avatar on top-right. */
    public static LinearLayout homeTopBar(Activity a, Runnable onProfile) {
        LinearLayout bar = PUi.row(a);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(PUi.dp(a, 42));
        bar.setPadding(PUi.dp(a, 32), PUi.dp(a, 6), PUi.dp(a, 32), PUi.dp(a, 2));

        bar.addView(statusIcons(a, false));
        bar.addView(new android.widget.Space(a), new LinearLayout.LayoutParams(0, 1, 1f));
        bar.addView(profileAvatar(a, onProfile));
        return bar;
    }

    /** Clean System Settings top bar: ExyDeck logo + "System Settings <" on left; clock + Wi-Fi + Exynos chip + battery on right. */
    public static LinearLayout settingsTopBar(Activity a, Runnable onBack) {
        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.VERTICAL);

        LinearLayout bar = PUi.row(a);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(PUi.dp(a, 54));
        bar.setPadding(PUi.dp(a, 24), PUi.dp(a, 6), PUi.dp(a, 28), PUi.dp(a, 6));

        LinearLayout backGroup = PUi.row(a);
        backGroup.setGravity(Gravity.CENTER_VERTICAL);
        backGroup.setClickable(true);
        backGroup.setFocusable(true);
        backGroup.setContentDescription("Back to Home");
        backGroup.setPadding(PUi.dp(a, 4), PUi.dp(a, 4), PUi.dp(a, 12), PUi.dp(a, 4));
        backGroup.setBackground(PUi.ripple(a, PUi.round(Color.TRANSPARENT, PUi.dp(a, 8), 0, 0)));
        backGroup.setOnClickListener(Haptics.on(Haptics.Word.CLICK, v -> { if (onBack != null) onBack.run(); }));

        // ExyDeck circular badge
        backGroup.addView(Themes.badge(a, 34));

        TextView title = PUi.text(a, "System Settings", 20, R.color.bn_text, 600);
        title.setSingleLine(true);
        LinearLayout.LayoutParams tlp = PUi.wrap();
        tlp.setMarginStart(PUi.dp(a, 12));
        backGroup.addView(title, tlp);

        TextView backArrow = PUi.text(a, "\u2039", 24, R.color.bn_text_2, 500);
        LinearLayout.LayoutParams alp = PUi.wrap();
        alp.setMarginStart(PUi.dp(a, 8));
        backGroup.addView(backArrow, alp);

        bar.addView(backGroup, PUi.wrap());
        bar.addView(new android.widget.Space(a), new LinearLayout.LayoutParams(0, 1, 1f));
        bar.addView(statusIcons(a, true));

        wrap.addView(bar, PUi.fill());
        View divider = new View(a);
        divider.setBackgroundColor(hairline(a));
        wrap.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, PUi.dp(a, 1))));
        return wrap;
    }

    /** Clock + Wi-Fi + optional Exynos chip + green battery icon cluster. */
    private static LinearLayout statusIcons(Activity a, boolean showChip) {
        LinearLayout row = PUi.row(a);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int ink = PUi.col(a, R.color.bn_text);

        String timeStr = new SimpleDateFormat("h:mm a", Locale.US).format(new Date());
        TextView clock = PUi.text(a, timeStr, 15, R.color.bn_text, 600);
        clock.setFontFeatureSettings("tnum");
        row.addView(clock);

        ImageView wifi = vectorIcon(a, "ex_wifi", 18, ink);
        if (wifi != null) {
            LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(PUi.dp(a, 19), PUi.dp(a, 19));
            wp.setMarginStart(PUi.dp(a, 12));
            row.addView(wifi, wp);
        }

        if (showChip) {
            ImageView chip = vectorIcon(a, "ex_chip_red", 18, 0);
            if (chip != null) {
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(PUi.dp(a, 19), PUi.dp(a, 19));
                cp.setMarginStart(PUi.dp(a, 10));
                row.addView(chip, cp);
            }
        }

        ImageView bat = vectorIcon(a, "ex_battery", 24, 0);
        if (bat != null) {
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(PUi.dp(a, 24), PUi.dp(a, 14));
            bp.setMarginStart(PUi.dp(a, 10));
            row.addView(bat, bp);
        }
        return row;
    }

    /** Always-visible circular Profile avatar in the top-right corner of Home. */
    private static View profileAvatar(Activity a, Runnable onProfile) {
        int outer = PUi.dp(a, 42);
        FrameLayout ring = new FrameLayout(a);
        ring.setLayoutParams(new LinearLayout.LayoutParams(outer, outer));
        boolean dark = Themes.isDark(a);
        ring.setBackground(PUi.round(dark ? 0xFF3E3E3E : 0xFFFFFFFF, PUi.dp(a, 999), dark ? 0xFF555555 : 0xFFD0D0D0, PUi.dp(a, 1)));
        ring.setElevation(PUi.dp(a, 2));
        int pad = PUi.dp(a, 2);
        ring.setPadding(pad, pad, pad, pad);
        ring.setClickable(true);
        ring.setFocusable(true);
        ring.setContentDescription("Profile");
        ring.setOnClickListener(Haptics.on(Haptics.Word.CLICK, v -> { if (onProfile != null) onProfile.run(); }));

        View face = null;
        try {
            List<UsersPort.User> users = UsersPort.list(a);
            UsersPort.User now = null;
            String uid = UsersPort.defaultUid(a);
            for (UsersPort.User u : users) if (u.uid.equals(uid)) { now = u; break; }
            if (now == null && !users.isEmpty()) now = users.get(0);
            if (now != null) {
                face = UserFace.box(a, now.name, UserPictures.of(a.getFilesDir(), now.uid, users.indexOf(now)), 38, 999, false);
            }
        } catch (RuntimeException ignored) {}

        if (face == null) {
            TextView tv = PUi.text(a, "P", 16, R.color.bn_on_banana, 700);
            tv.setGravity(Gravity.CENTER);
            tv.setBackground(PUi.round(PUi.col(a, R.color.bn_banana), PUi.dp(a, 999), 0, 0));
            face = tv;
        }
        face.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        ring.addView(face, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return ring;
    }

    /**
     * Exact 6-button circular console dock below the game carousel (NO text labels underneath):
     * 1. Exynos (red chip), 2. Library (amber folder), 3. Logs/Help (blue frame),
     * 4. Controllers (generic gamepad), 5. System Settings (gear), 6. Exit (power).
     */
    public static LinearLayout consoleDock(Activity a, Runnable openExynos, Runnable openLibrary, Runnable openLogs, Runnable openSettings) {
        LinearLayout dock = new LinearLayout(a);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER);
        dock.setClipChildren(false);
        dock.setClipToPadding(false);

        int sizeDp = 48;
        int gapDp = 16;
        int neutralInk = Themes.isDark(a) ? 0xFFE6E6E6 : 0xFF4A4A4A;

        addCircle(dock, a, sizeDp, 0, "ex_chip_red", 0, "Exynos Settings", openExynos);
        addCircle(dock, a, sizeDp, gapDp, "ex_folder_amber", 0, "Library & Folders", openLibrary);
        addCircle(dock, a, sizeDp, gapDp, "ex_gallery_blue", 0, "Readiness & Logs", openLogs);
        addCircle(dock, a, sizeDp, gapDp, "ex_gamepad", neutralInk, "Controllers",
                () -> dev.peanuts.controllers.ControllersActivity.open(a));
        addCircle(dock, a, sizeDp, gapDp, "ex_gear", neutralInk, "System Settings", openSettings);
        addCircle(dock, a, sizeDp, gapDp, "ex_power", neutralInk, "Exit ExyDeck", () -> a.finishAndRemoveTask());
        return dock;
    }

    private static void addCircle(LinearLayout dock, Activity a, int sizeDp, int marginStartDp, String drawableName, int tintColor, String desc, Runnable action) {
        int px = PUi.dp(a, sizeDp);
        boolean dark = Themes.isDark(a);
        ImageView btn = new ImageView(a);
        btn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int inset = PUi.dp(a, 12);
        btn.setPadding(inset, inset, inset, inset);
        btn.setBackground(PUi.ripple(a, PUi.round(dark ? 0xFF3A3A3A : 0xFFFFFFFF, PUi.dp(a, 999), dark ? 0xFF4E4E4E : 0xFFDCDCDC, Math.max(1, PUi.dp(a, 1)))));
        btn.setElevation(PUi.dp(a, 3));
        btn.setFocusable(true);
        btn.setClickable(true);
        btn.setContentDescription(desc);
        Drawable d = drawableByName(a, drawableName);
        if (d != null) {
            if (tintColor != 0) {
                d = d.mutate();
                d.setTint(tintColor);
            }
            btn.setImageDrawable(d);
        }
        btn.setOnClickListener(Haptics.on(Haptics.Word.CLICK, v -> { if (action != null) action.run(); }));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(px, px);
        if (marginStartDp > 0) lp.setMarginStart(PUi.dp(a, marginStartDp));
        dock.addView(btn, lp);
    }

    /** Clean full-width console footer bar with hairline top divider and right-aligned button hints (no left icon). */
    public static LinearLayout footerBar(Activity a, String leftKey, String leftWord, Runnable leftAction, String rightKey, String rightWord, Runnable rightAction) {
        LinearLayout wrap = new LinearLayout(a);
        wrap.setOrientation(LinearLayout.VERTICAL);

        View line = new View(a);
        line.setBackgroundColor(hairline(a));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, PUi.dp(a, 1)));
        llp.leftMargin = llp.rightMargin = PUi.dp(a, 24);
        wrap.addView(line, llp);

        LinearLayout bar = PUi.row(a);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(PUi.dp(a, 38));
        bar.setPadding(PUi.dp(a, 28), PUi.dp(a, 3), PUi.dp(a, 28), PUi.dp(a, 4));

        bar.addView(new android.widget.Space(a), new LinearLayout.LayoutParams(0, 1, 1f));

        if (leftKey != null && leftWord != null) {
            bar.addView(hintButton(a, leftKey, leftWord, leftAction));
        }
        if (rightKey != null && rightWord != null) {
            View rb = hintButton(a, rightKey, rightWord, rightAction);
            LinearLayout.LayoutParams rlp = PUi.wrap();
            rlp.setMarginStart(PUi.dp(a, 20));
            bar.addView(rb, rlp);
        }
        wrap.addView(bar, PUi.fill());
        return wrap;
    }

    /** Console footer key circle + label (e.g. "(Y) Game Page", "(A) Play", "(B) Back", "(A) Select"). */
    public static View hintButton(Context c, String key, String word, Runnable action) {
        LinearLayout h = PUi.row(c);
        h.setGravity(Gravity.CENTER_VERTICAL);
        h.setPadding(PUi.dp(c, 6), PUi.dp(c, 4), PUi.dp(c, 6), PUi.dp(c, 4));
        h.setBackground(PUi.ripple(c, PUi.round(Color.TRANSPARENT, PUi.dp(c, 8), 0, 0)));

        int circleSize = PUi.dp(c, 22);
        TextView badge = new TextView(c);
        badge.setText(key);
        badge.setTextSize(12);
        badge.setTypeface(PUi.face(800));
        badge.setGravity(Gravity.CENTER);
        badge.setIncludeFontPadding(false);
        badge.setTextColor(PUi.col(c, R.color.bn_bg));
        badge.setBackground(PUi.round(PUi.col(c, R.color.bn_text), PUi.dp(c, 999), 0, 0));
        h.addView(badge, new LinearLayout.LayoutParams(circleSize, circleSize));

        TextView label = PUi.text(c, word, 15, R.color.bn_text, 500);
        label.setSingleLine(true);
        LinearLayout.LayoutParams lp = PUi.wrap();
        lp.setMarginStart(PUi.dp(c, 8));
        h.addView(label, lp);

        if (action != null) {
            h.setClickable(true);
            h.setFocusable(false);
            h.setContentDescription(word);
            h.setOnClickListener(Haptics.on(Haptics.Word.CLICK, v -> action.run()));
        }
        return h;
    }

    /** Clean hairline divider color for Light & Dark modes. */
    public static int hairline(Context c) {
        return Themes.isDark(c) ? 0xFF4A4A4A : 0xFFBFBFBF;
    }

    /** Subtle row divider color for Settings rows. */
    public static int rowDivider(Context c) {
        return Themes.isDark(c) ? 0xFF3E3E3E : 0xFFD6D6D6;
    }

    public static Drawable drawableByName(Context c, String name) {
        int id = c.getResources().getIdentifier(name, "drawable", c.getPackageName());
        return id != 0 ? c.getDrawable(id) : null;
    }

    private static ImageView vectorIcon(Context c, String name, int dpSize, int tint) {
        Drawable d = drawableByName(c, name);
        if (d == null) return null;
        if (tint != 0) {
            d = d.mutate();
            d.setTint(tint);
        }
        ImageView iv = new ImageView(c);
        iv.setImageDrawable(d);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return iv;
    }

    /** Kept for compatibility with SettingsPage legacy callers. */
    public static View hintChip(Context c, String key, String word, Runnable action) {
        return hintButton(c, key, word, action);
    }

    public static Drawable footerLine(Context c) {
        GradientDrawable line = new GradientDrawable();
        line.setColor(hairline(c));
        LayerDrawable d = new LayerDrawable(new Drawable[] {line});
        d.setLayerGravity(0, Gravity.TOP | Gravity.FILL_HORIZONTAL);
        d.setLayerHeight(0, Math.max(1, PUi.dp(c, 1)));
        return d;
    }
}
