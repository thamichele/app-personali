package it.michele.sveglia;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/** Elenco delle sveglie. Interfaccia costruita da codice. */
public class MainActivity extends Activity {
    private Store store;
    private LinearLayout root;
    private String key;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            build();
            handler.postDelayed(this, 30_000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new Store(this);
        Ui.apply(this);
        key = Ui.key(this);
        LinearLayout bar = Ui.appBar(this, "Sveglie", false);
        Ui.barAction(bar, R.drawable.ic_settings, "Impostazioni", new View.OnClickListener() { @Override public void onClick(View v) {
            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
        }});
        root = new LinearLayout(this);
        // spazio del FAB in fondo: 56 + 16 di margine (§12.5), così non copre mai l'ultima sveglia
        FrameLayout frame = Ui.screen(this, bar, Ui.scroller(this, root, 72));

        ImageView add = Ui.fab(this, R.drawable.ic_add, "Aggiungi sveglia");
        add.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            startActivity(new Intent(MainActivity.this, EditActivity.class));
        }});
        int pad = Ui.dp(this, 16);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 56), Gravity.BOTTOM | Gravity.END);
        lp.setMargins(pad, pad, pad, pad);
        frame.addView(add, lp);
        setContentView(frame);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Ui.key(this).equals(key)) {
            recreate(); // tema o colore cambiati nelle impostazioni
            return;
        }
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        Scheduler.scheduleAll(this);
        tick.run();
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(tick);
        super.onPause();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        build();
    }

    private void build() {
        root.removeAllViews();
        // prossima sveglia: numero grande come titolo, data sotto in secondario
        long next = Scheduler.nextAny(this);
        TextView when = Ui.text(this, next == 0 ? "Tutte le sveglie sono disattivate" : Ui.until(next), 24, Ui.TEXT, 650);
        when.setLetterSpacing(-0.01f);
        root.addView(when);
        if (next != 0) root.addView(Ui.text(this, Ui.date(next) + " · " + Ui.time(next), 14, Ui.TEXT_2, false), Ui.matchWrap(this, 4));

        buildWarnings();

        List<Alarm> alarms = store.alarms();
        if (alarms.isEmpty()) {
            LinearLayout empty = Ui.card(this);
            empty.setGravity(Gravity.CENTER_HORIZONTAL);
            empty.setPadding(Ui.dp(this, 16), Ui.dp(this, 32), Ui.dp(this, 16), Ui.dp(this, 32));
            empty.addView(Ui.text(this, "Nessuna sveglia", 16, Ui.TEXT, true));
            empty.addView(Ui.text(this, "Tocca + per aggiungerne una.", 14, Ui.TEXT_2, false), Ui.matchWrap(this, 4));
            for (int i = 0; i < empty.getChildCount(); i++) ((TextView) empty.getChildAt(i)).setGravity(Gravity.CENTER);
            root.addView(empty, Ui.matchWrap(this, 24));
            return;
        }
        root.addView(Ui.section(this, alarms.size() == 1 ? "1 sveglia" : alarms.size() + " sveglie"), Ui.matchWrap(this, 24));
        for (int i = 0; i < alarms.size(); i++) root.addView(row(alarms.get(i)), Ui.matchWrap(this, i == 0 ? 8 : 12));
    }

    /** Scheda della sveglia: nome, orario grande a cifre fisse, giorni e musica; interruttore a destra. */
    private View row(final Alarm a) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.touch(this, Ui.box(this, Ui.SURFACE, Ui.LINE, 20), 20));
        row.setPadding(Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16));
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        int color = a.enabled ? Ui.TEXT : Ui.TEXT_3;
        if (!a.label.isEmpty()) {
            TextView label = Ui.text(this, a.label, 14, a.enabled ? Ui.TEXT_2 : Ui.TEXT_3, 600);
            label.setSingleLine();
            label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            left.addView(label);
        }
        TextView time = Ui.text(this, a.time(), 48, color, 700);
        time.setLetterSpacing(-0.02f);
        time.setFontFeatureSettings("tnum");
        time.setIncludeFontPadding(false);
        left.addView(time, Ui.matchWrap(this, 2));
        left.addView(days(a), Ui.matchWrap(this, 8));
        if (!a.app.isEmpty()) {
            TextView music = Ui.text(this, Music.label(this, a.app) + " · " + a.what(), 14, Ui.TEXT_3, false);
            music.setSingleLine();
            music.setEllipsize(android.text.TextUtils.TruncateAt.END);
            Ui.leading(music, R.drawable.ic_music, Ui.TEXT_3, 16);
            left.addView(music, Ui.matchWrap(this, 8));
        }
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        llp.rightMargin = Ui.dp(this, 8);
        row.addView(left, llp);

        Switch on = new Switch(this);
        on.setChecked(a.enabled);
        on.setContentDescription("Attiva sveglia delle " + a.time());
        Ui.tint(on);
        on.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { @Override public void onCheckedChanged(CompoundButton b, boolean checked) {
            a.enabled = checked;
            a.snoozeAt = 0;
            store.save(a);
            Scheduler.scheduleAll(MainActivity.this);
            if (checked) toast(Ui.until(a.next(System.currentTimeMillis())));
            build();
        }});
        row.addView(on);

        row.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            startActivity(new Intent(MainActivity.this, EditActivity.class).putExtra(AlarmReceiver.EXTRA_ID, a.id));
        }});
        row.setOnLongClickListener(new View.OnLongClickListener() { @Override public boolean onLongClick(View v) {
            confirmDelete(a);
            return true;
        }});
        return row;
    }

    private void confirmDelete(final Alarm a) {
        Ui.confirm(this, "Eliminare la sveglia?", "La sveglia delle " + a.time() + " verrà eliminata.", "Elimina",
                new Runnable() { @Override public void run() {
                    Scheduler.cancel(MainActivity.this, a.id);
                    store.delete(a.id);
                    build();
                }});
    }

    /** "L M M G V S D" con i giorni attivi nel colore principale, oppure la data per le sveglie singole. */
    private View days(Alarm a) {
        if (!a.repeats()) {
            return Ui.text(this, Ui.date(a.next(System.currentTimeMillis())), 14, Ui.TEXT_2, false);
        }
        LinearLayout row = new LinearLayout(this);
        for (int i = 0; i < 7; i++) {
            boolean on = a.hasDay(i);
            // giorno attivo: testo di marca e peso; spento: terziario (stato dato anche dal peso, non dal solo colore)
            int color = on ? (a.enabled ? Ui.INK : Ui.TEXT_2) : Ui.alpha(Ui.TEXT_3, 0.6f);
            TextView d = Ui.text(this, Alarm.DAY_LETTERS[i], 14, color, on ? 700 : 400);
            d.setPadding(0, 0, Ui.dp(this, 10), 0);
            row.addView(d);
        }
        return row;
    }

    /** Avvisi solo se manca qualcosa che impedirebbe alla sveglia di suonare. */
    private void buildWarnings() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (!nm.areNotificationsEnabled()) {
            warning("Notifiche disattivate", "La sveglia non può mostrarsi.", Settings.ACTION_APP_NOTIFICATION_SETTINGS);
        } else if (Build.VERSION.SDK_INT >= 34 && !nm.canUseFullScreenIntent()) {
            warning("Notifiche a schermo intero", "Consentile, altrimenti la sveglia non accende lo schermo.",
                    Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT);
        }
        if (!getSystemService(AlarmManager.class).canScheduleExactAlarms()) {
            warning("Sveglie e promemoria", "Consenti il permesso, altrimenti le sveglie non suonano all'ora esatta.",
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
        }
    }

    private void warning(String title, String msg, final String settingsAction) {
        LinearLayout w = Ui.warning(this, title, msg + " Tocca per aprire le impostazioni.");
        w.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            Intent i = new Intent(settingsAction, Uri.parse("package:" + getPackageName()))
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
            try {
                startActivity(i);
            } catch (RuntimeException e) {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
            }
        }});
        root.addView(w, Ui.matchWrap(this, 16));
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
