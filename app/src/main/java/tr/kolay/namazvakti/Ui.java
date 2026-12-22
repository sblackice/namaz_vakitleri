package tr.kolay.namazvakti;

import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

/** Ekran yardımcıları. */
final class Ui {
    private Ui() {}

    /**
     * Kenardan kenara görünüm (Android 15 ve 16'da zorunlu): pencere durum çubuğunun ve alttaki
     * gezinme çubuğunun arkasına uzanır; içerik, o çubuklar (ve açık klavye) kadar içeri itilir,
     * böylece hiçbir düğme çubukların altında kalmaz. Her Android sürümünde aynı davranır.
     */
    @SuppressWarnings("deprecation")
    static void edgeToEdge(android.app.Activity a) {
        android.view.Window w = a.getWindow();
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
        } else {
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
        ViewGroup content = (ViewGroup) a.findViewById(android.R.id.content);
        if (content == null || content.getChildCount() == 0) return;
        final View root = content.getChildAt(0);
        final int l0 = root.getPaddingLeft(), t0 = root.getPaddingTop(),
                r0 = root.getPaddingRight(), b0 = root.getPaddingBottom();
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public android.view.WindowInsets onApplyWindowInsets(View v,
                    android.view.WindowInsets in) {
                int[] p = insets(in);
                v.setPadding(l0 + p[0], t0 + p[1], r0 + p[2], b0 + p[3]);
                return in;
            }
        });
        root.requestApplyInsets();
    }

    /** Sistem çubukları, ekran çentiği ve klavye paylarının en büyüğü: sol, üst, sağ, alt. */
    @SuppressWarnings("deprecation")
    static int[] insets(android.view.WindowInsets in) {
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            android.graphics.Insets i = in.getInsets(android.view.WindowInsets.Type.systemBars()
                    | android.view.WindowInsets.Type.displayCutout()
                    | android.view.WindowInsets.Type.ime());
            return new int[] {i.left, i.top, i.right, i.bottom};
        }
        return new int[] {in.getSystemWindowInsetLeft(), in.getSystemWindowInsetTop(),
                in.getSystemWindowInsetRight(), in.getSystemWindowInsetBottom()};
    }

    /**
     * Google Play kuralı: konum izni istenmeden ÖNCE, konumun neden ve nasıl kullanılacağı
     * açıkça söylenir. "Devam" denirse izin penceresi açılır; "Vazgeç" denirse istenmez.
     */
    static android.app.AlertDialog locationDisclosure(Context c, String why,
            final Runnable onContinue, final Runnable onCancel) {
        android.app.AlertDialog d = new android.app.AlertDialog.Builder(c)
                .setTitle("Konum bilgisi")
                .setMessage(why + "\n\nKonumunuz telefonunuzda işlenir; hesap, reklam veya takip için "
                        + "kullanılmaz ve saklanıp başkasıyla paylaşılmaz. Ayrıntılar: Gizlilik Politikası.")
                .setPositiveButton("Devam", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface di, int w) {
                        onContinue.run();
                    }
                })
                .setNegativeButton("Vazgeç", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface di, int w) {
                        if (onCancel != null) onCancel.run();
                    }
                })
                .create();
        d.show();
        return d;
    }

    /** Gizlilik politikasının internet adresi (depodaki docs/GIZLILIK.md). */
    static final String GIZLILIK_URL =
            "https://github.com/sblackice/namaz_vakitleri/blob/claude/wizardly-cray-z8tcp1/docs/GIZLILIK.md";

    /** Gizlilik politikası: metin uygulamanın içinde gösterilir; tam metin için bağlantı açılabilir. */
    static android.app.AlertDialog privacyDialog(final Context c) {
        android.widget.ScrollView sv = new android.widget.ScrollView(c);
        TextView t = new TextView(c);
        float d = c.getResources().getDisplayMetrics().density;
        int pad = Math.round(20 * d);
        t.setPadding(pad, Math.round(8 * d), pad, pad);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        t.setText(c.getString(R.string.privacy_text));
        sv.addView(t);
        android.app.AlertDialog dlg = new android.app.AlertDialog.Builder(c)
                .setTitle("Gizlilik Politikası")
                .setView(sv)
                .setPositiveButton("Tamam", null)
                .setNeutralButton("İnternette aç", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface di, int w) {
                        try {
                            c.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(GIZLILIK_URL)));
                        } catch (RuntimeException ignored) {
                            // tarayıcı yoksa yapılacak bir şey yok; metin zaten gösterildi
                        }
                    }
                })
                .create();
        dlg.show();
        return dlg;
    }

    /** Uygulamanın sürümü, ör. "Sürüm 2.7". */
    static String versionText(android.content.Context c) {
        try {
            return "Sürüm " + c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    /** Seçili renk temasındaki bir rengi okur (ör. R.attr.colAccent). */
    static int color(Context c, int attr) {
        TypedValue tv = new TypedValue();
        if (!c.getTheme().resolveAttribute(attr, tv, true)) return 0xFF000000;
        if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            return tv.data;
        }
        return c.getColor(tv.resourceId);
    }

    /** Açık/kapalı düğme: açıkken tema rengi, kapalıyken gri (yazı rengi zemine göre). */
    static void onOff(TextView b, boolean on) {
        b.setBackgroundResource(on ? R.drawable.button : R.drawable.button_off);
        b.setTextColor(on ? color(b.getContext(), R.attr.colOnAccent) : 0xFFFFFFFF);
    }

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    /** Bütün yazıları kullanıcının seçtiği oranda büyütür. */
    static void scaleText(View v, float scale) {
        if (scale == 1.0f) return;
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            t.setTextSize(TypedValue.COMPLEX_UNIT_PX, t.getTextSize() * scale);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) scaleText(g.getChildAt(i), scale);
        }
    }

    /** Sayfa başlığını doldurur (görsel: cami simgesi, küçük üst yazı, büyük başlık). */
    static void header(View root, String caption, String title) {
        ((TextView) root.findViewById(R.id.header_caption)).setText(Times.upper(caption));
        ((TextView) root.findViewById(R.id.header_title)).setText(Times.upper(title));
    }

    /** Başlığın sağındaki düğme (ör. şehir değiştir, geri). */
    static void headerAction(View root, int icon, String label, View.OnClickListener click) {
        View action = root.findViewById(R.id.header_action);
        ((ImageView) action.findViewById(R.id.header_action_icon)).setImageResource(icon);
        ((TextView) action.findViewById(R.id.header_action_label)).setText(label);
        action.setContentDescription(label);
        action.setOnClickListener(click);
        action.setVisibility(View.VISIBLE);
    }

    /** Paylaşılan metnin sonuna eklenen imza. */
    static final String PAYLAS_IMZA = "\n\n— Namaz Vakitleri uygulamasından paylaşıldı";

    /** "Uygulamayı Paylaş" metni (Play Store bağlantısı uygulama yayımlanınca çalışır). */
    static final String UYGULAMA_TANITIM = "Namaz Vakitleri: reklamsız namaz vakitleri, ezan, kıble, "
            + "Kur'an-ı Kerim, namaz rehberi ve imsakiye.\n"
            + "https://play.google.com/store/apps/details?id=tr.kolay.namazvakti";

    /** Paylaşma penceresini açar (WhatsApp, SMS, e-posta …). Uygulama hiçbir şeyi kendisi göndermez. */
    static void paylas(Context c, String metin) {
        android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(android.content.Intent.EXTRA_TEXT, metin);
        android.content.Intent secici = android.content.Intent.createChooser(i, "Paylaş");
        if (!(c instanceof android.app.Activity)) secici.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            c.startActivity(secici);
        } catch (RuntimeException ignored) {
            // paylaşacak uygulama yok
        }
    }
}
