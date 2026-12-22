package tr.kolay.namazvakti;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Zikirmatik. Ortadaki büyük düğmeye her dokunuşta sayı bir artar; sayı ve hedef telefonda
 * saklanır (uygulama kapansa da kaybolmaz).
 *
 * Hedefe ulaşınca (ve hedefin her katında: 33, 66, 99 …) sayaç DURUR, telefon titrer ve
 * "Devam edilsin mi?" diye sorulur. Onay verilirse sayma kaldığı yerden sürer ve kadran yeni
 * tur için boşalır. Onay verilmezse sayaç durmaya devam eder; düğmeye dokununca soru yeniden çıkar.
 */
final class ZikirPage extends Page {
    private final ZikirView dial;
    private final TesbihView tesbih;
    private final TextView targetText;
    private final Button renkButton, sesButton;
    private final BoncukSesi boncukSesi = new BoncukSesi();

    ZikirPage(MainActivity a, ViewGroup parent) {
        super(a, parent, R.layout.page_zikir);
        Ui.header(view, "Menü", a.getString(R.string.menu_zikir));
        dial = (ZikirView) view.findViewById(R.id.zikir_view);
        targetText = (TextView) view.findViewById(R.id.zikir_target);
        tesbih = (TesbihView) view.findViewById(R.id.tesbih_view);
        renkButton = (Button) view.findViewById(R.id.tesbih_renk);
        View.OnClickListener say = new View.OnClickListener() {
            @Override public void onClick(View v) { add(1); }
        };
        dial.setOnClickListener(say);
        tesbih.setOnClickListener(say);
        renkButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.sp(activity).edit().putInt("tesbihRenk",
                        (renkIndis() + 1) % TesbihView.RENKLER.length).apply();
                gorunumuUygula();
            }
        });
        sesButton = (Button) view.findViewById(R.id.tesbih_ses);
        sesButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                BoncukSesi.ayarla(activity, !BoncukSesi.acik(activity));
                gorunumuUygula();
                boncukSesi.cal(activity, false); // açılınca örnek olarak bir kez çalar
            }
        });
        view.findViewById(R.id.zikir_plus).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { add(1); }
        });
        view.findViewById(R.id.zikir_minus).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { add(-1); }
        });
        view.findViewById(R.id.zikir_reset).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { askReset(); }
        });
        view.findViewById(R.id.zikir_target_box).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { askTarget(); }
        });
    }

    @Override
    void onShow() {
        view.setKeepScreenOn(true); // zikir çekerken ekran kararmasın
        gorunumuUygula();
        show();
    }

    // ---- Görünüm: sayaç ya da tesbih ----

    static boolean tesbihGorunumu(Context c) { return Prefs.sp(c).getBoolean("tesbihGorunum", false); }

    int renkIndis() {
        int i = Prefs.sp(activity).getInt("tesbihRenk", 0);
        return i >= 0 && i < TesbihView.RENKLER.length ? i : 0;
    }

    void gorunumDegistir() {
        Prefs.sp(activity).edit().putBoolean("tesbihGorunum", !tesbihGorunumu(activity)).apply();
        gorunumuUygula();
        show();
    }

    void gorunumuUygula() {
        boolean t = tesbihGorunumu(activity);
        dial.setVisibility(t ? View.GONE : View.VISIBLE);
        tesbih.setVisibility(t ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.tesbih_dugmeler).setVisibility(t ? View.VISIBLE : View.GONE);
        if (t) boncukSesi.hazirla(activity); else boncukSesi.birak();
        boolean ses = BoncukSesi.acik(activity);
        sesButton.setText(ses ? "Ses\nAçık" : "Ses\nKapalı");
        sesButton.setContentDescription("Boncuk sesi " + (ses ? "açık" : "kapalı") + ". Değiştirmek için dokunun.");
        Ui.onOff(sesButton, ses);
        view.findViewById(R.id.zikir_intro).setVisibility(t ? View.GONE : View.VISIBLE);
        int i = renkIndis();
        tesbih.setRenk(TesbihView.RENKLER[i]);
        renkButton.setText("Renk\n" + TesbihView.RENK_ADLARI[i]);
        renkButton.setContentDescription("Tesbih rengi " + TesbihView.RENK_ADLARI[i] + ". Değiştirmek için dokunun.");
        // Başlıktaki düğme diğer görünüme geçirir.
        Ui.headerAction(view, t ? R.drawable.ic_zikir : R.drawable.ic_tesbih, t ? "Sayaç" : "Tesbih",
                new View.OnClickListener() {
                    @Override public void onClick(View v) { gorunumDegistir(); }
                });
    }

    @Override
    void onHide() {
        view.setKeepScreenOn(false);
        boncukSesi.birak();
    }

    void show() {
        int n = Prefs.zikirCount(activity), t = Prefs.zikirTarget(activity);
        dial.set(n, t, locked());
        tesbih.set(n, t, locked());
        targetText.setText(String.valueOf(t));
    }

    /** Sayaç hedefte (veya hedefin bir katında) durmuş ve devam onayı bekliyor mu? */
    boolean locked() {
        int n = Prefs.zikirCount(activity), t = Prefs.zikirTarget(activity);
        return n > 0 && n % t == 0 && Prefs.zikirOnay(activity) != n;
    }

    void add(int delta) {
        if (delta > 0 && locked()) {
            // Hedefte durdu: saymadan önce devam onayı istenir.
            askContinue();
            return;
        }
        int before = Prefs.zikirCount(activity);
        int after = Math.max(0, before + delta);
        Prefs.setZikirCount(activity, after);
        show();
        if (after != before && tesbihGorunumu(activity)) {
            boncukSesi.cal(activity, Math.max(before, after) % TesbihView.DURAK == 0);
        }
        if (delta > 0) {
            if (locked()) {
                vibrateTarget();
                askContinue();
            } else {
                (tesbihGorunumu(activity) ? tesbih : dial).performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            }
        }
    }

    /** Hedef titreşimi: iki uzun titreşim (kısa bir dokunuş titreşiminden ayırt edilsin diye). */
    static final long[] HEDEF_TITRESIM = {0, 500, 200, 500};

    @SuppressWarnings("deprecation")
    private void vibrateTarget() {
        Vibrator v = (Vibrator) activity.getSystemService(Context.VIBRATOR_SERVICE);
        if (v == null || !v.hasVibrator()) return;
        if (Build.VERSION.SDK_INT >= 26) {
            v.vibrate(VibrationEffect.createWaveform(HEDEF_TITRESIM, -1));
        } else {
            v.vibrate(HEDEF_TITRESIM, -1);
        }
    }

    private AlertDialog continueDialog;

    /** "Hedefe ulaştınız. Devam edilsin mi?" penceresi. */
    AlertDialog askContinue() {
        if (continueDialog != null && continueDialog.isShowing()) return continueDialog;
        final int n = Prefs.zikirCount(activity);
        int t = Prefs.zikirTarget(activity);
        String msg = n == t
                ? "Hedeflediğiniz " + t + " zikre ulaştınız. Saymaya devam edilsin mi?"
                : "Hedefin " + (n / t) + " katına (" + n + ") ulaştınız. Saymaya devam edilsin mi?";
        continueDialog = new AlertDialog.Builder(activity)
                .setTitle("Hedefe ulaşıldı ✓")
                .setMessage(msg)
                .setPositiveButton("Evet, devam et", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface di, int w) {
                        Prefs.setZikirOnay(activity, n);
                        show();
                    }
                })
                .setNegativeButton("Hayır, dur", null)
                .create();
        continueDialog.show();
        bigButtons(continueDialog);
        return continueDialog;
    }

    AlertDialog askReset() {
        AlertDialog d = new AlertDialog.Builder(activity)
                .setTitle("Sayaç sıfırlansın mı?")
                .setMessage("Şu anki sayı: " + Prefs.zikirCount(activity))
                .setPositiveButton("Evet, sıfırla", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface di, int w) {
                        Prefs.setZikirCount(activity, 0);
                        Prefs.setZikirOnay(activity, -1);
                        show();
                    }
                })
                .setNegativeButton("Hayır", null)
                .create();
        d.show();
        bigButtons(d);
        return d;
    }

    /** Hedef sayısını girme penceresi: hazır seçenekler ve rakam kutusu. */
    AlertDialog askTarget() {
        float d = activity.getResources().getDisplayMetrics().density;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * d);
        box.setPadding(pad, Math.round(8 * d), pad, 0);

        final EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        input.setGravity(Gravity.CENTER);
        input.setText(String.valueOf(Prefs.zikirTarget(activity)));
        input.setSelectAllOnFocus(true);
        input.setContentDescription("Hedef zikir sayısı");

        LinearLayout quick = new LinearLayout(activity);
        quick.setOrientation(LinearLayout.HORIZONTAL);
        for (final int q : Prefs.ZIKIR_HEDEFLERI) {
            Button b = new Button(activity);
            b.setText(String.valueOf(q));
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            b.setAllCaps(false);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(0, 0, 0, 0);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { input.setText(String.valueOf(q)); }
            });
            quick.addView(b, new LinearLayout.LayoutParams(0, Math.round(56 * d), 1f));
        }
        box.addView(quick);
        box.addView(input);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Hedeflenen zikir sayısı")
                .setView(box)
                .setPositiveButton("Tamam", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface di, int w) {
                        setTarget(input.getText().toString());
                    }
                })
                .setNegativeButton("Vazgeç", null)
                .create();
        dialog.show();
        bigButtons(dialog);
        return dialog;
    }

    void setTarget(String s) {
        try {
            int n = Integer.parseInt(s.trim());
            if (n > 0) Prefs.setZikirTarget(activity, n);
        } catch (NumberFormatException ignored) {
            // boş veya geçersiz giriş: hedef değişmez
        }
        show();
    }

    private static void bigButtons(AlertDialog d) {
        for (int w : new int[] {DialogInterface.BUTTON_POSITIVE, DialogInterface.BUTTON_NEGATIVE}) {
            Button b = d.getButton(w);
            if (b != null) b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        }
    }
}
