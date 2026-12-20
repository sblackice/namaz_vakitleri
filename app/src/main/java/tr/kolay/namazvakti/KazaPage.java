package tr.kolay.namazvakti;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Kaza Namazı Takibi: kılınamamış (kazaya kalmış) namazların sayısı telefonda tutulur.
 * Kıldıkça "−" ile düşülür. Bilgiler yalnızca telefonda saklanır, hiçbir yere gönderilmez.
 */
final class KazaPage extends Page {
    static final String[] NAMAZLAR = {"Sabah", "Öğle", "İkindi", "Akşam", "Yatsı", "Vitir"};
    static final int UST_SINIR = 999999;

    static final String NOT = "Kaza, vaktinde kılınamayan farz namazın sonradan kılınmasıdır. "
            + "Günde beş vaktin farzları ve Hanefî mezhebine göre vacip olan vitir namazı kaza edilir; "
            + "sünnetler kaza edilmez. Kaza namazı kerahat vakitleri (güneş doğarken, tam tepedeyken "
            + "ve batarken) dışında her zaman kılınabilir. "
            + "Bu sayfa yalnızca sayaçtır; sayılar telefonunuzda saklanır, hiçbir yere gönderilmez. "
            + "Ayrıntı için: Diyanet İşleri Başkanlığı, İlmihal (kaza namazı bölümü).";

    private final TextView[] sayilar = new TextView[NAMAZLAR.length];
    private final TextView toplam;

