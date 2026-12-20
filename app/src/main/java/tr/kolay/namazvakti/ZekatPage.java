package tr.kolay.namazvakti;

import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * Zekât Hesaplama: varlıkların toplamından borçlar düşülür; kalan, nisap (80,18 gram altın
 * değeri) veya daha fazlaysa kırkta biri (%2,5) zekâttır. Hesap yalnızca telefonda yapılır.
 * Kaynak: Diyanet İşleri Başkanlığı, "Zekât" broşürü (webdosya.diyanet.gov.tr).
 */
final class ZekatPage extends Page {
    static final double NISAP_GRAM = 80.18;
    static final double ORAN = 1.0 / 40.0;

    static final String[] ALANLAR = {
            "Gram altın fiyatı (TL) – güncel fiyatı girin",
            "Nakit ve banka hesapları (TL)",
            "Döviz (TL karşılığı)",
            "Altın, gümüş, ziynet (TL değeri)",
            "Ticaret malları (TL değeri)",
            "Tahsili umulan alacaklar (TL)",
            "Borçlarınız (TL) – düşülür",
    };
    static final String[] ANAHTAR = {"zkGram", "zkNakit", "zkDoviz", "zkAltin", "zkTicaret", "zkAlacak", "zkBorc"};

    static final String NOT = "Zekât; aslî ihtiyaçlardan ve borçtan fazla olarak nisap miktarı "
            + "(80,18 gram altın veya değeri) mala sahip olan ve bu mal üzerinden bir yıl geçen "
            + "Müslümana farzdır. Oranı kırkta birdir (%2,5). Altının ayarı farklıysa her biri kendi "
            + "değeriyle hesaba katılır. Oturulan ev, kullanılan araba, ev eşyası gibi aslî ihtiyaçlar "
            + "hesaba katılmaz. Bu sayfa yaklaşık bir hesaplayıcıdır; özel durumlar için müftülüğe "
            + "danışın. Kaynak: Diyanet İşleri Başkanlığı, Zekât broşürü. "
            + "Girdiğiniz sayılar yalnızca telefonunuzda saklanır.";

    private final EditText[] kutular = new EditText[ALANLAR.length];
    private final TextView sonuc;

    ZekatPage(MainActivity a, ViewGroup parent) {
        super(a, parent, R.layout.page_list);
        Ui.header(view, a.getString(R.string.tab_menu), a.getString(R.string.menu_zekat));
        ((TextView) view.findViewById(R.id.list_intro)).setText(R.string.zekat_intro);
        LinearLayout list = (LinearLayout) view.findViewById(R.id.list_items);
        list.setId(R.id.zekat_list);
        TextWatcher izle = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int af) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable e) { hesaplaVeGoster(); }
        };
        for (int i = 0; i < ALANLAR.length; i++) {
            TextView etiket = new TextView(a);
            etiket.setText(ALANLAR[i]);
            etiket.setTextSize(18);
            etiket.setTypeface(Typeface.DEFAULT_BOLD);
            etiket.setTextColor(Ui.color(a, R.attr.colText));
            etiket.setPadding(0, Ui.dp(a, i == 0 ? 0 : 10), 0, Ui.dp(a, 2));
            list.addView(etiket);
            EditText e = new EditText(a);
            e.setTag(ANAHTAR[i]);
            e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            e.setTextSize(22);
            e.setTextColor(Ui.color(a, R.attr.colText));
            e.setHint("0");
            e.setContentDescription(ALANLAR[i]);
            e.setText(Prefs.sp(a).getString(ANAHTAR[i], ""));
            e.addTextChangedListener(izle);
            kutular[i] = e;
            list.addView(e);
        }
        sonuc = new TextView(a);
        sonuc.setId(R.id.zekat_sonuc);
        sonuc.setTextSize(21);
        sonuc.setTypeface(Typeface.DEFAULT_BOLD);
        sonuc.setTextColor(Ui.color(a, R.attr.colAccentText));
        sonuc.setBackgroundResource(R.drawable.card_item);
        int p = Ui.dp(a, 14);
        sonuc.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(a, 14);
        list.addView(sonuc, 0, lp); // sonuç en üstte: yazarken kaydırmadan görünür
        ((TextView) view.findViewById(R.id.list_note)).setText(NOT);
        hesaplaVeGoster();
    }

    /** "1.234,5", "300.000" ya da "1234.5" gibi yazımları sayıya çevirir; boş/hatalıysa 0. */
    static double sayi(String s) {
        if (s == null) return 0;
        s = s.trim().replace(" ", "");
        if (s.isEmpty()) return 0;
        if (s.contains(",")) s = s.replace(".", "").replace(',', '.');
        else if (s.matches("\\d{1,3}(\\.\\d{3})+")) s = s.replace(".", ""); // 300.000 = üç yüz bin
        try {
            double d = Double.parseDouble(s);
            return d > 0 && !Double.isInfinite(d) ? d : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** {net varlık, nisap (TL), zekât (TL; nisaba ulaşmadıysa 0)}. */
    static double[] hesapla(double gramFiyat, double varlik, double borc) {
        double net = Math.max(0, varlik - borc);
        double nisap = gramFiyat * NISAP_GRAM;
        double zekat = gramFiyat > 0 && net >= nisap ? net * ORAN : 0;
        return new double[] {net, nisap, zekat};
    }

    static String tl(double d) {
        return String.format(new Locale("tr"), "%,.2f TL", d);
    }

    void hesaplaVeGoster() {
        double[] v = new double[ALANLAR.length];
        android.content.SharedPreferences.Editor ed = Prefs.sp(activity).edit();
        for (int i = 0; i < ALANLAR.length; i++) {
            if (kutular[i] == null) return;
            String s = kutular[i].getText().toString();
            v[i] = sayi(s);
            ed.putString(ANAHTAR[i], s);
        }
        ed.apply();
        double varlik = v[1] + v[2] + v[3] + v[4] + v[5];
        double[] r = hesapla(v[0], varlik, v[6]);
        if (v[0] <= 0) {
            sonuc.setText("Önce güncel gram altın fiyatını girin. Nisap = 80,18 gram altın.");
        } else if (r[2] > 0) {
            sonuc.setText("Verilecek zekât: " + tl(r[2]) + "\nNet varlık: " + tl(r[0])
                    + "\nNisap (80,18 gr altın): " + tl(r[1]));
        } else {
            sonuc.setText("Zekât düşmüyor: net varlığınız (" + tl(r[0]) + ") nisaptan ("
                    + tl(r[1]) + ") az.");
        }
    }
}
