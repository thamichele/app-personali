package it.michele.sveglia;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsetsController;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Kit "Arancio UI" (direttive UI, tema #fe4c10): tema chiaro e scuro, sei marche (arancio di base), font di sistema,
 * pulsanti raggio 10 alti almeno 48 col testo centrato, pannelli 14, schede 20, finestre 28, FAB 56 raggio 20,
 * app bar 56 e contenuto sempre a 16 dalla barra. I colori sono token: nessun colore scritto fuori da qui.
 */
final class Ui {
    static final int MODE_SYSTEM = 0, MODE_LIGHT = 1, MODE_DARK = 2;
    static final String[] MODE_NAMES = {"Sistema", "Chiaro", "Scuro"};

    // superfici e testo del tema attivo (§9)
    static int BG, SURFACE, SURFACE_2, LINE, LINE_STRONG, TEXT, TEXT_2, TEXT_3, OK, WARN, ERR, ON_ERR;
    // marca attiva (§1.1): 500, tinta tenue, testo su chiaro/scuro, pulsante pieno e testo sopra
    static int BRAND, BRAND_700, INK, INK_STRONG, SOLID, ON_SOLID, SOFT_BG, SOFT_LINE;
    static boolean dark;

    /** Marche ammesse: nome, poi 500, 50, 200, 700, ink chiaro, ink scuro, ink-strong chiaro, ink-strong scuro, solid, on-solid. */
    static final String[] THEME_NAMES = {"Arancio", "Viola", "Rosso", "Giallo", "Blu", "Verde"};
    private static final int[][] BRANDS = {
            {0xFFFE4C10, 0xFFFFF3EE, 0xFFFFC0A6, 0xFFB02D05, 0xFFD63A05, 0xFFFF7A4D, 0xFFB02D05, 0xFFFF7A4D, 0xFFD63A05, 0xFFFFFFFF},
            {0xFF6F00FF, 0xFFE8D6FF, 0xFFC08FFF, 0xFF4800A6, 0xFF6F00FF, 0xFFA35CFF, 0xFF4800A6, 0xFFC08FFF, 0xFF6F00FF, 0xFFFFFFFF},
            {0xFFF80000, 0xFFFFCFCF, 0xFFFF8888, 0xFF9F0000, 0xFFCA0000, 0xFFFF5555, 0xFF9F0000, 0xFFFF8888, 0xFFCA0000, 0xFFFFFFFF},
            {0xFFF5B800, 0xFFFFF2CC, 0xFFFFE185, 0xFF9C7500, 0xFF8A6700, 0xFFFFD452, 0xFF785A00, 0xFFFFD452, 0xFFF5B800, 0xFF1A1512},
            {0xFF3D8BFF, 0xFFF0F6FF, 0xFFCCE0FF, 0xFF005BE3, 0xFF005BE3, 0xFF99C2FF, 0xFF005BE3, 0xFFCCE0FF, 0xFF005BE3, 0xFFFFFFFF},
            {0xFF1FC46E, 0xFFC4F6DC, 0xFF86ECB7, 0xFF137743, 0xFF137743, 0xFF5AE59C, 0xFF137743, 0xFF86ECB7, 0xFF1FC46E, 0xFF1A1512},
    };

    private static final SparseArray<Typeface> FONTS = new SparseArray<>();

    private Ui() {}

    static int themeColor(int brand) { return BRANDS[brand][0]; }

    static String themeLabel(int brand) {
        return THEME_NAMES[brand] + " #" + String.format(Locale.ROOT, "%06x", BRANDS[brand][0] & 0xFFFFFF);
    }

    /** Scuro o chiaro secondo l'impostazione (Sistema = come il telefono). */
    static boolean isDark(Context c) {
        int m = new Store(c).mode();
        if (m != MODE_SYSTEM) return m == MODE_DARK;
        return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /** Firma di tema e marca: se cambia mentre l'attività è in pausa, va ricreata. */
    static String key(Context c) { return new Store(c).theme() + (isDark(c) ? "d" : "l"); }

    /** Carica tema e marca scelti e colora le barre di sistema. Da chiamare in ogni onCreate, prima di creare le viste. */
    static void apply(Activity a) {
        dark = isDark(a);
        a.setTheme(dark ? R.style.AppTheme : R.style.AppTheme_Light);
        if (dark) {
            BG = 0xFF12100F; SURFACE = 0xFF1A1614; SURFACE_2 = 0xFF221C19; LINE = 0xFF332B27; LINE_STRONG = 0xFF453A34;
            TEXT = 0xFFF6F1EE; TEXT_2 = 0xFFB9ACA4; TEXT_3 = 0xFF8A7D76;
            OK = 0xFF4EC98A; WARN = 0xFFE0A63A; ERR = 0xFFFF6B57; ON_ERR = 0xFF1A1512;
        } else {
            BG = 0xFFFDFBFA; SURFACE = 0xFFFFFFFF; SURFACE_2 = 0xFFF7F2EF; LINE = 0xFFE8DED8; LINE_STRONG = 0xFFD6C8C0;
            TEXT = 0xFF1A1512; TEXT_2 = 0xFF5C5049; TEXT_3 = 0xFF8B7D75;
            OK = 0xFF1F7A4D; WARN = 0xFFA86A00; ERR = 0xFFC02A1B; ON_ERR = 0xFFFFFFFF;
        }
        int[] b = BRANDS[new Store(a).theme()];
        BRAND = b[0];
        BRAND_700 = b[3];
        INK = dark ? b[5] : b[4];
        INK_STRONG = dark ? b[7] : b[6];
        SOLID = b[8];
        ON_SOLID = b[9];
        // tinta tenue: il 50 su chiaro, il 500 al 14% su scuro (§5, superfici tinte, mai il 500 pieno)
        SOFT_BG = dark ? alpha(BRAND, 0.14f) : b[1];
        SOFT_LINE = dark ? alpha(BRAND, 0.30f) : b[2];

        a.getWindow().setBackgroundDrawable(new ColorDrawable(BG));
        a.getWindow().setStatusBarColor(SURFACE);
        a.getWindow().setNavigationBarColor(BG);
        a.getWindow().getDecorView();
        WindowInsetsController ic = a.getWindow().getInsetsController();
        if (ic != null) {
            int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            ic.setSystemBarsAppearance(dark ? 0 : light, light);
        }
    }

    static int alpha(int color, float a) {
        return (color & 0x00FFFFFF) | (Math.round(a * 255) << 24);
    }

    static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    /** Font di sistema col peso richiesto (§12.8: nessun font scaricato, nessuna sostituzione). */
    static Typeface font(int weight) {
        Typeface t = FONTS.get(weight);
        if (t == null) {
            t = Typeface.create(Typeface.SANS_SERIF, weight, false);
            FONTS.put(weight, t);
        }
        return t;
    }

    static TextView text(Context c, String s, int sp, int color, boolean bold) {
        return text(c, s, sp, color, bold ? 600 : 400);
    }

    static TextView text(Context c, String s, int sp, int color, int weight) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(font(weight));
        return t;
    }

    /** Titolo di sezione: 12, maiuscolo, spaziato .06em, terziario (come l'intestazione delle tabelle). */
    static TextView section(Context c, String s) {
        TextView t = text(c, s.toUpperCase(Locale.ITALY), 12, TEXT_3, 600);
        t.setLetterSpacing(0.06f);
        return t;
    }

    static GradientDrawable rounded(int color, float radiusPx) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radiusPx);
        return g;
    }

    static GradientDrawable box(Context c, int fill, int stroke, int radiusDp) {
        GradientDrawable g = rounded(fill, dp(c, radiusDp));
        if (stroke != 0) g.setStroke(dp(c, 1), stroke);
        return g;
    }

    /** Sfondo con risposta immediata al tocco (§12.7). */
    static Drawable touch(Context c, Drawable bg, int radiusDp) {
        return new RippleDrawable(ColorStateList.valueOf(alpha(TEXT, 0.12f)), bg, rounded(0xFFFFFFFF, dp(c, radiusDp)));
    }

    /** Scheda del kit: superficie, bordo, raggio 20. */
    static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(box(c, SURFACE, LINE, 20));
        int p = dp(c, 16);
        l.setPadding(p, p, p, p);
        return l;
    }

    static final int PRIMARY = 0, SECONDARY = 1, GHOST = 2, DANGER_BTN = 3, SOFT = 4;

    /** Pulsante del kit (§12.2): testo centrato, alto almeno 48, raggio 10, padding 20. */
    static TextView button(Context c, String label, int kind) {
        int fg = kind == PRIMARY ? ON_SOLID : kind == DANGER_BTN ? ON_ERR : kind == GHOST ? INK
                : kind == SOFT ? INK_STRONG : TEXT;
        TextView b = text(c, label, 15, fg, 600);
        b.setGravity(Gravity.CENTER);
        b.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        b.setMinHeight(dp(c, 48));
        b.setMinimumHeight(dp(c, 48));
        b.setPadding(dp(c, 20), dp(c, 10), dp(c, 20), dp(c, 10));
        b.setMaxLines(2);
        b.setEllipsize(TextUtils.TruncateAt.END);
        Drawable bg = kind == PRIMARY ? box(c, SOLID, 0, 10)
                : kind == SECONDARY ? box(c, SURFACE, LINE_STRONG, 10)
                : kind == DANGER_BTN ? box(c, ERR, 0, 10)
                : kind == SOFT ? box(c, SOFT_BG, SOFT_LINE, 10)
                : new ColorDrawable(0);
        b.setBackground(touch(c, bg, 10));
        return b;
    }

    /** Pulsante con sola icona: area 48 anche se l'icona è 22. */
    static ImageView iconButton(Context c, int icon, String description) {
        ImageView i = new ImageView(c);
        i.setImageResource(icon);
        i.setImageTintList(ColorStateList.valueOf(TEXT_2));
        i.setScaleType(ImageView.ScaleType.CENTER);
        i.setContentDescription(description);
        i.setBackground(new RippleDrawable(ColorStateList.valueOf(alpha(TEXT, 0.12f)), null,
                rounded(0xFFFFFFFF, dp(c, 999))));
        return i;
    }

    /** FAB (§12.5): 56×56, raggio 20, sfumatura 500→700 e ombra del colore di marca. */
    static ImageView fab(Context c, int icon, String description) {
        ImageView i = new ImageView(c);
        i.setImageResource(icon);
        i.setImageTintList(ColorStateList.valueOf(ON_SOLID));
        i.setScaleType(ImageView.ScaleType.CENTER);
        i.setContentDescription(description);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{BRAND, BRAND_700});
        g.setCornerRadius(dp(c, 20));
        i.setBackground(touch(c, g, 20));
        i.setElevation(dp(c, 8));
        i.setOutlineSpotShadowColor(BRAND);
        i.setOutlineAmbientShadowColor(BRAND);
        return i;
    }

    static ImageView icon(Context c, int icon, int color) {
        ImageView i = new ImageView(c);
        i.setImageResource(icon);
        i.setImageTintList(ColorStateList.valueOf(color));
        return i;
    }

    /** Icona piccola prima del testo. */
    static void leading(TextView t, int icon, int color, int sizeDp) {
        Drawable d = t.getContext().getDrawable(icon).mutate();
        d.setTint(color);
        d.setBounds(0, 0, dp(t.getContext(), sizeDp), dp(t.getContext(), sizeDp));
        t.setCompoundDrawablesRelative(d, null, null, null);
        t.setCompoundDrawablePadding(dp(t.getContext(), 8));
        t.setGravity(Gravity.CENTER_VERTICAL);
    }

    /** Bordo dei campi: 1dp, raggio 10; col fuoco bordo di marca e anello al 18% (§7). */
    private static Drawable fieldBg(Context c) {
        int ring = dp(c, 3);
        GradientDrawable halo = rounded(alpha(BRAND, 0.18f), dp(c, 13));
        GradientDrawable focused = box(c, SURFACE, BRAND, 10);
        LayerDrawable on = new LayerDrawable(new Drawable[]{halo, focused});
        on.setLayerInset(1, ring, ring, ring, ring);
        InsetDrawable off = new InsetDrawable(box(c, SURFACE, LINE_STRONG, 10), ring);
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_focused}, on);
        s.addState(new int[]{}, off);
        return s;
    }

    /** Campo di testo del kit: 16sp (§12.1), alto almeno 48. */
    static EditText field(Context c, String hint) {
        EditText e = new EditText(c);
        e.setSingleLine();
        e.setHint(hint);
        e.setTextSize(16);
        e.setTypeface(font(400));
        e.setTextColor(TEXT);
        e.setHintTextColor(TEXT_3);
        e.setMinHeight(dp(c, 54));
        e.setPadding(dp(c, 17), 0, dp(c, 17), 0);
        e.setBackground(fieldBg(c));
        GradientDrawable cursor = rounded(INK, 0);
        cursor.setSize(dp(c, 2), 0);
        e.setTextCursorDrawable(cursor);
        e.setHighlightColor(alpha(BRAND, 0.25f));
        return e;
    }

    /** Posizione di un campo: i 3 di margine per l'anello del fuoco escono dal bordo, così il campo resta allineato. */
    static LinearLayout.LayoutParams fieldParams(Context c, int topMarginDp) {
        LinearLayout.LayoutParams lp = matchWrap(c, topMarginDp - 3);
        lp.leftMargin = lp.rightMargin = -dp(c, 3);
        lp.bottomMargin = -dp(c, 3);
        return lp;
    }

    /** Riga che apre una scelta: come un campo, col valore e la freccia. */
    static TextView select(Context c, String value) {
        TextView t = text(c, value, 16, TEXT, 400);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setMinHeight(dp(c, 48));
        t.setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10));
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setMaxLines(2);
        t.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.ic_chevron, 0);
        t.setCompoundDrawableTintList(ColorStateList.valueOf(TEXT_3));
        t.setCompoundDrawablePadding(dp(c, 8));
        t.setBackground(touch(c, box(c, SURFACE, LINE_STRONG, 10), 10));
        return t;
    }

    /** Avviso del kit (alert--warn): superficie, bordo, filetto sinistro di 3 nel colore di avviso, icona e testo. */
    static LinearLayout warning(Context c, String title, String body) {
        LinearLayout w = new LinearLayout(c);
        LayerDrawable bg = new LayerDrawable(new Drawable[]{rounded(WARN, dp(c, 14)), box(c, SURFACE, LINE, 14)});
        bg.setLayerInset(1, dp(c, 3), 0, 0, 0);
        w.setBackground(touch(c, bg, 14));
        w.setPadding(dp(c, 16), dp(c, 14), dp(c, 16), dp(c, 14));
        ImageView i = icon(c, R.drawable.ic_alert, WARN);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(c, 20), dp(c, 20));
        ilp.rightMargin = dp(c, 12);
        ilp.topMargin = dp(c, 1);
        w.addView(i, ilp);
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(text(c, title, 14, TEXT, 600));
        if (body != null) col.addView(text(c, body, 14, TEXT_2, 400));
        w.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return w;
    }

    /** Badge a pillola: 12, peso 600, bordo; ok = verde, altrimenti di marca. */
    static TextView badge(Context c, String s, boolean ok) {
        int fg = ok ? OK : INK_STRONG;
        TextView t = text(c, s, 12, fg, 600);
        t.setGravity(Gravity.CENTER);
        t.setBackground(ok ? box(c, alpha(OK, 0.10f), alpha(OK, 0.25f), 999) : box(c, SOFT_BG, SOFT_LINE, 999));
        t.setPadding(dp(c, 10), dp(c, 3), dp(c, 10), dp(c, 3));
        return t;
    }

    /** App bar (§12.5): alta 56, superficie, titolo 20 peso 650 su una riga, azioni a destra con area 48. */
    static LinearLayout appBar(final Activity a, String title, boolean back) {
        LinearLayout bar = new LinearLayout(a);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(dp(a, 56));
        bar.setBackgroundColor(SURFACE);
        bar.setPadding(dp(a, back ? 4 : 16), 0, dp(a, 4), 0);
        if (back) {
            ImageView b = iconButton(a, R.drawable.ic_back, "Indietro");
            b.setImageTintList(ColorStateList.valueOf(TEXT));
            b.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { a.onBackPressed(); }});
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(a, 48), dp(a, 48));
            lp.rightMargin = dp(a, 4);
            bar.addView(b, lp);
        }
        TextView t = text(a, title, 20, TEXT, 650);
        t.setSingleLine();
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setLetterSpacing(-0.01f);
        bar.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return bar;
    }

    /** Azione a destra nell'app bar. */
    static ImageView barAction(LinearLayout bar, int icon, String description, View.OnClickListener l) {
        ImageView i = iconButton(bar.getContext(), icon, description);
        i.setOnClickListener(l);
        bar.addView(i, new LinearLayout.LayoutParams(dp(bar.getContext(), 48), dp(bar.getContext(), 48)));
        return i;
    }

    /** Schermata: app bar con filetto sotto, poi il contenuto che occupa il resto. Restituita come FrameLayout per il FAB. */
    static FrameLayout screen(Activity a, LinearLayout bar, View content) {
        FrameLayout frame = new FrameLayout(a);
        frame.setFitsSystemWindows(true);
        frame.setBackgroundColor(BG);
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        View line = new View(a);
        line.setBackgroundColor(LINE);
        col.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, 1)));
        col.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        frame.addView(col);
        return frame;
    }

    /**
     * Contenuto che scorre (§4.1): 16 dalla barra e dai lati, messi come padding del contenitore che scorre
     * con clipToPadding false. extraBottomDp lascia libero lo spazio del FAB.
     */
    static ScrollView scroller(Context c, LinearLayout body, int extraBottomDp) {
        ScrollView s = new ScrollView(c);
        s.setClipToPadding(false);
        int p = dp(c, 16);
        s.setPadding(p, p, p, p + dp(c, extraBottomDp));
        body.setOrientation(LinearLayout.VERTICAL);
        s.addView(body, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return s;
    }

    /** Interruttore del kit: binario 44×26 a pillola, pallino bianco 20; acceso nel colore ink della marca. */
    static void tint(Switch s) {
        Context c = s.getContext();
        int[][] states = {{android.R.attr.state_checked}, {}};
        GradientDrawable track = new GradientDrawable();
        track.setCornerRadius(dp(c, 999));
        track.setColor(new ColorStateList(states, new int[]{INK, LINE_STRONG}));
        track.setSize(dp(c, 44), dp(c, 26));
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(0xFFFFFFFF);
        dot.setSize(dp(c, 20), dp(c, 20));
        s.setTrackDrawable(track);
        s.setThumbDrawable(new InsetDrawable(dot, dp(c, 1), dp(c, 3), dp(c, 1), dp(c, 3)));
        s.setSwitchMinWidth(dp(c, 44));
        s.setShowText(false);
        s.setMinHeight(dp(c, 48));
    }

    static void tint(SeekBar s) {
        s.setProgressTintList(ColorStateList.valueOf(INK));
        s.setProgressBackgroundTintList(ColorStateList.valueOf(LINE_STRONG));
        s.setThumbTintList(ColorStateList.valueOf(INK));
    }

    /** Controllo segmentato (§12.2): fondo superficie 2, voce scelta su superficie col testo di marca. */
    static LinearLayout segmented(Context c, String[] labels, int selected, final Picker p) {
        LinearLayout row = new LinearLayout(c);
        row.setBackground(box(c, SURFACE_2, 0, 10));
        int pad = dp(c, 3);
        row.setPadding(pad, pad, pad, pad);
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            boolean on = i == selected;
            TextView t = text(c, labels[i], 14, on ? INK : TEXT_2, 600);
            t.setGravity(Gravity.CENTER);
            t.setMinHeight(dp(c, 42));
            t.setSingleLine();
            t.setEllipsize(TextUtils.TruncateAt.END);
            t.setBackground(touch(c, on ? box(c, SURFACE, LINE, 8) : new ColorDrawable(0), 8));
            if (on) t.setElevation(dp(c, 1));
            t.setSelected(on);
            t.setContentDescription(labels[i] + (on ? ", scelto" : ""));
            t.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { p.pick(index); }});
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            if (i > 0) lp.leftMargin = dp(c, 2);
            row.addView(t, lp);
        }
        return row;
    }

    interface Picker {
        void pick(int index);
    }

    /** Finestra di dialogo del kit: superficie, raggio 28, titolo 18 peso 650, contenuto sotto. */
    static Dialog dialog(Context c, String title, View body) {
        Dialog d = new Dialog(c);
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(box(c, SURFACE, LINE, 28));
        int p = dp(c, 24);
        box.setPadding(p, p, p, p);
        box.addView(text(c, title, 18, TEXT, 650));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, 12);
        box.addView(body, lp);
        d.setContentView(box);
        d.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        d.getWindow().setLayout(Math.min(dp(c, 420), c.getResources().getDisplayMetrics().widthPixels - dp(c, 32)),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        return d;
    }

    /** Conferma per azioni distruttive: Annulla (ghost) e il pulsante rosso, allineati a destra. */
    static void confirm(Context c, String title, String message, String action, final Runnable onConfirm) {
        LinearLayout body = new LinearLayout(c);
        body.setOrientation(LinearLayout.VERTICAL);
        body.addView(text(c, message, 14, TEXT_2, 400));
        LinearLayout buttons = new LinearLayout(c);
        buttons.setGravity(Gravity.END);
        TextView cancel = button(c, "Annulla", GHOST);
        TextView ok = button(c, action, DANGER_BTN);
        buttons.addView(cancel);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(c, 8);
        buttons.addView(ok, lp);
        body.addView(buttons, matchWrap(c, 24));
        final Dialog d = dialog(c, title, body);
        cancel.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { d.dismiss(); }});
        ok.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            d.dismiss();
            onConfirm.run();
        }});
        d.show();
    }

    static LinearLayout.LayoutParams weight(Context c, int marginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lp.setMargins(dp(c, marginDp), 0, dp(c, marginDp), 0);
        return lp;
    }

    static LinearLayout.LayoutParams matchWrap(Context c, int topMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, topMarginDp);
        return lp;
    }

    /** "sab, 31 ott" */
    static String date(long millis) {
        return new SimpleDateFormat("EEE, d MMM", Locale.ITALY).format(new Date(millis));
    }

    static String time(long millis) {
        return new SimpleDateFormat("HH:mm", Locale.ITALY).format(new Date(millis));
    }

    /** "Sveglia tra 7 ore e 15 minuti" */
    static String until(long millis) {
        long min = Math.max(1, (millis - System.currentTimeMillis() + 59_999) / 60_000);
        long d = min / 1440, h = min % 1440 / 60, m = min % 60;
        StringBuilder sb = new StringBuilder();
        if (d > 0) sb.append(d).append(d == 1 ? " giorno" : " giorni");
        if (h > 0) sb.append(sb.length() > 0 ? (m > 0 ? ", " : " e ") : "").append(h).append(h == 1 ? " ora" : " ore");
        if (m > 0) sb.append(sb.length() > 0 ? " e " : "").append(m).append(m == 1 ? " minuto" : " minuti");
        return "Sveglia tra " + sb;
    }
}