    KazaPage(final MainActivity a, ViewGroup parent) {
        super(a, parent, R.layout.page_list);
        Ui.header(view, a.getString(R.string.tab_menu), a.getString(R.string.menu_kaza));
        ((TextView) view.findViewById(R.id.list_intro)).setText(R.string.kaza_intro);
        LinearLayout list = (LinearLayout) view.findViewById(R.id.list_items);
        list.setId(R.id.kaza_list);

        toplam = new TextView(a);
        toplam.setId(R.id.kaza_toplam);
        toplam.setTextSize(22);
        toplam.setTypeface(Typeface.DEFAULT_BOLD);
        toplam.setTextColor(Ui.color(a, R.attr.colAccentText));
        toplam.setGravity(Gravity.CENTER);
        toplam.setPadding(0, Ui.dp(a, 4), 0, Ui.dp(a, 10));
        list.addView(toplam);

        for (int i = 0; i < NAMAZLAR.length; i++) list.addView(satir(a, i));

        LinearLayout alt = new LinearLayout(a);
        alt.setOrientation(LinearLayout.HORIZONTAL);
        alt.setPadding(0, Ui.dp(a, 10), 0, 0);
        Button toplu = dugme(a, "Toplu Ekle");
        toplu.setId(R.id.kaza_toplu);
        toplu.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { topluEklePenceresi(); }
        });
        Button sifirla = dugme(a, "Sıfırla");
        sifirla.setId(R.id.kaza_sifirla);
        sifirla.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { sifirlaPenceresi(); }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        alt.addView(toplu, lp);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lp2.setMarginStart(Ui.dp(a, 8));
        alt.addView(sifirla, lp2);
        list.addView(alt);

        ((TextView) view.findViewById(R.id.list_note)).setText(NOT);
        yenile();
    }

    private static Button dugme(Context c, String yazi) {
        Button b = new Button(c, null, 0, R.style.BigButton);
        b.setText(yazi);
        return b;
    }

    private View satir(MainActivity a, final int i) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundResource(R.drawable.card_item);
        row.setMinimumHeight(Ui.dp(a, 72));
        int p = Ui.dp(a, 10);
        row.setPadding(Ui.dp(a, 14), p, p, p);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = Ui.dp(a, 8);
        row.setLayoutParams(rlp);

        LinearLayout yazi = new LinearLayout(a);
        yazi.setOrientation(LinearLayout.VERTICAL);
        TextView ad = new TextView(a);
        ad.setText(NAMAZLAR[i]);
        ad.setTextSize(22);
        ad.setTypeface(Typeface.DEFAULT_BOLD);
        ad.setTextColor(Ui.color(a, R.attr.colText));
        TextView sayi = new TextView(a);
        sayi.setTextSize(20);
        sayi.setTypeface(Typeface.DEFAULT_BOLD);
        sayi.setTextColor(Ui.color(a, R.attr.colAccentText));
        sayilar[i] = sayi;
        yazi.addView(ad);
        yazi.addView(sayi);
        row.addView(yazi, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Button eksi = dugme(a, "−");
        eksi.setTag("kaza_eksi_" + i);
        eksi.setContentDescription(NAMAZLAR[i] + " kazası kılındı, bir azalt");
        eksi.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { degistir(activity, i, -1); yenile(); }
        });
        Button arti = dugme(a, "+");
        arti.setTag("kaza_arti_" + i);
        arti.setContentDescription(NAMAZLAR[i] + " kazası ekle");
        arti.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { degistir(activity, i, 1); yenile(); }
        });
        int w = Ui.dp(a, 64);
        row.addView(eksi, new LinearLayout.LayoutParams(w, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(w, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.setMarginStart(Ui.dp(a, 8));
        row.addView(arti, alp);
        return row;
    }

    // ---- Kayıt ----

    static int sayi(Context c, int i) { return Prefs.sp(c).getInt("kaza" + i, 0); }

    static void ayarla(Context c, int i, int n) {
        Prefs.sp(c).edit().putInt("kaza" + i, Math.max(0, Math.min(UST_SINIR, n))).apply();
    }

    static void degistir(Context c, int i, int fark) { ayarla(c, i, sayi(c, i) + fark); }

    /** Her vakte (vitir dahil) aynı sayıda kaza ekler. */
    static void topluEkle(Context c, int gun) {
        for (int i = 0; i < NAMAZLAR.length; i++) degistir(c, i, gun);
    }

    static int toplam(Context c) {
        int t = 0;
        for (int i = 0; i < NAMAZLAR.length; i++) t += sayi(c, i);
        return t;
    }

    void yenile() {
        for (int i = 0; i < NAMAZLAR.length; i++) sayilar[i].setText(sayi(activity, i) + " kaza");
        int t = toplam(activity);
        toplam.setText(t == 0 ? "Kaza namazı borcunuz kayıtlı değil." : "Toplam " + t + " kaza namazı");
    }

    private void topluEklePenceresi() {
        final EditText gun = new EditText(activity);
        gun.setInputType(InputType.TYPE_CLASS_NUMBER);
        gun.setHint("Gün sayısı");
        gun.setTextSize(22);
        new AlertDialog.Builder(activity)
                .setTitle("Toplu Ekle")
                .setMessage("Kaç günlük namazınız kazaya kaldı? Her vakte (vitir dahil) bu sayı eklenir. "
                        + "Örnek: 1 yıl için 365 yazın.")
                .setView(gun)
                .setPositiveButton("Ekle", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        int n;
                        try {
                            n = Integer.parseInt(gun.getText().toString().trim());
                        } catch (NumberFormatException e) {
                            return;
                        }
                        if (n > 0) {
                            topluEkle(activity, Math.min(n, UST_SINIR));
                            yenile();
                        }
                    }
                })
                .setNegativeButton("Vazgeç", null)
                .show();
    }

    private void sifirlaPenceresi() {
        new AlertDialog.Builder(activity)
                .setTitle("Sıfırla")
                .setMessage("Bütün kaza sayıları silinsin mi?")
                .setPositiveButton("Sil", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        for (int i = 0; i < NAMAZLAR.length; i++) ayarla(activity, i, 0);
                        yenile();
                    }
                })
                .setNegativeButton("Vazgeç", null)
                .show();
    }
}
