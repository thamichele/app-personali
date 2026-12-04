package it.michele.sveglia;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** Impostazioni in una pagina nello stile del resto dell'app. Ogni modifica è salvata subito. */
public class SettingsActivity extends Activity {
    private Store store;
    private LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new Store(this);
        Ui.apply(this);
        root = new LinearLayout(this);
        setContentView(Ui.screen(this, Ui.appBar(this, "Impostazioni", true), Ui.scroller(this, root, 16)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        build(); // l'accesso alle notifiche può essere cambiato nelle impostazioni di sistema
    }

    private void build() {
        root.removeAllViews();
        root.addView(Ui.section(this, "Sveglia"));
        LinearLayout ring = Ui.card(this);
        ring.addView(snoozeRow());
        ring.addView(divider(), dividerParams());
        ring.addView(slider("Volume app musicale", 100, 1, store.musicVolume(), new Format() {
            @Override public String value(int v) { return v == 0 ? "attuale" : v + "%"; }
            @Override public void save(int v) { store.setMusicVolume(v); }
        }));
        ring.addView(hint("0 = lascia il volume che c'è."), Ui.matchWrap(this, 4));
        ring.addView(divider(), dividerParams());
        ring.addView(slider("Dissolvenza in ingresso", Store.MAX_FADE / 5, 5, store.fadeSeconds(), new Format() {
            @Override public String value(int v) { return v == 0 ? "no" : v + " s"; }
            @Override public void save(int v) { store.setFadeSeconds(v); }
        }));
        ring.addView(hint("Musica e suoneria partono piano e salgono fino al volume scelto."), Ui.matchWrap(this, 4));
        root.addView(ring, Ui.matchWrap(this, 8));

        root.addView(Ui.section(this, "Aspetto"), Ui.matchWrap(this, 24));
        root.addView(lookCard(), Ui.matchWrap(this, 8));

        root.addView(Ui.section(this, "App musicali"), Ui.matchWrap(this, 24));
        root.addView(accessCard(), Ui.matchWrap(this, 8));

        root.addView(Ui.section(this, "Registro"), Ui.matchWrap(this, 24));
        root.addView(logCard(), Ui.matchWrap(this, 8));

        String version = "";
        try {
            version = " " + getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) {
        }
        TextView v = Ui.text(this, "Sveglia" + version, 12, Ui.TEXT_3, false);
        v.setGravity(Gravity.CENTER);
        root.addView(v, Ui.matchWrap(this, 24));
    }

    private TextView hint(String s) {
        return Ui.text(this, s, 14, Ui.TEXT_3, false);
    }

    /** Posticipa: − 10 min + */
    private View snoozeRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(Ui.text(this, "Posticipa di", 16, Ui.TEXT, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        final TextView value = Ui.text(this, store.snoozeMinutes() + " min", 16, Ui.INK, true);
        value.setFontFeatureSettings("tnum");
        value.setGravity(Gravity.CENTER);
        View minus = stepper(R.drawable.ic_minus, "Meno minuti", -1, value);
        View plus = stepper(R.drawable.ic_add, "Più minuti", 1, value);
        row.addView(minus, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        row.addView(value, new LinearLayout.LayoutParams(Ui.dp(this, 76), ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(plus, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        return row;
    }

    private View stepper(int icon, String description, final int delta, final TextView value) {
        ImageView b = Ui.iconButton(this, icon, description);
        b.setImageTintList(android.content.res.ColorStateList.valueOf(Ui.TEXT));
        b.setBackground(Ui.touch(this, Ui.box(this, Ui.SURFACE, Ui.LINE_STRONG, 10), 10));
        b.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            int m = Math.max(1, Math.min(store.snoozeMinutes() + delta, 30));
            store.setSnoozeMinutes(m);
            value.setText(m + " min");
        }});
        return b;
    }

    private interface Format {
        String value(int v);
        void save(int v);
    }

    /** Etichetta con valore a destra e cursore sotto; salva quando si stacca il dito. */
    private View slider(String label, int steps, final int unit, int current, final Format f) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = new LinearLayout(this);
        row.addView(Ui.text(this, label, 16, Ui.TEXT, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        final TextView value = Ui.text(this, f.value(current), 16, Ui.INK, true);
        value.setFontFeatureSettings("tnum");
        row.addView(value);
        box.addView(row);
        SeekBar s = new SeekBar(this);
        s.setMax(steps);
        s.setProgress(current / unit);
        s.setContentDescription(label);
        Ui.tint(s);
        s.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 4));
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar b, int p, boolean user) { value.setText(f.value(p * unit)); }
            @Override public void onStartTrackingTouch(SeekBar b) {}
            @Override public void onStopTrackingTouch(SeekBar b) { f.save(b.getProgress() * unit); }
        });
        box.addView(s, Ui.matchWrap(this, 4));
        return box;
    }

    /**
     * Tema (Sistema, Chiaro, Scuro) col controllo segmentato e marca coi sei pallini del kit: quello scelto ha
     * l'anello, e accanto c'è sempre il nome della marca attiva (il colore da solo non basta, §9.1).
     */
    private View lookCard() {
        LinearLayout card = Ui.card(this);
        card.addView(Ui.text(this, "Tema", 16, Ui.TEXT, false));
        card.addView(Ui.segmented(this, Ui.MODE_NAMES, store.mode(), new Ui.Picker() {
            @Override public void pick(int index) {
                if (index == store.mode()) return;
                store.setMode(index);
                recreate();
            }
        }), Ui.matchWrap(this, 8));
        card.addView(divider(), dividerParams());
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(Ui.text(this, "Colore", 16, Ui.TEXT, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView label = Ui.text(this, Ui.themeLabel(store.theme()), 12, Ui.TEXT_3, false);
        label.setTypeface(Typeface.MONOSPACE);
        head.addView(label);
        card.addView(head);
        LinearLayout dots = new LinearLayout(this);
        int current = store.theme();
        for (int i = 0; i < Ui.THEME_NAMES.length; i++) {
            final int theme = i;
            boolean on = i == current;
            View dot = new View(this);
            dot.setBackground(dot(Ui.themeColor(i), on));
            dot.setContentDescription(Ui.themeLabel(i) + (on ? ", scelto" : ""));
            dot.setSelected(on);
            dot.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
                if (theme == store.theme()) return;
                store.setTheme(theme);
                recreate();
            }});
            dots.addView(dot, new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1));
        }
        card.addView(dots, Ui.matchWrap(this, 4));
        return card;
    }

    /** Pallino 26 al centro di un'area 48; scelto: anello 2 superficie + 2 testo. */
    private android.graphics.drawable.Drawable dot(int color, boolean on) {
        int ring = Ui.dp(this, 4);
        android.graphics.drawable.GradientDrawable outer = oval(on ? Ui.TEXT : 0);
        android.graphics.drawable.GradientDrawable gap = oval(on ? Ui.SURFACE : 0);
        android.graphics.drawable.GradientDrawable fill = oval(color);
        fill.setStroke(Ui.dp(this, 1), Ui.alpha(0xFF000000, 0.12f));
        android.graphics.drawable.LayerDrawable l = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{outer, gap, fill});
        int size = Ui.dp(this, 26) + ring * 2;
        for (int i = 0; i < 3; i++) {
            l.setLayerSize(i, size - Ui.dp(this, 2) * i * 2, size - Ui.dp(this, 2) * i * 2);
            l.setLayerGravity(i, Gravity.CENTER);
        }
        return new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(Ui.alpha(Ui.TEXT, 0.12f)), l, null);
    }

    private android.graphics.drawable.GradientDrawable oval(int color) {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    private View accessCard() {
        LinearLayout card = Ui.card(this);
        boolean access = Music.sessionAccess(this);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(Ui.text(this, "Accesso alle notifiche", 16, Ui.TEXT, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.addView(Ui.badge(this, access ? "Concesso" : "Non concesso", access));
        card.addView(row);
        card.addView(hint("Serve a comandare Qobuz e le app che non aprono il catalogo. Le notifiche non vengono lette."),
                Ui.matchWrap(this, 8));
        TextView open = Ui.button(this, access ? "Apri impostazioni" : "Concedi l'accesso", access ? Ui.SECONDARY : Ui.PRIMARY);
        open.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        }});
        card.addView(open, Ui.matchWrap(this, 16));
        return card;
    }

    private View logCard() {
        LinearLayout card = Ui.card(this);
        String text = store.log();
        TextView log = Ui.text(this, text.isEmpty() ? "Nessun evento" : text, 12, Ui.TEXT_2, false);
        log.setTypeface(Typeface.MONOSPACE);
        log.setTextIsSelectable(true);
        log.setBackground(Ui.box(this, Ui.SURFACE_2, 0, 14));
        log.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        card.addView(log);
        TextView clear = Ui.button(this, "Svuota registro", Ui.SECONDARY);
        clear.setEnabled(!text.isEmpty());
        if (text.isEmpty()) clear.setAlpha(0.45f);
        clear.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            store.clearLog();
            build();
        }});
        card.addView(clear, Ui.matchWrap(this, 16));
        return card;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(Ui.LINE);
        return v;
    }

    private LinearLayout.LayoutParams dividerParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 1));
        lp.setMargins(0, Ui.dp(this, 16), 0, Ui.dp(this, 16));
        return lp;
    }
}
